package vn.iotstar.service.impl;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import vn.iotstar.service.EmailService;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {
    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);
    private final JavaMailSender mailSender;
    private final Map<String, String> lastDevOtpByEmail = new ConcurrentHashMap<>();

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Override
    public void sendOtp(String email, String otp, String subject) {
        lastDevOtpByEmail.put(email.toLowerCase(), otp);

        if (isPlaceholderMailConfig()) {
            log.info("[DEMO OTP] To: {} | Subject: {} | OTP: {}", email, subject, otp);
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject(subject);
            message.setText("""
                    Xin chào,

                    Mã OTP của bạn là: %s

                    OTP có hiệu lực trong 5 phút và chỉ sử dụng một lần.
                    Không chia sẻ mã này cho người khác.
                    """.formatted(otp));
            mailSender.send(message);
            lastDevOtpByEmail.remove(email.toLowerCase());
        } catch (Exception ex) {
            log.warn("Không gửi được SMTP thật ({}), chuyển sang chế độ Demo OTP: {} -> {}",
                    ex.getMessage(), email, otp);
        }
    }

    public String getDevOtp(String email) {
        return email == null ? null : lastDevOtpByEmail.get(email.toLowerCase());
    }

    private boolean isPlaceholderMailConfig() {
        return mailUsername == null || mailUsername.isBlank()
                || mailUsername.contains("your_email")
                || mailUsername.contains("abc@gmail.com")
                || mailUsername.contains("dfdfdf");
    }
}
