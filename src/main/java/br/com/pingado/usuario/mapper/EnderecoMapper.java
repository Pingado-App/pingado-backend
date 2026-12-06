package br.com.pingado.usuario.mapper;

import br.com.pingado.usuario.dto.EnderecoRequisicao;
import br.com.pingado.usuario.dto.EnderecoResposta;
import br.com.pingado.usuario.entidade.Endereco;
import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * Converte entre {@link Endereco} e seus DTOs, normalizando CEP (só números) e UF (maiúscula).
 */
@Component
public class EnderecoMapper {

    /** Copia os dados da requisição para a entidade (usado no cadastro e na edição). */
    public void copiar(EnderecoRequisicao req, Endereco endereco) {
        endereco.setApelido(req.apelido());
        endereco.setCep(req.cep().replace("-", ""));
        endereco.setLogradouro(req.logradouro().trim());
        endereco.setNumero(req.numero().trim());
        endereco.setComplemento(req.complemento());
        endereco.setBairro(req.bairro().trim());
        endereco.setCidade(req.cidade().trim());
        endereco.setUf(req.uf().toUpperCase(Locale.ROOT));
    }

    public EnderecoResposta paraResposta(Endereco e) {
        String cepFormatado = e.getCep().substring(0, 5) + "-" + e.getCep().substring(5);
        return new EnderecoResposta(e.getId(), e.getApelido(), cepFormatado, e.getLogradouro(),
                e.getNumero(), e.getComplemento(), e.getBairro(), e.getCidade(), e.getUf(), e.isPrincipal());
    }
}
