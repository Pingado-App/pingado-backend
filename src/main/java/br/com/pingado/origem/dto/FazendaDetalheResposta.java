package br.com.pingado.origem.dto;

import br.com.pingado.cafe.dto.CafeResumo;

import java.util.List;

/**
 * Página pública da fazenda: história + cafés disponíveis.
 */
public record FazendaDetalheResposta(FazendaResposta fazenda, List<CafeResumo> cafes) {
}
