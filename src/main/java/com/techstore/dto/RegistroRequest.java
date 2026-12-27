package com.techstore.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * Dados do cadastro. Repare que NÃO existe o campo "papel": quem se cadastra é sempre USER.
 * Aceitar o papel vindo do cliente permitiria que qualquer pessoa se cadastrasse como ADMIN.
 */
public record RegistroRequest(
        @NotBlank(message = "O nome é obrigatório.")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres.")
        String nome,

        @NotBlank(message = "O e-mail é obrigatório.")
        @Email(message = "E-mail inválido.")
        @Size(max = 100, message = "O e-mail deve ter no máximo 100 caracteres.")
        String email,

        // 72 é o limite do BCrypt (bytes). Acima disso o hash ignora o restante da senha.
        @NotBlank(message = "A senha é obrigatória.")
        @Size(min = 8, max = 72, message = "A senha deve ter entre 8 e 72 caracteres.")
        String senha,

        @NotBlank(message = "O CPF é obrigatório.")
        @Pattern(regexp = "\\d{3}\\.?\\d{3}\\.?\\d{3}-?\\d{2}",
                message = "CPF inválido. Use 000.000.000-00 ou apenas os números.")
        String cpf,

        @NotNull(message = "A data de nascimento é obrigatória.")
        @Past(message = "A data de nascimento deve estar no passado.")
        LocalDate dataNascimento,

        @NotBlank(message = "O telefone é obrigatório.")
        @Size(min = 10, max = 20, message = "O telefone deve ter entre 10 e 20 caracteres.")
        String telefone,

        @Size(max = 20, message = "O gênero deve ter no máximo 20 caracteres.")
        String genero) {
}
