package in.bazaar.api;

import in.bazaar.domain.User;
import in.bazaar.repo.UserRepository;
import in.bazaar.security.JwtService;
import in.bazaar.service.OtpService;
import in.bazaar.service.EmailService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final OtpService otpService;
    private final EmailService emailService;
    @Value("${app.frontend-url:http://localhost:5173}")
    private String frontendUrl;

    public AuthController(UserRepository u, PasswordEncoder e, JwtService j, OtpService otp, EmailService email) {
        users = u; encoder = e; jwt = j; otpService = otp; emailService = email;
    }

    public record Register(@NotBlank String name, @Email @NotBlank String email, @Size(min = 8) String password) {}
    public record Login(@Email String email, @NotBlank String password) {}
    public record SendOtp(@Email @NotBlank String email, @NotBlank String purpose) {}
    public record VerifyOtp(@Email @NotBlank String email, @NotBlank String otp, @NotBlank String purpose) {}
    public record ResetPassword(@Email @NotBlank String email, @NotBlank String otp, @Size(min = 8) String newPassword) {}

    @PostMapping("/register")
    public Map<String, Object> register(@Valid @RequestBody Register r) {
        if (users.existsByEmail(r.email().toLowerCase())) throw new IllegalArgumentException("Email is already registered");
        User u = new User(r.name().trim(), r.email().toLowerCase(), encoder.encode(r.password()));
        users.save(u);
        emailService.sendWelcomeEmail(u.getEmail(), u.getName());
        otpService.sendOtp(u.getEmail(), "EMAIL_VERIFICATION");
        return Map.of("accessToken", jwt.generate(u.getEmail(), u.getRole()),
            "user", Map.of("id", u.getId(), "name", u.getName(), "email", u.getEmail(), "role", u.getRole()),
            "requiresEmailVerification", true);
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Login r) {
        User u = users.findByEmail(r.email().toLowerCase()).orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        if (!encoder.matches(r.password(), u.password)) throw new IllegalArgumentException("Invalid email or password");
        return Map.of("accessToken", jwt.generate(u.getEmail(), u.getRole()),
            "user", Map.of("id", u.getId(), "name", u.getName(), "email", u.getEmail(), "role", u.getRole()));
    }

    @PostMapping("/send-otp")
    public Map<String, Object> sendOtp(@Valid @RequestBody SendOtp r) {
        otpService.sendOtp(r.email(), r.purpose());
        return Map.of("sent", true, "purpose", r.purpose());
    }

    @PostMapping("/verify-otp")
    public Map<String, Object> verifyOtp(@Valid @RequestBody VerifyOtp r) {
        boolean valid = otpService.verifyOtp(r.email(), r.otp(), r.purpose());
        if (!valid) throw new IllegalArgumentException("Invalid or expired OTP");
        if ("EMAIL_VERIFICATION".equals(r.purpose())) {
            User u = users.findByEmail(r.email().toLowerCase()).orElseThrow(() -> new IllegalArgumentException("User not found"));
            u.setEmailVerified(true);
            users.save(u);
        }
        return Map.of("verified", true);
    }

    @PostMapping("/forgot-password")
    public Map<String, Object> forgotPassword(@Valid @RequestBody SendOtp r) {
        if (!users.existsByEmail(r.email().toLowerCase())) throw new IllegalArgumentException("Email not found");
        otpService.sendOtp(r.email(), "PASSWORD_RESET");
        return Map.of("sent", true);
    }

    @PostMapping("/reset-password")
    public Map<String, Object> resetPassword(@Valid @RequestBody ResetPassword r) {
        boolean valid = otpService.verifyOtp(r.email(), r.otp(), "PASSWORD_RESET");
        if (!valid) throw new IllegalArgumentException("Invalid or expired OTP");
        User u = users.findByEmail(r.email().toLowerCase()).orElseThrow(() -> new IllegalArgumentException("User not found"));
        u.setPassword(encoder.encode(r.newPassword()));
        users.save(u);
        return Map.of("reset", true);
    }

    @PostMapping("/refresh")
    public Map<String, Object> refresh(@RequestHeader("Authorization") String auth) {
        if (auth == null || !auth.startsWith("Bearer ")) throw new IllegalArgumentException("Missing token");
        String token = auth.substring(7);
        var claims = jwt.parse(token);
        return Map.of("accessToken", jwt.generate(claims.getSubject(), claims.get("role", String.class)));
    }

    @PostMapping("/logout")
    public Map<String, Object> logout() {
        return Map.of("loggedOut", true);
    }
}
