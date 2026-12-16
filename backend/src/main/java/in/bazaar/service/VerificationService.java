package in.bazaar.service;

import in.bazaar.domain.User;
import in.bazaar.domain.UserVerification;
import in.bazaar.repo.UserRepository;
import in.bazaar.repo.UserVerificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class VerificationService {
    private final UserRepository userRepository;
    private final UserVerificationRepository verificationRepository;

    public VerificationService(UserRepository userRepository, UserVerificationRepository verificationRepository) {
        this.userRepository = userRepository;
        this.verificationRepository = verificationRepository;
    }

    public UserVerification requestVerification(Long userId, String verificationType, String providerReference) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        UserVerification existing = verificationRepository.findByUserIdAndVerificationTypeAndStatus(userId, verificationType, "PENDING");
        if (existing != null) {
            throw new IllegalArgumentException("Verification already pending");
        }
        UserVerification v = new UserVerification();
        v.userId = userId;
        v.verificationType = verificationType;
        v.providerReference = providerReference;
        v.status = "PENDING";
        v.expiresAt = Instant.now().plusSeconds(86400);
        v.createdAt = Instant.now();
        return verificationRepository.save(v);
    }

    public UserVerification verify(Long userId, String verificationType, String status, String providerReference) {
        UserVerification v = verificationRepository.findByUserIdAndVerificationTypeAndStatus(userId, verificationType, "PENDING");
        if (v == null) {
            throw new IllegalArgumentException("No pending verification found");
        }
        v.status = status;
        v.providerReference = providerReference;
        if ("VERIFIED".equals(status)) {
            v.verifiedAt = Instant.now();
            if ("MOBILE".equals(verificationType)) {
                User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
                user.phoneVerified = true;
                userRepository.save(user);
            } else if ("EMAIL".equals(verificationType)) {
                User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
                user.emailVerified = true;
                userRepository.save(user);
            }
        }
        return verificationRepository.save(v);
    }

    public List<UserVerification> getVerifications(Long userId) {
        return verificationRepository.findByUserIdAndStatus(userId, "VERIFIED");
    }

    public boolean isVerified(Long userId, String verificationType) {
        return verificationRepository.existsByUserIdAndVerificationTypeAndStatus(userId, verificationType, "VERIFIED");
    }
}