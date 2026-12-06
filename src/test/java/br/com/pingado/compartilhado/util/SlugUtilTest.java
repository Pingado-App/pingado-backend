package br.com.pingado.compartilhado.util;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class SlugUtilTest {

    @Test
    void geraSlugSemAcentosEmMinusculoComHifens() {
        assertThat(SlugUtil.gerar("Fazenda Santa Rita — Catuaí Amarelo!"))
                .isEqualTo("fazenda-santa-rita-catuai-amarelo");
    }

    @Test
    void acrescentaSufixoQuandoSlugJaExiste() {
        Set<String> ocupados = Set.of("pingado-classico", "pingado-classico-2");
        assertThat(SlugUtil.gerarUnico("Pingado Clássico", ocupados::contains)).isEqualTo("pingado-classico-3");
    }
}
