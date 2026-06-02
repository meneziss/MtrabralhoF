package com.faculdade.emailqueue.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Serviço responsável pelo envio real do e-mail (chamado pelo consumidor).
 *
 * Por padrão roda em modo SIMULADO: apenas registra no console/log o e-mail
 * que "seria" enviado — suficiente para a atividade e não exige credenciais.
 *
 * Para usar um SMTP real (ex.: Mailtrap), basta configurar as propriedades
 * spring.mail.* e definir app.email.modo-simulado=false no application.properties.
 */
@Service
public class EnvioEmailService {

    private static final Logger log = LoggerFactory.getLogger(EnvioEmailService.class);

    // ObjectProvider permite que o JavaMailSender seja opcional:
    // no modo simulado não há SMTP configurado e o bean pode não existir.
    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    @Value("${app.email.modo-simulado:true}")
    private boolean modoSimulado;

    @Value("${app.email.remetente:no-reply@faculdade.com}")
    private String remetente;

    public EnvioEmailService(ObjectProvider<JavaMailSender> mailSenderProvider) {
        this.mailSenderProvider = mailSenderProvider;
    }

    public void enviar(String destinatario, String assunto, String corpo) {
        if (modoSimulado) {
            simular(destinatario, assunto, corpo);
        } else {
            enviarReal(destinatario, assunto, corpo);
        }
    }

    private void simular(String destinatario, String assunto, String corpo) {
        log.info("""

                ===== [ENVIO SIMULADO DE E-MAIL] =====
                De:      {}
                Para:    {}
                Assunto: {}
                Corpo:   {}
                ======================================""",
                remetente, destinatario, assunto, corpo);
    }

    private void enviarReal(String destinatario, String assunto, String corpo) {
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null) {
            log.error("[ENVIO REAL] modo-simulado=false mas não há SMTP configurado (spring.mail.*). " +
                    "Configure o Mailtrap ou volte para o modo simulado.");
            return;
        }
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(remetente);
            msg.setTo(destinatario);
            msg.setSubject(assunto);
            msg.setText(corpo);
            mailSender.send(msg);
            log.info("[ENVIO REAL] E-mail enviado para {}", destinatario);
        } catch (Exception e) {
            log.error("[ENVIO REAL] Falha ao enviar para {}: {}", destinatario, e.getMessage());
        }
    }
}
