package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.skypro.homework.dto.Register;
import ru.skypro.homework.dto.Role;
import ru.skypro.homework.mapper.UserMapper;
import ru.skypro.homework.repository.UserRepository;
import ru.skypro.homework.service.AuthService;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder encoder;
    private final UserRepository users;
    private final UserMapper mapper;

    @Override
    public void login(String username, String password) {
        if (username == null || password == null) {
            throw new BadCredentialsException("Неверный логин или пароль");
        }
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password));
        } catch (AccountStatusException ex) {
            throw new BadCredentialsException("Неверный логин или пароль", ex);
        }
    }

    @Override
    public boolean register(Register register) {
        String email = register.getUsername();
        if (email == null
                || email.isBlank()
                || register.getPassword() == null
                || Role.ADMIN == register.getRole()
                || users.findByEmail(email).isPresent()) {
            return false;
        }

        try {
            users.saveAndFlush(
                    mapper.toEntity(register, encoder.encode(register.getPassword()), Role.USER));
            return true;
        } catch (DataIntegrityViolationException ex) {
            if (users.findByEmail(email).isPresent()) {
                return false;
            }
            throw ex;
        }
    }
}
