package br.com.pingado.usuario.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Dados para cadastrar ou editar um endereço.
 *
 * @param principal se {@code true}, este endereço passa a ser o principal
 */
public record EnderecoRequisicao(
        @Size(max = 60, message = "O apelido deve ter no máximo 60 caracteres.")
        String apelido,

        @NotBlank(message = "O CEP é obrigatório.")
        @Pattern(regexp = "^\\d{5}-?\\d{3}$", message = "CEP inválido. Use o formato 00000-000.")
        String cep,

        @NotBlank(message = "O logradouro é obrigatório.")
        @Size(max = 160)
        String logradouro,

        @NotBlank(message = "O número é obrigatório.")
        @Size(max = 20)
        String numero,

        @Size(max = 80)
        String complemento,

        @NotBlank(message = "O bairro é obrigatório.")
        @Size(max = 80)
        String bairro,

        @NotBlank(message = "A cidade é obrigatória.")
        @Size(max = 80)
        String cidade,

        @NotBlank(message = "A UF é obrigatória.")
        @Pattern(regexp = "^[A-Za-z]{2}$", message = "UF inválida. Use a sigla, ex.: SC.")
        String uf,

        boolean principal
) {
}
