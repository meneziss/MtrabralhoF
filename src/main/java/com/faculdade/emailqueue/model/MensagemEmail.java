package com.faculdade.emailqueue.model;

import java.io.Serializable;
import java.util.List;

/**
 * Objeto (DTO) que trafega pela fila do RabbitMQ.
 *
 * Em vez de enviar os e-mails direto na requisição, o producer publica
 * este objeto na fila. Ele carrega o assunto, o corpo da mensagem e a
 * lista de destinatários que o consumidor deverá processar em lote.
 *
 * Implementa Serializable e é convertido para JSON pelo Jackson.
 */
public class MensagemEmail implements Serializable {

    private String assunto;
    private String corpo;
    private List<String> destinatarios;

    public MensagemEmail() {
    }

    public MensagemEmail(String assunto, String corpo, List<String> destinatarios) {
        this.assunto = assunto;
        this.corpo = corpo;
        this.destinatarios = destinatarios;
    }

    public String getAssunto() {
        return assunto;
    }

    public void setAssunto(String assunto) {
        this.assunto = assunto;
    }

    public String getCorpo() {
        return corpo;
    }

    public void setCorpo(String corpo) {
        this.corpo = corpo;
    }

    public List<String> getDestinatarios() {
        return destinatarios;
    }

    public void setDestinatarios(List<String> destinatarios) {
        this.destinatarios = destinatarios;
    }
}
