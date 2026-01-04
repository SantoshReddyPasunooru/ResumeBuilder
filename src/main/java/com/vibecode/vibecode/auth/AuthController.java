package com.vibecode.vibecode.auth;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vibecode.vibecode.profile.Profile;
import com.vibecode.vibecode.profile.ProfileRepository;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/auth")
// Beginner note: allow the frontend (on any localhost port) to call these APIs with cookies.
@CrossOrigin(originPatterns = "http://localhost:*", allowCredentials = "true")
public class AuthController {
    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher = new PasswordHasher();
    private final ProfileRepository profileRepository;

    public AuthController(UserRepository userRepository, ProfileRepository profileRepository) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
    }

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signup(@RequestBody AuthRequest request, HttpSession session) {
        if (request.email() == null || request.email().isBlank()
                || request.password() == null || request.password().isBlank()) {
            return ResponseEntity.badRequest().body(new AuthResponse(false, "Email and password are required.", null));
        }

        if (userRepository.findByEmail(request.email()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new AuthResponse(false, "Email is already registered.", null));
        }

        User user = new User();
        // Beginner note: store emails in a consistent format.
        user.setEmail(request.email().trim().toLowerCase());
        // Beginner note: we never store the raw password, only a secure hash.
        user.setPasswordHash(passwordHasher.hash(request.password()));
        userRepository.save(user);

        // Beginner note: save the userId in the session so later requests know who is logged in.
        session.setAttribute("userId", user.getId());
        return ResponseEntity.ok(new AuthResponse(true, "Signup successful.", null));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request, HttpSession session) {
        if (request.email() == null || request.email().isBlank()
                || request.password() == null || request.password().isBlank()) {
            return ResponseEntity.badRequest().body(new AuthResponse(false, "Email and password are required.", null));
        }

        return userRepository.findByEmail(request.email().trim().toLowerCase())
                .map(user -> {
                    if (passwordHasher.matches(request.password(), user.getPasswordHash())) {
                        session.setAttribute("userId", user.getId());
                        // Beginner note: fetch only the profile id so we do not load the resume file.
                        Long profileId = profileRepository.findProfileIdByUserId(user.getId()).orElse(null);
                        return ResponseEntity.ok(new AuthResponse(true, "Login successful.", profileId));
                    }
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(new AuthResponse(false, "Invalid email or password.", null));
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new AuthResponse(false, "Invalid email or password.", null)));
    }

    @PostMapping("/logout")
    public ResponseEntity<AuthResponse> logout(HttpSession session) {
        // Beginner note: invalidating the session logs the user out.
        session.invalidate();
        return ResponseEntity.ok(new AuthResponse(true, "Logged out.", null));
    }

    @GetMapping("/me")
    public ResponseEntity<AuthMeResponse> me(HttpSession session) {
        // Beginner note: this tells the frontend who is logged in (if anyone).
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new AuthMeResponse(false, null, null));
        }

        // Beginner note: fetch only the profile id so we do not load the resume file.
        Long profileId = profileRepository.findProfileIdByUserId(userId).orElse(null);
        return ResponseEntity.ok(new AuthMeResponse(true, userId, profileId));
    }

    public record AuthRequest(String email, String password) {}

    public record AuthResponse(boolean success, String message, Long profileId) {}

    public record AuthMeResponse(boolean authenticated, Long userId, Long profileId) {}
}
