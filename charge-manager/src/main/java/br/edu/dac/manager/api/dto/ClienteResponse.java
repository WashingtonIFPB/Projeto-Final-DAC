package br.edu.dac.manager.api.dto;

import br.edu.dac.manager.business.Cliente;

import java.time.LocalDateTime;

public record ClienteResponse(Long id, String nome, String email, String cpf, LocalDateTime criadoEm) {

    public static ClienteResponse de(Cliente c) {
        return new ClienteResponse(c.id(), c.nome(), c.email(), c.cpf(), c.criadoEm());
    }
}
