package com.example.demo.model.dto;

import java.util.List;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

public record NewNotificationDTO(
    @NotBlank(message = "O destinatário é obrigatório")
    @Email(message = "O formato do e-mail do destinatário está inválido")
    String recipient,

    @NotBlank(message = "O título é obrigatório")
    String title,

    @NotBlank(message = "O corpo da mensagem é obrigatório")
    String body,

    @NotEmpty(message = "Pelo menos um meio de envio (media) deve ser especificado")
    List<String> media
) {}