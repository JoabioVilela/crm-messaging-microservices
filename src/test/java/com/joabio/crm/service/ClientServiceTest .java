package com.joabio.crm.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import com.joabio.crm.dto.ClientDTO;
import com.joabio.crm.dto.ClientPageDTO;
import com.joabio.crm.dto.ClientRequestDTO;
import com.joabio.crm.dto.TicketDTO;
import com.joabio.crm.dto.mapper.ClientMapper;
import com.joabio.crm.entity.Client;
import com.joabio.crm.entity.Ticket;
import com.joabio.crm.enums.Status;
import com.joabio.crm.exception.BusinessException;
import com.joabio.crm.exception.RecordNotFoundException;
import com.joabio.crm.repository.ClientRepository;

import io.micrometer.core.instrument.Counter;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    private static final String CPF = "12345678900";

    @Mock ClientRepository repository;
    @Mock ClientMapper mapper;
    @Mock NotificacaoSmsRabbitMqService notificacao;
    @Mock Counter counter;
    @InjectMocks ClientService service;

    @Mock Client client;
    @Mock ClientDTO dto;
    @Mock ClientRequestDTO request;

    @Test
    void findAllDeveRetornarPagina() {
        when(repository.findAll(PageRequest.of(0, 10))).thenReturn(new PageImpl<>(List.of(client)));
        when(mapper.toDTO(client)).thenReturn(dto);

        assertThat(service.findAll(0, 10)).isEqualTo(new ClientPageDTO(List.of(dto), 1L, 1));
    }

    @Test
    void findByNameDeveMapearResultado() {
        when(repository.findByName("Ana")).thenReturn(List.of(client));
        when(mapper.toDTO(client)).thenReturn(dto);

        assertThat(service.findByName("Ana")).containsExactly(dto);
    }

    @Test
    void findByCpfDeveMapearResultado() {
        when(repository.findByCpf(CPF)).thenReturn(List.of(client));
        when(mapper.toDTO(client)).thenReturn(dto);

        assertThat(service.findByCpf(CPF)).containsExactly(dto);
    }

    @Test
    void findByTelefoneDeveMapearResultado() {
        when(repository.findByTelefone("71999999999")).thenReturn(List.of(client));
        when(mapper.toDTO(client)).thenReturn(dto);

        assertThat(service.findByTelefone("71999999999")).containsExactly(dto);
    }

    @Test
    void findByIntegradaDeveMapearResultado() {
        when(repository.findByIntegrada(true)).thenReturn(List.of(client));
        when(mapper.toDTO(client)).thenReturn(dto);

        assertThat(service.findByIntegrada(true)).containsExactly(dto);
    }

    @Test
    void findByIdDeveRetornarCliente() {
        when(repository.findById(1L)).thenReturn(Optional.of(client));
        when(mapper.toDTO(client)).thenReturn(dto);

        assertThat(service.findById(1L)).isSameAs(dto);
    }

    @Test
    void findByIdDeveLancarQuandoNaoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(1L)).isInstanceOf(RecordNotFoundException.class);
    }

    private void prepararCriacao(List<Client> existentes) {
        when(request.cpf()).thenReturn(CPF);
        when(repository.findByCpf(CPF)).thenReturn(existentes);
        when(mapper.toModel(request)).thenReturn(client);
        when(client.getId()).thenReturn(1L);
        when(mapper.toDTO(client)).thenReturn(dto);
    }

    @Test
    void createDeveSalvarNotificarEContar() {
        prepararCriacao(List.of());

        assertThat(service.create(request)).isSameAs(dto);

        var ordem = inOrder(client, repository, notificacao);
        ordem.verify(client).setStatus(Status.ACTIVE);
        ordem.verify(client).setIntegrada(false);
        ordem.verify(repository).save(client);
        ordem.verify(notificacao).notificar(client);
        ordem.verify(repository).atualizarStatusIntegrada(1L, true);
        verify(counter).increment();
    }

    @Test
    void createDevePermitirCpfDeClienteNaoAtivo() {
        Status outro = Arrays.stream(Status.values())
                .filter(s -> s != Status.ACTIVE).findFirst().orElseThrow();
        Client antigo = mock(Client.class);
        when(antigo.getStatus()).thenReturn(outro);
        prepararCriacao(List.of(antigo));

        service.create(request);

        verify(repository).save(client);
    }

    @Test
    void createDeveConcluirQuandoRabbitFalha() {
        prepararCriacao(List.of());
        doThrow(new RuntimeException("fora do ar")).when(notificacao).notificar(client);

        assertThat(service.create(request)).isSameAs(dto);

        verify(repository).save(client);
        verify(repository, never()).atualizarStatusIntegrada(anyLong(), anyBoolean());
        verify(counter).increment();
    }

    @Test
    void createDeveRejeitarCpfAtivoDuplicado() {
        when(request.cpf()).thenReturn(CPF);
        when(client.getStatus()).thenReturn(Status.ACTIVE);
        when(repository.findByCpf(CPF)).thenReturn(List.of(client));

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining(CPF);

        verify(repository, never()).save(any());
        verifyNoInteractions(notificacao, counter);
    }

    @Test
    void updateDeveAtualizarDadosETickets() {
        TicketDTO novoDto = mock(TicketDTO.class);
        TicketDTO existenteDto = mock(TicketDTO.class);
        Ticket novo = mock(Ticket.class);
        Ticket existente = mock(Ticket.class);
        when(novoDto._id()).thenReturn(0);
        when(existenteDto._id()).thenReturn(5);
        when(existenteDto.title()).thenReturn("Título");
        when(existenteDto.descricao()).thenReturn("Descrição");
        when(existente.getId()).thenReturn(5);
        doReturn(Set.of(existente)).when(client).getTickets();
        when(request.name()).thenReturn("Ana");
        when(request.cpf()).thenReturn(CPF);
        when(request.telefone()).thenReturn("71999999999");
        when(request.tickets()).thenReturn(List.of(novoDto, existenteDto));
        when(mapper.convertTicketDTOToTicket(novoDto)).thenReturn(novo);
        when(repository.findById(1L)).thenReturn(Optional.of(client));
        when(repository.save(client)).thenReturn(client);
        when(mapper.toDTO(client)).thenReturn(dto);

        assertThat(service.update(1L, request)).isSameAs(dto);

        verify(client).setName("Ana");
        verify(client).setCpf(CPF);
        verify(client).setTelefone("71999999999");
        verify(client).addTicket(novo);
        verify(existente).setTitle("Título");
        verify(existente).setDescricao("Descrição");
    }

    @Test
    void updateDeveLancarQuandoNaoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(1L, request))
                .isInstanceOf(RecordNotFoundException.class);

        verify(repository, never()).save(any());
    }

    @Test
    void deleteDeveRemoverCliente() {
        when(repository.findById(1L)).thenReturn(Optional.of(client));

        service.delete(1L);

        verify(repository).delete(client);
    }

    @Test
    void deleteDeveLancarQuandoNaoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(1L)).isInstanceOf(RecordNotFoundException.class);

        verify(repository, never()).delete(any());
    }
}