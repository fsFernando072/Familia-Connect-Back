package school.sptech.FamiliaConnect.infraestructure.producer;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import school.sptech.FamiliaConnect.application.ports.out.RedefinicaoSenhaPortOut;
import school.sptech.FamiliaConnect.infraestructure.config.RabbitMqConfig;
import school.sptech.FamiliaConnect.infraestructure.producer.dto.RedefinicaoSenhaMensagemDto;

@Component
public class RedefinicaoSenhaProducer implements RedefinicaoSenhaPortOut {

    private final RabbitTemplate rabbitTemplate;

    public RedefinicaoSenhaProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void enviar(RedefinicaoSenhaMensagemDto mensagem) {
        rabbitTemplate.convertAndSend(
                RabbitMqConfig.EXCHANGE_REDEFINICAO_SENHA,
                RabbitMqConfig.BINDING_REDEFINICAO_SENHA,
                mensagem);
    }
}
