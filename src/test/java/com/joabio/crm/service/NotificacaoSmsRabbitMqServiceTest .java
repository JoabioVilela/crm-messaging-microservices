package com.joabio.crm.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import com.joabio.crm.config.ConfiguracaoRabbitMQ;
import com.joabio.crm.entity.Client;

@ExtendWith(MockitoExtension.class)
class NotificacaoSmsRabbitMqServiceTest {

    @Mock RabbitTemplate rabbitTemplate;
    @Mock Client client;
    @InjectMocks NotificacaoSmsRabbitMqService service;

    @Test
    void notificarDeveEnviarParaExchangeERoutingKey() {
        service.notificar(client);

        verify(rabbitTemplate).convertAndSend(
                ConfiguracaoRabbitMQ.EXCHANGE_NAME, ConfiguracaoRabbitMQ.ROUTING_KEY, client);
    }

    @Test
    void notificarDeveLancarRuntimeExceptionQuandoEnvioFalha() {
        when(client.getId()).thenReturn(1L);
        doThrow(new AmqpException("sem conexão")).when(rabbitTemplate).convertAndSend(
                eq(ConfiguracaoRabbitMQ.EXCHANGE_NAME), eq(ConfiguracaoRabbitMQ.ROUTING_KEY), eq(client));

        assertThatThrownBy(() -> service.notificar(client))
                .isExactlyInstanceOf(RuntimeException.class)
                .hasMessageContaining("ID: 1")
                .hasMessageContaining("sem conexão");
    }
}