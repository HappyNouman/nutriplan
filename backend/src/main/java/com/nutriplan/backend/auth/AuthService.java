package com.nutriplan.backend.auth;

import com.nutriplan.backend.auth.dto.AuthResponse;
import com.nutriplan.backend.auth.dto.LoginRequest;
import com.nutriplan.backend.auth.dto.RegisterRequest;
import com.nutriplan.backend.user.Role;
import com.nutriplan.backend.user.User;
import com.nutriplan.backend.user.UserRepository;
import com.nutriplan.backend.user.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    /** The user with this email becomes ADMIN. Set it in application-local.properties. */
    @Value("${app.admin-email:}")
    private String adminEmail;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
        }
        User user = User.builder()
                .fullName(request.fullName().trim())
                .email(email)
                .password(passwordEncoder.encode(request.password()))  // stored as a BCrypt hash, never plain text
                .build();
        makeAdminIfConfigured(user);
        userRepository.save(user);
        return toResponse(user);
    }

    @Transactional  // so a role change from makeAdminIfConfigured() is saved
    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        User user = userRepository.findByEmail(email)
                .filter(u -> passwordEncoder.matches(request.password(), u.getPassword()))
                // Same message for "no such user" and "wrong password", so attackers can't probe which emails exist
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        makeAdminIfConfigured(user);
        return toResponse(user);
    }

    /** The first admin has to come from somewhere: the email in app.admin-email gets the ADMIN role. */
    private void makeAdminIfConfigured(User user) {
        if (!adminEmail.isBlank() && user.getEmail().equals(adminEmail.trim().toLowerCase())) {
            user.setRole(Role.ADMIN);
        }
    }

    private AuthResponse toResponse(User user) {
        return new AuthResponse(jwtService.generateToken(user), UserResponse.from(user));
    }
}
