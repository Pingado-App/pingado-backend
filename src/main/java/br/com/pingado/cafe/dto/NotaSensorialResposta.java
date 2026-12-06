package br.com.pingado.cafe.dto;

import br.com.pingado.cafe.entidade.CategoriaNota;

/**
 * Nota sensorial (tag de sabor) devolvida pela API.
 */
public record NotaSensorialResposta(Long id, String nome, CategoriaNota categoria) {
}
