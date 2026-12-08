package school.sptech.FamiliaConnect.infraestructure.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    public static final String EXCHANGE_CARTEIRINHAS = "familia.carteirinhas";
    public static final String BINDING_CARTEIRINHAS = "binding.carteirinhas";
    public static final String QUEUE_CARTEIRINHAS = "queue.carteirinhas";
    public static final String QUEUE_RESPOSTA_CARTEIRINHAS = "queue.resposta";
    public static final String ROUTING_RESPOSTA_CARTEIRINHAS = "routing.resposta";

    public static final String EXCHANGE_REDEFINICAO_SENHA = "familia.redefinicao-senha";
    public static final String BINDING_REDEFINICAO_SENHA = "binding.redefinicao-senha";
    public static final String QUEUE_REDEFINICAO_SENHA = "queue.redefinicao-senha";

    // Dead Letter: para onde vão as mensagens que o consumer rejeitou (ex.: falha no envio do e-mail).
    public static final String EXCHANGE_REDEFINICAO_SENHA_DLX = "familia.redefinicao-senha.dlx";
    public static final String BINDING_REDEFINICAO_SENHA_DLQ = "binding.redefinicao-senha.dlq";
    public static final String QUEUE_REDEFINICAO_SENHA_DLQ = "queue.redefinicao-senha.dlq";

    @Bean
    public DirectExchange carteirinhasExchange() {
        return new DirectExchange(EXCHANGE_CARTEIRINHAS);
    }

    @Bean
    public Queue carteirinhasQueue() {
        return new Queue(QUEUE_CARTEIRINHAS, true);
    }

    @Bean
    public Binding carteirinhasBinding(Queue carteirinhasQueue, DirectExchange carteirinhasExchange) {
        return BindingBuilder.bind(carteirinhasQueue).to(carteirinhasExchange).with(BINDING_CARTEIRINHAS);
    }

    @Bean
    public Queue respostaCarteirinhasQueue() {
        return new Queue(QUEUE_RESPOSTA_CARTEIRINHAS, true);
    }

    @Bean
    public Binding respostaCarteirinhasBinding(Queue respostaCarteirinhasQueue, DirectExchange carteirinhasExchange) {
        return BindingBuilder.bind(respostaCarteirinhasQueue).to(carteirinhasExchange).with(ROUTING_RESPOSTA_CARTEIRINHAS);
    }

    @Bean
    public DirectExchange redefinicaoSenhaExchange() {
        return new DirectExchange(EXCHANGE_REDEFINICAO_SENHA);
    }

    @Bean
    public Queue redefinicaoSenhaQueue() {
        return QueueBuilder.durable(QUEUE_REDEFINICAO_SENHA)
                .deadLetterExchange(EXCHANGE_REDEFINICAO_SENHA_DLX)
                .deadLetterRoutingKey(BINDING_REDEFINICAO_SENHA_DLQ)
                .build();
    }

    @Bean
    public Binding redefinicaoSenhaBinding(Queue redefinicaoSenhaQueue, DirectExchange redefinicaoSenhaExchange) {
        return BindingBuilder.bind(redefinicaoSenhaQueue).to(redefinicaoSenhaExchange).with(BINDING_REDEFINICAO_SENHA);
    }

    @Bean
    public DirectExchange redefinicaoSenhaDlxExchange() {
        return new DirectExchange(EXCHANGE_REDEFINICAO_SENHA_DLX);
    }

    @Bean
    public Queue redefinicaoSenhaDlq() {
        return new Queue(QUEUE_REDEFINICAO_SENHA_DLQ, true);
    }

    @Bean
    public Binding redefinicaoSenhaDlqBinding(Queue redefinicaoSenhaDlq, DirectExchange redefinicaoSenhaDlxExchange) {
        return BindingBuilder.bind(redefinicaoSenhaDlq).to(redefinicaoSenhaDlxExchange).with(BINDING_REDEFINICAO_SENHA_DLQ);
    }

    @Bean
    public MessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
