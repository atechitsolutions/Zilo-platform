package in.bazaar.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpService {
    private final JavaMailSender mailSender;
    private final Map<String, OtpEntry> otpStore = new ConcurrentHashMap<>();

    private record OtpEntry(String otp, Instant expiry, String purpose) {}

    public OtpService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendOtp(String email, String purpose) {
        email = email.toLowerCase().trim();
        String otp = String.format("%06d", new java.util.Random().nextInt(999999));
        Instant expiry = Instant.now().plusSeconds(600);
        otpStore.put(email, new OtpEntry(otp, expiry, purpose));

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("Bazaar - Your OTP Code");
            message.setText("Your OTP code is: " + otp + ". It expires in 10 minutes.");
            mailSender.send(message);
        } catch (Exception e) {
            System.out.println("OTP for " + email + " (" + purpose + "): " + otp);
        }
    }

    public boolean verifyOtp(String email, String otp, String purpose) {
        email = email.toLowerCase().trim();
        OtpEntry entry = otpStore.get(email);
        if (entry == null) return false;
        if (entry.expiry().isBefore(Instant.now())) {
            otpStore.remove(email);
            return false;
        }
        if (!entry.otp().equals(otp)) return false;
        if (!entry.purpose().equals(purpose)) return false;
        otpStore.remove(email);
        return true;
    }

    public void clearOtp(String email) {
        otpStore.remove(email.toLowerCase().trim());
    }
}