package com.techstore.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/** Campos que o usuário pode editar. E-mail, CPF e papel não mudam por aqui. */
public record PerfilRequest(
        @NotBlank(message = "O nome é obrigatório.")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres.")
        String nome,

        @NotBlank(message = "O telefone é obrigatório.")
        @Size(min = 10, max = 20, message = "O telefone deve ter entre 10 e 20 caracteres.")
        String telefone,

        @Size(max = 20, message = "O gênero deve ter no máximo 20 caracteres.")
        String genero,

        @NotNull(message = "A data de nascimento é obrigatória.")
        @Past(message = "A data de nascimento deve estar no passado.")
        LocalDate dataNascimento) {
}
