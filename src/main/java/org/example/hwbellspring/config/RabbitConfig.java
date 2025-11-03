package org.example.hwbellspring.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;

@Configuration
public class RabbitConfig {

    @Value("${rabbitmq.queue.car}")
    private String carQueue;

    @Value("${rabbitmq.exchange.car}")
    private String carExchange;

    @Value("${rabbitmq.routing-key.car}")
    private String carRoutingKey;

    @Value("${rabbitmq.queue.client}")
    private String clientQueue;

    @Value("${rabbitmq.exchange.client}")
    private String clientExchange;

    @Value("${rabbitmq.routing-key.client}")
    private String clientRoutingKey;

    // — existing queues/exchanges/bindings (kept) —

    @Bean
    public Queue carQueue() {
        return new Queue(carQueue, true);
    }

    @Bean
    public DirectExchange carExchange() {
        return new DirectExchange(carExchange);
    }

    @Bean
    public Binding carBinding() {
        return BindingBuilder.bind(carQueue()).to(carExchange()).with(carRoutingKey);
    }

    @Bean
    public Queue clientQueue() {
        return new Queue(clientQueue, true);
    }

    @Bean
    public DirectExchange clientExchange() {
        return new DirectExchange(clientExchange);
    }

    @Bean
    public Binding clientBinding() {
        return BindingBuilder.bind(clientQueue()).to(clientExchange()).with(clientRoutingKey);
    }

    @Bean
    public Queue contractQueue() {
        return new Queue("my-contract-queue", true);
    }

    @Bean
    public DirectExchange contractExchange() {
        return new DirectExchange("my-contract-exchange");
    }

    @Bean
    public Binding contractBinding() {
        return BindingBuilder.bind(contractQueue()).to(contractExchange()).with("my-contract-routing-key");
    }

    @Bean
    public Queue paymentQueue() {
        return new Queue("my-payment-queue", true);
    }

    @Bean
    public DirectExchange paymentExchange() {
        return new DirectExchange("my-payment-exchange");
    }

    @Bean
    public Binding paymentBinding() {
        return BindingBuilder.bind(paymentQueue()).to(paymentExchange()).with("my-payment-routing-key");
    }

    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         Jackson2JsonMessageConverter converter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(converter);
        return template;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            Jackson2JsonMessageConverter converter) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(converter);
        return factory;
    }
}
