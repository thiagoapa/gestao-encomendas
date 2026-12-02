package br.com.encomendas.internal.cliente.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record ClienteContatoRequestDTO(
        @Size(max = 20) String telefone,
        @Email(message = "Email inválido") @Size(max = 120) String email
) {}
