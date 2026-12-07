package br.com.pingado.curadoria.mapper;

import br.com.pingado.cafe.mapper.CafeMapper;
import br.com.pingado.curadoria.dto.CafeDaSemanaResposta;
import br.com.pingado.curadoria.dto.CuradoriaResposta;
import br.com.pingado.curadoria.dto.CuradoriaResumo;
import br.com.pingado.curadoria.entidade.CafeDaSemana;
import br.com.pingado.curadoria.entidade.Curadoria;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Conversões do domínio de curadoria.
 */
@Component
@RequiredArgsConstructor
public class CuradoriaMapper {

    private final CafeMapper cafeMapper;

    public CuradoriaResposta paraResposta(Curadoria c) {
        return new CuradoriaResposta(c.getId(), c.getMesReferencia().toString(), c.getTema(), c.getTextoCurador(), c.getAutorFala(),
                c.getImagemCapaUrl(), c.getStatus(), c.getPublicadaEm(),
                c.getCafes().stream().map(item -> cafeMapper.paraResumo(item.getCafe())).toList());
    }

    public CuradoriaResumo paraResumo(Curadoria c) {
        return new CuradoriaResumo(c.getId(), c.getMesReferencia().toString(), c.getTema(), c.getImagemCapaUrl(),
                c.getCafes().size(), c.getStatus());
    }

    public CafeDaSemanaResposta paraResposta(CafeDaSemana d) {
        return new CafeDaSemanaResposta(d.getId(), d.getSemanaInicio(), d.getTextoDestaque(),
                cafeMapper.paraResumo(d.getCafe()));
    }
}
