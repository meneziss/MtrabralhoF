package com.faculdade.emailqueue.controller;

import com.faculdade.emailqueue.model.Email;
import com.faculdade.emailqueue.service.EmailService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * CONTROLLER REST: porta de entrada da aplicação (consumida pelo front-end).
 *
 * Endpoints:
 *  POST   /api/emails        -> cadastra um e-mail no banco
 *  GET    /api/emails        -> lista os e-mails cadastrados
 *  DELETE /api/emails/{id}   -> remove um e-mail
 *  POST   /api/envios        -> publica a solicitação de envio na fila (assíncrono)
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class EmailController {

    private final EmailService emailService;

    public EmailController(EmailService emailService) {
        this.emailService = emailService;
    }

    @PostMapping("/emails")
    public ResponseEntity<Email> cadastrar(@Valid @RequestBody Email email) {
        Email salvo = emailService.cadastrar(email);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    @GetMapping("/emails")
    public List<Email> listar() {
        return emailService.listar();
    }

    @DeleteMapping("/emails/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        emailService.remover(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/envios")
    public ResponseEntity<Map<String, Object>> solicitarEnvio(@Valid @RequestBody EnvioRequest request) {
        int total = emailService.solicitarEnvio(request.assunto(), request.corpo());
        Map<String, Object> resposta = Map.of(
                "status", "Solicitação publicada na fila do RabbitMQ",
                "destinatarios", total,
                "observacao", "O envio será processado de forma assíncrona pelo consumidor."
        );
        return ResponseEntity.accepted().body(resposta);
    }
}
