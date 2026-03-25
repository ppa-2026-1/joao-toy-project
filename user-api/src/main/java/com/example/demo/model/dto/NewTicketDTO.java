package com.example.demo.model.dto;

import java.sql.Timestamp;

import com.example.demo.repository.entity.Ticket;

public record NewTicketDTO(
    Ticket.Acao acao,
    String objeto,
    String detalhes,
    int criadorId,
    int destinatarioId,
    int responsavelId,
    Timestamp createdAt,
    Timestamp updatedAt
) {}
