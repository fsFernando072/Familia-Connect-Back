package school.sptech.FamiliaConnect.infraestructure.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import school.sptech.FamiliaConnect.application.ports.out.EmailPortOut;
import school.sptech.FamiliaConnect.infraestructure.config.RabbitMqConfig;
import school.sptech.FamiliaConnect.infraestructure.producer.dto.RedefinicaoSenhaMensagemDto;

@Component
public class RedefinicaoSenhaConsumer {

    private static final Logger log = LoggerFactory.getLogger(RedefinicaoSenhaConsumer.class);

    private static final String ASSUNTO = "Família Connect - Redefinição de senha";

    private final EmailPortOut emailPortOut;

    public RedefinicaoSenhaConsumer(EmailPortOut emailPortOut) {
        this.emailPortOut = emailPortOut;
    }

    @RabbitListener(queues = RabbitMqConfig.QUEUE_REDEFINICAO_SENHA)
    public void onMessage(RedefinicaoSenhaMensagemDto mensagem) {
        try {
            emailPortOut.enviar(mensagem.email(), ASSUNTO, montarCorpo(mensagem));
            log.info("[onMessage] E-mail de redefinição de senha enviado");
        } catch (Exception e) {
            // Sem isso o RabbitMQ recoloca a mensagem na fila para sempre (loop infinito se o SMTP estiver fora).
            // Rejeitando sem requeue, a mensagem vai para a DLQ (queue.redefinicao-senha.dlq) para análise.
            log.error("[onMessage] Falha ao enviar e-mail de redefinição de senha, enviando para a DLQ", e);
            throw new AmqpRejectAndDontRequeueException("Falha ao enviar e-mail de redefinição de senha", e);
        }
    }

    private String montarCorpo(RedefinicaoSenhaMensagemDto mensagem) {
        String nome = (mensagem.nome() == null || mensagem.nome().isBlank()) ? "" : " " + mensagem.nome();

        return """
                Olá%s!

                Recebemos uma solicitação para redefinir a senha da sua conta no Família Connect.
                Para criar uma nova senha, acesse o link abaixo (válido por %d minutos):

                %s

                Se você não fez essa solicitação, ignore este e-mail. Sua senha atual continua a mesma.
                """.formatted(nome, mensagem.expiraEmMinutos(), mensagem.linkRedefinicao());
    }
}
