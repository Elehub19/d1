package ru.skypro.homework.security;

import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.skypro.homework.dto.Role;

@Service
public class PostgresUserDetailsManager implements UserDetailsManager {

    private static final String ROLE_PREFIX = "ROLE_";
    private static final String SELECT_ACCOUNT =
            "SELECT email, password_hash, role, enabled, account_non_expired, account_non_locked, "
                    + "credentials_non_expired FROM app_users WHERE email = ?";

    private final JdbcTemplate jdbc;
    private final PasswordEncoder encoder;

    public PostgresUserDetailsManager(DataSource dataSource, PasswordEncoder encoder) {
        this.jdbc = new JdbcTemplate(dataSource);
        this.encoder = encoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        return load(username, SELECT_ACCOUNT);
    }

    @Override
    public void createUser(UserDetails user) {
        jdbc.update(
                "INSERT INTO app_users (password_hash, role, enabled, account_non_expired, "
                        + "account_non_locked, credentials_non_expired, email) VALUES (?, ?, ?, ?, ?, ?, ?)",
                accountValues(user));
    }

    @Override
    public void updateUser(UserDetails user) {
        int updated =
                jdbc.update(
                        "UPDATE app_users SET password_hash = ?, role = ?, enabled = ?, account_non_expired = ?, "
                                + "account_non_locked = ?, credentials_non_expired = ? WHERE email = ?",
                        accountValues(user));
        if (updated == 0) {
            throw notFound();
        }
    }

    @Override
    public void deleteUser(String username) {
        jdbc.update("DELETE FROM app_users WHERE email = ?", username);
    }

    @Override
    public boolean userExists(String username) {
        return Boolean.TRUE.equals(
                jdbc.queryForObject(
                        "SELECT EXISTS (SELECT 1 FROM app_users WHERE email = ?)",
                        Boolean.class,
                        username));
    }

    @Override
    @Transactional
    public void changePassword(String oldPassword, String newPassword) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new BadCredentialsException("Требуется вход");
        }

        UserDetails user = load(authentication.getName(), SELECT_ACCOUNT + " FOR UPDATE");
        if (!encoder.matches(oldPassword, user.getPassword())) {
            throw new CurrentPasswordMismatchException();
        }
        jdbc.update(
                "UPDATE app_users SET password_hash = ? WHERE email = ?",
                encoder.encode(newPassword),
                user.getUsername());
    }

    private UserDetails load(String username, String query) {
        return jdbc
                .query(
                        query,
                        (row, index) ->
                                User.withUsername(row.getString("email"))
                                        .password(row.getString("password_hash"))
                                        .roles(row.getString("role"))
                                        .disabled(!row.getBoolean("enabled"))
                                        .accountExpired(!row.getBoolean("account_non_expired"))
                                        .accountLocked(!row.getBoolean("account_non_locked"))
                                        .credentialsExpired(
                                                !row.getBoolean("credentials_non_expired"))
                                        .build(),
                        username)
                .stream()
                .findFirst()
                .orElseThrow(PostgresUserDetailsManager::notFound);
    }

    private static Object[] accountValues(UserDetails user) {
        Role role = readRole(user);
        return new Object[] {
            user.getPassword(),
            role.name(),
            user.isEnabled(),
            user.isAccountNonExpired(),
            user.isAccountNonLocked(),
            user.isCredentialsNonExpired(),
            user.getUsername()
        };
    }

    private static Role readRole(UserDetails user) {
        if (user.getAuthorities().size() != 1) {
            throw new IllegalArgumentException("У пользователя должна быть одна роль");
        }
        GrantedAuthority authority = user.getAuthorities().iterator().next();
        String name = authority.getAuthority();
        if (name == null || !name.startsWith(ROLE_PREFIX)) {
            throw new IllegalArgumentException("Недопустимая роль пользователя");
        }
        return Role.valueOf(name.substring(ROLE_PREFIX.length()));
    }

    private static UsernameNotFoundException notFound() {
        return new UsernameNotFoundException("Пользователь не найден");
    }
}
