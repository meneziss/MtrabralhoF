package com.faculdade.emailqueue.controller;

import jakarta.validation.constraints.NotBlank;

/**
 * Corpo da requisição usada para solicitar o envio em lote.
 * Contém o assunto e o corpo da mensagem que será enviada a todos os cadastrados.
 */
public record EnvioRequest(
        @NotBlank(message = "O assunto é obrigatório") String assunto,
        @NotBlank(message = "O corpo da mensagem é obrigatório") String corpo
) {
}
