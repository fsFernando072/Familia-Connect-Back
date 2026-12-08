package school.sptech.FamiliaConnect.infraestructure.email;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import school.sptech.FamiliaConnect.application.ports.out.EmailPortOut;

@Component
public class EmailSmtpSender implements EmailPortOut {

    private final JavaMailSender mailSender;
    private final String remetente;

    public EmailSmtpSender(JavaMailSender mailSender, @Value("${app.mail.from}") String remetente) {
        this.mailSender = mailSender;
        this.remetente = remetente;
    }

    @Override
    public void enviar(String destinatario, String assunto, String corpo) {
        SimpleMailMessage mensagem = new SimpleMailMessage();
        mensagem.setFrom(remetente);
        mensagem.setTo(destinatario);
        mensagem.setSubject(assunto);
        mensagem.setText(corpo);

        mailSender.send(mensagem);
    }
}
