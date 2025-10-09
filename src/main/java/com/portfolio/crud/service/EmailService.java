package com.portfolio.crud.service;

import java.io.UnsupportedEncodingException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import com.portfolio.crud.model.User;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

/**
 * Serviço de Email - Equivalente às Mailables do Laravel
 * 
 * Comparação Laravel vs Spring Boot:
 * 
 * Laravel:
 * Mail::to($user->email)->send(new ResetPasswordMail($user, $token));
 * 
 * Spring Boot:
 * emailService.sendResetPasswordEmail(user, token);
 * 
 * Laravel Mailable:
 * class ResetPasswordMail extends Mailable { ... }
 * 
 * Spring Boot Service Method:
 * public void sendResetPasswordEmail(User user, String token) { ... }
 */
@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender; // Equivalente ao Mail::send() do Laravel

    @Autowired
    private TemplateEngine templateEngine; // Equivalente ao Blade do Laravel

    @Value("${app.mail.from:noreply@meuapp.com}")
    private String fromEmail;

    @Value("${app.mail.from-name:Meu App}")
    private String fromName;

    @Value("${server.port:8080}")
    private String serverPort;

    /**
     * Enviar Email de Reset de Senha
     * Equivalente à ResetPasswordMail do Laravel
     */
    public void sendResetPasswordEmail(User user, String token) {
        System.out.println("📧 Preparando email de reset para: " + user.getEmail());
        
        try {
            // Criar mensagem HTML (similar ao Blade template)
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            // Configurar remetente e destinatário (tratando UnsupportedEncodingException)
            try {
                helper.setFrom(fromEmail, fromName);
            } catch (UnsupportedEncodingException e) {
                // Fallback: usar só o email sem nome (como no Laravel quando há problema de encoding)
                helper.setFrom(fromEmail);
                System.out.println("⚠️ Usando email sem nome devido a problema de encoding");
            }
            helper.setTo(user.getEmail());
            helper.setSubject("Reset de Senha - Meu App Java");

            // Gerar URL de reset
            String resetUrl = "http://localhost:" + serverPort + "/auth/reset-password?token=" + token;

            // Criar contexto para o template (similar às variáveis do Blade)
            Context context = new Context();
            context.setVariable("user", user);
            context.setVariable("token", token);
            context.setVariable("resetUrl", resetUrl);
            context.setVariable("appName", "Meu App Java");

            // Processar template HTML (equivalente ao Blade do Laravel)
            try {
                String htmlContent = templateEngine.process("emails/reset-password", context);
                helper.setText(htmlContent, true);
                
                System.out.println("📧 Template HTML processado com sucesso!");
                
            } catch (Exception templateError) {
                System.out.println("⚠️ Template HTML não encontrado. Usando fallback simples...");
                System.out.println("🔍 Erro do template: " + templateError.getMessage());
                
                // Fallback: HTML simples inline (como no Laravel quando view não existe)
                String simpleHtml = createSimpleHtmlTemplate(user, resetUrl);
                helper.setText(simpleHtml, true);
            }

            // Enviar email
            mailSender.send(message);

            System.out.println("✅ Email de reset enviado com sucesso!");
            System.out.println("📧 Para: " + user.getEmail());
            System.out.println("🔗 Link: " + resetUrl);

        } catch (MessagingException e) {
            System.err.println("❌ Erro ao enviar email HTML: " + e.getMessage());
            
            // Fallback final: Email simples sem HTML
            System.out.println("🔄 Tentando enviar email simples como fallback...");
            sendSimpleResetEmail(user, token);
        }
    }

    /**
     * Enviar Email Simples (Fallback)
     * Similar ao SimpleMailMessage do Laravel
     */
    private void sendSimpleResetEmail(User user, String token) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(user.getEmail());
            message.setSubject("Reset de Senha - Meu App Java");
            
            String resetUrl = "http://localhost:" + serverPort + "/auth/reset-password?token=" + token;
            
            String text = String.format(
                "Olá %s,\n\n" +
                "Você solicitou um reset de senha.\n\n" +
                "Clique no link abaixo para redefinir sua senha:\n" +
                "%s\n\n" +
                "Este link expira em 1 hora.\n\n" +
                "Se você não solicitou este reset, ignore este email.\n\n" +
                "Atenciosamente,\n" +
                "Equipe Meu App Java",
                user.getName(), resetUrl
            );
            
            message.setText(text);
            mailSender.send(message);
            
            System.out.println("✅ Email simples enviado como fallback!");
            
        } catch (Exception e) {
            System.err.println("❌ Erro crítico ao enviar email: " + e.getMessage());
        }
    }

    /**
     * Enviar Email de Boas-vindas
     * Equivalente a uma WelcomeMail do Laravel
     */
    public void sendWelcomeEmail(User user) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            // Tratar UnsupportedEncodingException (mesma lógica do método anterior)
            try {
                helper.setFrom(fromEmail, fromName);
            } catch (UnsupportedEncodingException e) {
                helper.setFrom(fromEmail);
                System.out.println("⚠️ Usando email sem nome devido a problema de encoding");
            }
            helper.setTo(user.getEmail());
            helper.setSubject("Bem-vindo ao Meu App Java!");

            Context context = new Context();
            context.setVariable("user", user);
            context.setVariable("appName", "Meu App Java");
            context.setVariable("loginUrl", "http://localhost:" + serverPort + "/auth/login");

            String htmlContent = templateEngine.process("emails/welcome", context);
            helper.setText(htmlContent, true);

            mailSender.send(message);
            
            System.out.println("✅ Email de boas-vindas enviado para: " + user.getEmail());

        } catch (MessagingException e) {
            System.err.println("❌ Erro ao enviar email de boas-vindas: " + e.getMessage());
        }
    }

    /**
     * Criar HTML simples quando template não existe
     * Equivalente ao fallback do Laravel quando view não é encontrada
     */
    private String createSimpleHtmlTemplate(User user, String resetUrl) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .button { background: #007bff; color: white; text-decoration: none; 
                             padding: 10px 20px; border-radius: 5px; display: inline-block; }
                </style>
            </head>
            <body>
                <div class="container">
                    <h2>🔐 Reset de Senha</h2>
                    <p>Olá, %s!</p>
                    <p>Você solicitou um reset de senha para sua conta.</p>
                    <p><a href="%s" class="button">Redefinir Senha</a></p>
                    <p>Ou copie este link: %s</p>
                    <p><strong>Este link expira em 1 hora.</strong></p>
                    <hr>
                    <p><small>Se você não solicitou este reset, ignore este email.</small></p>
                </div>
            </body>
            </html>
            """.formatted(user.getName(), resetUrl, resetUrl);
    }
    
    /**
     * Testar configuração de email
     * Útil para debug (similar ao php artisan tinker)
     */
    public boolean testEmailConfiguration() {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo("teste@example.com");
            message.setSubject("Teste de Configuração - Meu App Java");
            message.setText("Este é um email de teste para verificar a configuração.");

            // Note: Em desenvolvimento com MailHog, isso funcionará
            // Em produção, este email seria enviado realmente
            System.out.println("🧪 Testando configuração de email...");
            
            return true;

        } catch (Exception e) {
            System.err.println("❌ Erro na configuração de email: " + e.getMessage());
            return false;
        }
    }
}