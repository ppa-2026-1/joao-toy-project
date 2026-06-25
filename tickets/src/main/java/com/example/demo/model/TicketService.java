package com.example.demo.model;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.example.demo.model.dto.NewNotificationDTO;
import com.example.demo.model.dto.NewTicketDTO;
import com.example.demo.repository.TicketRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.entity.Ticket;
import com.example.demo.repository.entity.User;

@Service
public class TicketService {

    private TicketRepository ticketRepository;
    private UserRepository userRepository;
    private final RestClient restClient;

    public TicketService(TicketRepository ticketRepository, UserRepository userRepository, RestClient.Builder restClientBuilder){
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.restClient = restClientBuilder.baseUrl("http://localhost:8081").build();
    }
    
    
    public void registerNewTicket(NewTicketDTO newTicket) {

        if (newTicket.acao() == null || newTicket.objeto() == null) {
            throw new IllegalArgumentException("Acao e objeto sao obrigatorios");
        }

        if (newTicket.criadorId() <= 0 || newTicket.destinatarioId() <= 0 || newTicket.responsavelId() <= 0) {
            throw new IllegalArgumentException("O criador, destinatario e responsavel deve ter o id valido");
        }

        Ticket ticket = new Ticket();

        User criador = userRepository.findById(newTicket.criadorId()).orElseThrow(() -> {
            return new RuntimeException("Usuario criador nao encontrado");
        });
        User destinatario = userRepository.findById(newTicket.destinatarioId()).orElseThrow(() -> {
            return new RuntimeException("Usuario destinatario nao encontrado");
        });
        User responsavel = userRepository.findById(newTicket.responsavelId()).orElseThrow(() -> {
            return new RuntimeException("Usuario responsavel nao encontrado");
        });


        var now = Timestamp.valueOf(LocalDateTime.now());

        ticket.setAcao(newTicket.acao());
        ticket.setCriador(criador);
        ticket.setDestinatario(destinatario);
        ticket.setResponsavel(responsavel);
        ticket.setDetalhes(newTicket.detalhes());
        ticket.setObjeto(newTicket.objeto());
        ticket.setCreatedAt(now);
        ticket.setUpdatedAt(now);
        
        ticketRepository.save(ticket); 

        //envia o email


        NewNotificationDTO notificationPayload = new NewNotificationDTO(
            ticket.getResponsavel().getEmail(),
            "Novo ticket registrado",
            String.format("Ticket id: %d\nAcao: %s\nObjeto: %s\nDetalhes: %s\nCriador do ticket: %s", ticket.getId(), ticket.getAcao(), ticket.getObjeto(), ticket.getDetalhes(), ticket.getCriador().getId()),
            List.of("mail")
        );

        try {
            restClient.post()
                .uri("/api/v1/notification")
                .contentType(MediaType.APPLICATION_JSON)
                .body(notificationPayload)
                .retrieve()
                .toBodilessEntity();
            System.out.println("Notificação enviada com sucesso");
        } catch (Exception e) {
          
            System.err.println("Não foi possível enviar a notificação: " + e.getMessage());
        }

    }
}
