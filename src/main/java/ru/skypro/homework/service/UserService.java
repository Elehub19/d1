package ru.skypro.homework.service;

import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import ru.skypro.homework.dto.NewPassword;
import ru.skypro.homework.dto.Role;
import ru.skypro.homework.dto.UpdateUser;
import ru.skypro.homework.dto.User;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.mapper.UserMapper;
import ru.skypro.homework.repository.UserRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService implements UserDetailsService {

    private final UserRepository users;
    private final UserMapper mapper;
    private final PasswordEncoder encoder;
    private final ImageService images;

    @Override
    public UserDetails loadUserByUsername(String email) {
        UserEntity user =
                users.findByEmail(email)
                        .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));
        return org.springframework.security.core.userdetails.User.withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .roles(user.getRole().name())
                .build();
    }

    public User get(String email) {
        return mapper.toDto(requireUser(email));
    }

    @Transactional
    public UpdateUser update(String email, UpdateUser changes) {
        UserEntity user = requireForUpdate(email);
        mapper.update(changes, user);
        return mapper.toUpdateDto(user);
    }

    @Transactional
    public void changePassword(String email, NewPassword request) {
        UserEntity user = requireForUpdate(email);
        if (request.getCurrentPassword() == null
                || !encoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Неверный текущий пароль");
        }
        if (request.getNewPassword() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Укажите новый пароль");
        }
        user.setPasswordHash(encoder.encode(request.getNewPassword()));
    }

    @Transactional
    public void updateImage(String email, MultipartFile file) {
        UserEntity user = requireForUpdate(email);
        user.setImage(images.replace(user.getImage(), file).getPath());
    }

    UserEntity requireUser(String email) {
        return users.findByEmail(email).orElseThrow(UserService::unauthorized);
    }

    void checkCanModify(String email, UserEntity owner) {
        UserEntity user = requireUser(email);
        if (user.getRole() != Role.ADMIN && !Objects.equals(user.getId(), owner.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Действие доступно владельцу или администратору");
        }
    }

    private UserEntity requireForUpdate(String email) {
        return users.findForUpdate(email).orElseThrow(UserService::unauthorized);
    }

    private static ResponseStatusException unauthorized() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Пользователь не найден");
    }
}
