package com.example.api.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;

@Configuration
public class RabbitMQConfig {

    @Value("${rabbitmq.exchange}")
    private String exchangeName;

    @Value("${rabbitmq.queue.cnn}")
    private String cnnQueueName;

    @Value("${rabbitmq.queue.api}")
    private String apiQueueName;

    @Value("${rabbitmq.routing-key.cnn}")
    private String cnnRoutingKey;

    @Value("${rabbitmq.routing-key.api}")
    private String apiRoutingKey;

    @Bean
    public Queue cnnQueue() {
        return new Queue(cnnQueueName, true);
    }

    @Bean
    public Queue apiQueue() {
        return new Queue(apiQueueName, true);
    }

    @Bean
    public DirectExchange exchange() {
        return new DirectExchange(exchangeName, true, false);
    }

    @Bean
    public Binding cnnBinding() {
        return BindingBuilder
                .bind(cnnQueue())
                .to(exchange())
                .with(cnnRoutingKey);
    }

    @Bean
    public Binding apiBinding() {
        return BindingBuilder
                .bind(apiQueue())
                .to(exchange())
                .with(apiRoutingKey);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
