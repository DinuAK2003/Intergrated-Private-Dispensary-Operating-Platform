package com.careflow.authentication_service.service;

import com.careflow.authentication_service.dto.request.ForgotPasswordRequest;
import com.careflow.authentication_service.dto.request.ResetPasswordRequest;
import com.careflow.authentication_service.entity.PasswordResetToken;
import com.careflow.authentication_service.entity.User;
import com.careflow.authentication_service.repository.PasswordResetTokenRepository;
import com.careflow.authentication_service.repository.UserRepository;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Set;

@Service
public class PasswordResetService {

    private static final Logger log =
            LoggerFactory.getLogger(PasswordResetService.class);

    private static final Set<String> ALLOWED_ROLES = Set.of(
            "DOCTOR",
            "ASSISTANT",
            "LAB_TECHNICIAN",
            "ADMIN"
    );

    private static final String GENERIC_MESSAGE =
            "If an eligible account exists for this email, "
            + "password reset instructions will be sent.";

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final SessionService sessionService;
    private final JavaMailSender mailSender;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.mail.from}")
    private String fromEmail;

    @Value("${app.mail.reset-token-expiration-minutes:15}")
    private long expirationMinutes;

    @Value("${app.mail.reset-frontend-url}")
    private String resetFrontendUrl;

    public PasswordResetService(
            UserRepository userRepository,
            PasswordResetTokenRepository tokenRepository,
            PasswordEncoder passwordEncoder,
            SessionService sessionService,
            JavaMailSender mailSender) {

        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.sessionService = sessionService;
        this.mailSender = mailSender;
    }

    // Request a password reset email
    @Transactional
    public String forgotPassword(ForgotPasswordRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(email)
                .orElse(null);

        // Always return the same response for unknown or ineligible accounts
        if (user == null || !isEligibleAccount(user)) {
            return GENERIC_MESSAGE;
        }

        // Remove previously issued reset tokens
        tokenRepository.deleteAllByUser_Id(user.getId());

        // Generate a cryptographically secure random token
        String rawToken = generateSecureToken();

        // Store only the SHA-256 hash
        String tokenHash = hashToken(rawToken);

        PasswordResetToken resetToken = PasswordResetToken.builder()
                .user(user)
                .tokenHash(tokenHash)
                .expiresAt(LocalDateTime.now().plusMinutes(expirationMinutes))
                .used(false)
                .build();

        tokenRepository.save(resetToken);

        // Send reset email
        try {

            sendResetEmail(user, rawToken);

            log.info(
                    "Password reset email successfully submitted for user ID: {}",
                    user.getId()
            );

        } catch (MailException | MessagingException exception) {

            // Log the actual email delivery error for debugging
            // Never log the raw reset token or account password
            log.error(
                    "CareFlow password reset email delivery failed. "
                    + "User ID: {}, Error type: {}",
                    user.getId(),
                    exception.getClass().getSimpleName(),
                    exception
            );

            // Remove unusable reset tokens
            tokenRepository.deleteAllByUser_Id(user.getId());

            return GENERIC_MESSAGE;
        }

        return GENERIC_MESSAGE;
    }

    // Reset password using a valid token
    @Transactional
    public String resetPassword(ResetPasswordRequest request) {

        if (!request.newPassword().equals(request.confirmPassword())) {
            throw new IllegalArgumentException(
                    "New password and confirm password do not match"
            );
        }

        // BCrypt supports a maximum of 72 UTF-8 bytes
        if (request.newPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new IllegalArgumentException(
                    "Password cannot exceed 72 UTF-8 bytes"
            );
        }

        String tokenHash = hashToken(request.token());

        PasswordResetToken resetToken = tokenRepository
                .findByTokenHashForUpdate(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid or expired password reset token"
                ));

        if (Boolean.TRUE.equals(resetToken.getUsed())
                || !resetToken.getExpiresAt().isAfter(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "Invalid or expired password reset token"
            );
        }

        User user = resetToken.getUser();

        if (!isEligibleAccount(user)) {
            throw new IllegalArgumentException(
                    "This account cannot reset its password"
            );
        }

        // Update the password using BCrypt
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);

        // Mark the reset token as used
        resetToken.setUsed(true);
        tokenRepository.save(resetToken);

        // Revoke every active session for security
        sessionService.revokeAllActiveSessions(user.getId());

        // Remove reset tokens after successful password change
        tokenRepository.deleteAllByUser_Id(user.getId());

        log.info(
                "Password successfully reset for user ID: {}",
                user.getId()
        );

        return "Password has been reset successfully. Please log in again.";
    }

    // Check whether the account is eligible for password reset
    private boolean isEligibleAccount(User user) {

        if (!Boolean.TRUE.equals(user.getEnabled())
                || Boolean.TRUE.equals(user.getPendingApproval())) {
            return false;
        }

        String roleName = user.getRole()
                .getName()
                .toUpperCase(Locale.ROOT);

        return ALLOWED_ROLES.contains(roleName);
    }

    // Generate a secure random token
    private String generateSecureToken() {

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }

    // Generate SHA-256 hash of the reset token
    private String hashToken(String token) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {

            throw new IllegalStateException(
                    "SHA-256 algorithm is not available",
                    exception
            );
        }
    }

    // Send the password reset email
    private void sendResetEmail(
            User user,
            String rawToken)
            throws MessagingException {

        String resetLink = UriComponentsBuilder
                .fromUriString(resetFrontendUrl)
                .queryParam("token", rawToken)
                .build()
                .encode()
                .toUriString();

        MimeMessage message = mailSender.createMimeMessage();

        MimeMessageHelper helper =
                new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(fromEmail);
        helper.setTo(user.getEmail());
        helper.setSubject("CareFlow - Password Reset");

        String emailContent =
                "<html>"
                + "<body style='font-family:Arial,sans-serif;'>"
                + "<h2>CareFlow Password Reset</h2>"
                + "<p>Hello " + escapeHtml(user.getFullName()) + ",</p>"
                + "<p>We received a request to reset your CareFlow password.</p>"
                + "<p>Click the button below to create a new password.</p>"
                + "<p><a href='" + resetLink + "' "
                + "style='background:#1769C4;color:white;"
                + "padding:12px 20px;text-decoration:none;"
                + "border-radius:5px;'>Reset Password</a></p>"
                + "<p>This link expires in "
                + expirationMinutes + " minutes.</p>"
                + "<p>If you did not request this change, "
                + "you can safely ignore this email.</p>"
                + "<p>CareFlow Team</p>"
                + "</body></html>";

        helper.setText(emailContent, true);

        mailSender.send(message);
    }

    // Escape user-provided text before inserting it into HTML
    private String escapeHtml(String value) {

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}