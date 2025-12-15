package com.biblioteca.app.servicio;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.email.enabled:false}")
    private boolean emailEnabled;

    @Value("${app.email.from}")
    private String fromEmail;

    @Value("${app.name}")
    private String appName;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Envía un código de recuperación de contraseña por email
     */
    public void enviarCodigoRecuperacion(String destinatario, String codigo, String nombreUsuario) {
        if (!emailEnabled) {
            System.out.println("=================================================");
            System.out.println("MODO DESARROLLO - Email desactivado");
            System.out.println("Para activar emails, configura:");
            System.out.println("EMAIL_USERNAME=tu-email@gmail.com");
            System.out.println("EMAIL_PASSWORD=tu-app-password");
            System.out.println("EMAIL_ENABLED=true");
            System.out.println("=================================================");
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(destinatario);
            helper.setSubject("Código de Recuperación de Contraseña - " + appName);

            String htmlContent = construirEmailHTML(codigo, nombreUsuario);
            helper.setText(htmlContent, true);

            mailSender.send(message);

            System.out.println("✅ Email enviado exitosamente a: " + destinatario);

        } catch (MessagingException e) {
            System.err.println("❌ Error al enviar email: " + e.getMessage());
            e.printStackTrace();
            // No lanzar excepción para no bloquear el flujo
        }
    }

    /**
     * Construye el contenido HTML del email
     */
    private String construirEmailHTML(String codigo, String nombreUsuario) {
        return """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                    <style>
                        body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                        .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                        .header { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                                  color: white; padding: 30px; text-align: center; border-radius: 10px 10px 0 0; }
                        .content { background: #f9f9f9; padding: 30px; border-radius: 0 0 10px 10px; }
                        .code-box { background: white; border: 2px solid #667eea; border-radius: 8px;
                                    padding: 20px; text-align: center; margin: 20px 0; }
                        .code { font-size: 32px; font-weight: bold; color: #667eea;
                                letter-spacing: 8px; font-family: 'Courier New', monospace; }
                        .warning { background: #fff3cd; border-left: 4px solid #ffc107;
                                   padding: 15px; margin: 20px 0; }
                        .footer { text-align: center; color: #666; font-size: 12px; margin-top: 20px; }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="header">
                            <h1>%s</h1>
                            <p>Recuperación de Contraseña</p>
                        </div>
                        <div class="content">
                            <p>Hola <strong>%s</strong>,</p>
                            <p>Recibimos una solicitud para restablecer la contraseña de tu cuenta.</p>
                            <p>Tu código de verificación es:</p>

                            <div class="code-box">
                                <div class="code">%s</div>
                            </div>

                            <p>Ingresa este código en la página de recuperación para continuar.</p>

                            <div class="warning">
                                <strong>⚠️ Importante:</strong>
                                <ul>
                                    <li>Este código expira en <strong>15 minutos</strong></li>
                                    <li>Solo puede usarse una vez</li>
                                    <li>Si no solicitaste este cambio, ignora este mensaje</li>
                                </ul>
                            </div>

                            <p>Saludos,<br>El equipo de %s</p>
                        </div>
                        <div class="footer">
                            <p>Este es un mensaje automático, por favor no respondas a este correo.</p>
                        </div>
                    </div>
                </body>
                </html>
                """.formatted(appName, nombreUsuario, codigo, appName);
    }
}
