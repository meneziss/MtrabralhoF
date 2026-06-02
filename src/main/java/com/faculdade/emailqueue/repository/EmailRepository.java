package com.faculdade.emailqueue.repository;

import com.faculdade.emailqueue.model.Email;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositório JPA da entidade Email.
 * Fornece as operações de persistência (salvar, listar, etc.) sobre a tabela "emails".
 */
@Repository
public interface EmailRepository extends JpaRepository<Email, Long> {

    boolean existsByEndereco(String endereco);
}
