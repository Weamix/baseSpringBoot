package com.basespringboot.service;

import com.basespringboot.dto.LoginDTO;
import com.basespringboot.dto.RegisterDTO;
import com.basespringboot.dto.UserDTO;
import com.basespringboot.entity.User;
import com.basespringboot.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDTO inscrire(RegisterDTO dto) {
        String email = dto.email().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Un compte existe déjà avec cet email"
            );
        }

        User user = new User();
        user.setUsername(dto.username().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(dto.password())); // jamais en clair
        return versDTO(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public UserDTO verifierIdentifiants(LoginDTO dto) {
        String email = dto.email().trim().toLowerCase();

        // Même message dans les deux cas : on ne révèle pas si l'email existe
        User user = userRepository.findByEmail(email)
                .orElseThrow(this::identifiantsInvalides);

        if (!passwordEncoder.matches(dto.password(), user.getPassword())) {
            throw identifiantsInvalides();
        }
        return versDTO(user);
    }

    private ResponseStatusException identifiantsInvalides() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Identifiants invalides");
    }

    private UserDTO versDTO(User user) {
        return new UserDTO(user.getId(), user.getUsername(), user.getEmail());
    }
}