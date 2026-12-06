package br.com.pingado.origem.mapper;

import br.com.pingado.origem.dto.FazendaRequisicao;
import br.com.pingado.origem.dto.FazendaResposta;
import br.com.pingado.origem.dto.FazendaResumo;
import br.com.pingado.origem.dto.RegiaoRequisicao;
import br.com.pingado.origem.dto.RegiaoResposta;
import br.com.pingado.origem.entidade.Fazenda;
import br.com.pingado.origem.entidade.Regiao;
import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * Conversões do domínio de origem (regiões e fazendas).
 */
@Component
public class OrigemMapper {

    public RegiaoResposta paraResposta(Regiao regiao) {
        return new RegiaoResposta(regiao.getId(), regiao.getNome(), regiao.getEstado(),
                regiao.getDescricao(), regiao.getAltitudeMedia());
    }

    public void copiar(RegiaoRequisicao req, Regiao regiao) {
        regiao.setNome(req.nome().trim());
        regiao.setEstado(req.estado().toUpperCase(Locale.ROOT));
        regiao.setDescricao(req.descricao());
        regiao.setAltitudeMedia(req.altitudeMedia());
    }

    /** Copia os dados editáveis (não mexe em slug, região, status nem comissão). */
    public void copiar(FazendaRequisicao req, Fazenda fazenda) {
        fazenda.setNome(req.nome().trim());
        fazenda.setCidade(req.cidade().trim());
        fazenda.setProdutor(req.produtor());
        fazenda.setHistoria(req.historia());
        fazenda.setAnoFundacao(req.anoFundacao());
        fazenda.setFotoUrl(req.fotoUrl());
    }

    public FazendaResumo paraResumo(Fazenda f) {
        return new FazendaResumo(f.getId(), f.getNome(), f.getSlug(), f.getCidade(),
                f.getRegiao().getNome(), f.getRegiao().getEstado(), f.getFotoUrl(), f.isDaCasa());
    }

    /** Visão pública: sem dados comerciais. */
    public FazendaResposta paraRespostaPublica(Fazenda f) {
        return new FazendaResposta(f.getId(), f.getNome(), f.getSlug(), paraResposta(f.getRegiao()),
                f.getCidade(), f.getProdutor(), f.getHistoria(), f.getAnoFundacao(), f.getFotoUrl(),
                f.isDaCasa(), null, null, null, null);
    }

    /** Visão completa: admin e o próprio parceiro. */
    public FazendaResposta paraRespostaCompleta(Fazenda f) {
        return new FazendaResposta(f.getId(), f.getNome(), f.getSlug(), paraResposta(f.getRegiao()),
                f.getCidade(), f.getProdutor(), f.getHistoria(), f.getAnoFundacao(), f.getFotoUrl(),
                f.isDaCasa(), f.getStatusParceria(), f.getPercentualComissao(),
                f.isDaCasa() ? null : f.getParceiro().getNome(),
                f.isDaCasa() ? null : f.getParceiro().getEmail());
    }
}
