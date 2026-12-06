package br.com.pingado.cafe.mapper;

import br.com.pingado.cafe.dto.CafeRequisicao;
import br.com.pingado.cafe.dto.CafeResposta;
import br.com.pingado.cafe.dto.CafeResumo;
import br.com.pingado.cafe.dto.NotaSensorialResposta;
import br.com.pingado.cafe.dto.PerfilSensorial;
import br.com.pingado.cafe.entidade.Cafe;
import br.com.pingado.cafe.entidade.NotaSensorial;
import br.com.pingado.origem.mapper.OrigemMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * Conversões do domínio de café.
 */
@Component
@RequiredArgsConstructor
public class CafeMapper {

    private final OrigemMapper origemMapper;

    public NotaSensorialResposta paraResposta(NotaSensorial nota) {
        return new NotaSensorialResposta(nota.getId(), nota.getNome(), nota.getCategoria());
    }

    /**
     * Copia os dados da requisição para a entidade. Não mexe em fazenda, tipo, status nem slug,
     * que são decididos pelas regras de negócio nos services.
     */
    public void copiar(CafeRequisicao req, List<NotaSensorial> notas, Cafe cafe) {
        cafe.setNome(req.nome().trim());
        cafe.setVariedade(req.variedade().trim());
        cafe.setProcesso(req.processo());
        cafe.setNivelTorra(req.nivelTorra());
        cafe.setPontuacaoSca(req.pontuacaoSca() == null ? null : req.pontuacaoSca().setScale(1, RoundingMode.HALF_UP));
        cafe.setAltitude(req.altitude());
        cafe.setSafra(req.safra());
        cafe.setDescricao(req.descricao().trim());
        cafe.setPrecoPacote(req.precoPacote().setScale(2, RoundingMode.HALF_UP));
        cafe.setPesoGramas(req.pesoGramas() == null ? 250 : req.pesoGramas());
        cafe.setEstoque(req.estoque());
        cafe.setDocura(req.docura());
        cafe.setAcidez(req.acidez());
        cafe.setCorpo(req.corpo());
        cafe.getNotasSensoriais().clear();
        cafe.getNotasSensoriais().addAll(new LinkedHashSet<>(notas));
        cafe.getFotos().clear();
        if (req.fotos() != null) {
            cafe.getFotos().addAll(req.fotos());
        }
    }

    public CafeResumo paraResumo(Cafe c) {
        return new CafeResumo(c.getId(), c.getNome(), c.getSlug(), c.getVariedade(), c.getProcesso(),
                c.getNivelTorra(), c.getPontuacaoSca(), c.getPrecoPacote(), c.getPesoGramas(),
                c.getFotos().isEmpty() ? null : c.getFotos().getFirst(),
                notas(c), origemMapper.paraResumo(c.getFazenda()), c.getTipo(), c.getEstoque() > 0);
    }

    /** Visão do site: sem estoque exato, status ou datas. */
    public CafeResposta paraRespostaPublica(Cafe c) {
        return new CafeResposta(c.getId(), c.getNome(), c.getSlug(), c.getVariedade(), c.getProcesso(),
                c.getNivelTorra(), c.getPontuacaoSca(), c.getAltitude(), c.getSafra(), c.getDescricao(),
                c.getPrecoPacote(), c.getPesoGramas(), perfil(c), notas(c), List.copyOf(c.getFotos()),
                origemMapper.paraResumo(c.getFazenda()), c.getTipo(), c.getEstoque() > 0,
                null, null, null, null, null);
    }

    /** Visão de gestão: admin e parceiro dono do café. */
    public CafeResposta paraRespostaGestao(Cafe c) {
        return new CafeResposta(c.getId(), c.getNome(), c.getSlug(), c.getVariedade(), c.getProcesso(),
                c.getNivelTorra(), c.getPontuacaoSca(), c.getAltitude(), c.getSafra(), c.getDescricao(),
                c.getPrecoPacote(), c.getPesoGramas(), perfil(c), notas(c), List.copyOf(c.getFotos()),
                origemMapper.paraResumo(c.getFazenda()), c.getTipo(), c.getEstoque() > 0,
                c.getEstoque(), c.getStatus(), c.getMotivoReprovacao(), c.getCriadoEm(), c.getAtualizadoEm());
    }

    private PerfilSensorial perfil(Cafe c) {
        return new PerfilSensorial(c.getDocura(), c.getAcidez(), c.getCorpo());
    }

    private List<NotaSensorialResposta> notas(Cafe c) {
        List<NotaSensorialResposta> lista = new ArrayList<>(c.getNotasSensoriais().stream().map(this::paraResposta).toList());
        lista.sort(Comparator.comparing(NotaSensorialResposta::nome));
        return lista;
    }
}
