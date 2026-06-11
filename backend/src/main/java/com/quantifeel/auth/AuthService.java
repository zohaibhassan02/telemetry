package com.quantifeel.auth;

import com.quantifeel.auth.dto.AuthResponse;
import com.quantifeel.auth.dto.LoginRequest;
import com.quantifeel.auth.dto.RegisterRequest;
import com.quantifeel.common.DuplicateResourceException;
import com.quantifeel.user.Role;
import com.quantifeel.user.User;
import com.quantifeel.user.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Registration and login. Passwords are BCrypt-hashed on the way in and never
 * read back out; login delegates credential checking to the
 * {@link AuthenticationManager} and issues a JWT on success.
 */
@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserRepository users,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    /** Creates an OPERATOR account and returns a freshly-issued token. */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (users.existsByEmail(request.email())) {
            throw new DuplicateResourceException("email already registered");
        }
        User user = new User(
                request.email(),
                passwordEncoder.encode(request.password()),
                Role.OPERATOR);
        users.save(user);
        return token(user);
    }

    /**
     * Verifies credentials and returns a token.
     *
     * @throws org.springframework.security.authentication.BadCredentialsException
     *         if the email/password pair is invalid (mapped to HTTP 401)
     */
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        // Authentication succeeded, so the user is guaranteed to exist.
        User user = users.findByEmail(request.email()).orElseThrow();
        return token(user);
    }

    private AuthResponse token(User user) {
        return AuthResponse.bearer(
                jwtService.generateToken(user),
                jwtService.getExpirationMs(),
                user.getEmail(),
                user.getRole());
    }
}
