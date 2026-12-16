package dev.lindmanbassi.nuzroll.repository;

import dev.lindmanbassi.nuzroll.domain.DadosJogo;
import dev.lindmanbassi.nuzroll.domain.enums.Jogo;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Repository
public class DadosJogoRepository {

    private final List<DadosJogo> jogos;

    public DadosJogoRepository(JsonMapper jsonMapper) {
        this.jogos = Arrays.stream(Jogo.values())
                .map(jogo -> ler(jsonMapper, jogo))
                .toList();
    }

    public List<DadosJogo> listar() {
        return jogos;
    }

    public Optional<DadosJogo> buscar(String codigo) {
        return jogos.stream()
                .filter(dados -> dados.jogo().getCodigo().equals(codigo))
                .findFirst();
    }

    private static DadosJogo ler(JsonMapper jsonMapper, Jogo jogo) {

        var arquivo = jogo.getArquivoDados();
        var base = lerArquivo(jsonMapper, arquivo, ArquivoJogo.class);
        var dlcs = jogo.getArquivosDlc()
                .stream()
                .map(arquivoDlc -> lerArquivo(jsonMapper, arquivoDlc, ArquivoDlc.class))
                .toList();

        var dados = ConversorArquivoJogo.converter(base, dlcs);

        if (dados.jogo() != jogo) {
            throw new IllegalStateException("O arquivo " + arquivo + " é de outro jogo: " + dados.jogo().getCodigo());
        }

        return dados;
    }

    private static <T> T lerArquivo(JsonMapper jsonMapper, String arquivo, Class<T> tipo) {
        try (var entrada = new ClassPathResource(arquivo).getInputStream()) {
            return jsonMapper.readValue(entrada, tipo);
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível ler o arquivo de dados " + arquivo, e);
        }
    }
}
