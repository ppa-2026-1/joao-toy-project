package com.example.demo.model.dto;

public record NewTicketDTO(
    String acao,
    String objeto,
    String detalhes,
    Integer criadorId,
    Integer destinatarioId,
    Integer responsavelId
) {}
