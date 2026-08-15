package com.zingo.integrations.zingoecommerce.order.domain.user.service;

import com.resend.Resend;
import com.resend.core.exception.ResendException;
import com.resend.services.emails.model.CreateEmailOptions;
import com.resend.services.emails.model.CreateEmailResponse;
import com.zingo.integrations.zingoecommerce.order.config.MailProperties;
import com.zingo.integrations.zingoecommerce.order.config.ResendProperties;
//import jakarta.mail.MessagingException;
//import jakarta.mail.internet.InternetAddress;
//import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
//import org.springframework.mail.MailException;
//import org.springframework.mail.javamail.JavaMailSender;
//import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;

@Slf4j
@Service
public class EmailService {

    //private final JavaMailSender mailSender;
    private final MailProperties mailProperties;
    private final Resend resend;

   /* public EmailService(JavaMailSender mailSender, MailProperties mailProperties, ResendProperties resendProperties) {
        this.mailSender = mailSender;
        this.mailProperties = mailProperties;
        this.resend = new Resend(resendProperties.getApiKey());
    }*/

    public EmailService(MailProperties mailProperties, ResendProperties resendProperties) {
        this.mailProperties = mailProperties;
        this.resend = new Resend(resendProperties.getApiKey());
    }

   /* public void sendOtp(String toEmail, String firstname, String otpCode) {
        log.info("Attempting to send OTP email to: {}", toEmail);
        log.debug("Mail config — from: {}, fromName: {}", mailProperties.getFrom(), mailProperties.getFromName());
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(
                    new InternetAddress(mailProperties.getFrom(), mailProperties.getFromName())
            );
            helper.setTo(toEmail);
            helper.setSubject("Your Zingo verification code");
            helper.setText(buildOtpEmailBody(firstname, otpCode), true);

            mailSender.send(message);
            log.info("OTP email sent successfully to: {}", toEmail);

        } catch (MessagingException e) {
            log.error("MessagingException while sending OTP to {}: {}", toEmail, e.getMessage(), e);
            throw new RuntimeException("Failed to send OTP email to " + toEmail, e);
        } catch (UnsupportedEncodingException e) {
            log.error("UnsupportedEncodingException while sending OTP to {}: {}", toEmail, e.getMessage(), e);
            throw new RuntimeException("Failed to send OTP email to " + toEmail, e);
        } catch (MailException e) {
            log.error("MailException while sending OTP to {} — root cause: {}", toEmail, e.getMessage(), e);
            throw new RuntimeException("Mail server error when sending to " + toEmail, e);
        } catch (Exception e) {
            log.error("Unexpected error while sending OTP to {}: {}", toEmail, e.getMessage(), e);
            throw new RuntimeException("Failed to send OTP email to " + toEmail, e);
        }
    }*/

    public void sendOtpResend(String toEmail, String firstname, String otpCode) {
        log.info("Attempting to send OTP email to: {}", toEmail);

        try {
            CreateEmailOptions params = CreateEmailOptions.builder()
                    .from(mailProperties.getFromName() + " <" + mailProperties.getFrom() + ">")
                    .to(toEmail)
                    .subject("Your Zingo verification code")
                    .html(buildOtpEmailBody(firstname, otpCode))
                    .build();

            CreateEmailResponse response = resend.emails().send(params);

            log.info("OTP email sent successfully to: {} — id: {}",
                    toEmail, response.getId());

        } catch (ResendException e) {
            log.error("ResendException while sending OTP to {}: {}", toEmail, e.getMessage(), e);
            throw new RuntimeException("Failed to send OTP email to " + toEmail, e);
        } catch (Exception e) {
            log.error("Unexpected error while sending OTP to {}: {}", toEmail, e.getMessage(), e);
            throw new RuntimeException("Failed to send OTP email to " + toEmail, e);
        }
    }

    private String buildOtpEmailBody(String firstname, String otpCode) {
        return """
            <html>
              <body style="font-family: Arial, sans-serif; color: #333; max-width: 480px; margin: auto;">
                <h2 style="color: #4A90E2;">Verify your email</h2>
                <p>Hi %s,</p>
                <p>Use the code below to complete your Zingo registration:</p>
                <div style="
                  font-size: 36px;
                  font-weight: bold;
                  letter-spacing: 8px;
                  color: #4A90E2;
                  padding: 16px 24px;
                  background: #F0F4FF;
                  border-radius: 8px;
                  display: inline-block;
                  margin: 16px 0;
                ">%s</div>
                <p style="color: #888; font-size: 13px;">
                  This code expires in <strong>10 minutes</strong>.<br/>
                  If you didn't request this, you can safely ignore this email.
                </p>
                <hr style="border: none; border-top: 1px solid #eee; margin: 24px 0;" />
                <p style="font-size: 12px; color: #aaa;">© Zingo. All rights reserved.</p>
              </body>
            </html>
            """.formatted(firstname, otpCode);
    }
}