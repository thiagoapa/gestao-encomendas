package br.com.encomendas.internal.cliente.dto;

import br.com.encomendas.internal.cliente.entity.TipoCliente;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ClienteRequestDTO(
        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 120) String nome,

        @Size(max = 20) String telefone,

        @Email(message = "Email inválido")
        @Size(max = 120) String email,

        @Size(max = 18) String documento,

        @NotNull(message = "Tipo é obrigatório") TipoCliente tipo
) {}