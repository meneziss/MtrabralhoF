package com.faculdade.emailqueue.service;

import com.faculdade.emailqueue.model.Email;
import com.faculdade.emailqueue.model.MensagemEmail;
import com.faculdade.emailqueue.producer.EmailProducer;
import com.faculdade.emailqueue.repository.EmailRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Serviço de negócio que orquestra o cadastro dos e-mails e a solicitação de envio.
 *
 * - Cadastrar/listar: fala com o banco através do repositório.
 * - Solicitar envio: busca os destinatários no banco, monta a mensagem e
 *   delega ao PRODUCER, que publica na fila. O envio em si é feito depois,
 *   de forma assíncrona, pelo consumidor.
 */
@Service
public class EmailService {

    private final EmailRepository repository;
    private final EmailProducer producer;

    public EmailService(EmailRepository repository, EmailProducer producer) {
        this.repository = repository;
        this.producer = producer;
    }

    public Email cadastrar(Email email) {
        return repository.save(email);
    }

    public List<Email> listar() {
        return repository.findAll();
    }

    public void remover(Long id) {
        repository.deleteById(id);
    }

    /**
     * Monta a solicitação de envio em lote e a publica na fila.
     * Retorna a quantidade de destinatários que foram incluídos no lote.
     */
    public int solicitarEnvio(String assunto, String corpo) {
        List<String> destinatarios = repository.findAll()
                .stream()
                .map(Email::getEndereco)
                .toList();

        MensagemEmail mensagem = new MensagemEmail(assunto, corpo, destinatarios);
        producer.publicar(mensagem);
        return destinatarios.size();
    }
}
