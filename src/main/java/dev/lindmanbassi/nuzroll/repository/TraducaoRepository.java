package dev.lindmanbassi.nuzroll.repository;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

@Repository
public class TraducaoRepository {

    private static final String ARQUIVO = "data/traducoes_en.json";

    private final Map<String, String> traducoes;
    private final Set<String> semTraducao;

    public TraducaoRepository(JsonMapper jsonMapper) {
        var arquivo = ler(jsonMapper);
        this.traducoes = juntar(arquivo);
        this.semTraducao = Set.copyOf(arquivo.semTraducao());
    }

    public Optional<String> buscar(String texto) {
        return Optional.ofNullable(traducoes.get(texto));
    }

    public Set<String> semTraducao() {
        return semTraducao;
    }

    private static Map<String, String> juntar(ArquivoTraducoes arquivo) {

        var traducoes = new HashMap<String, String>();
        Stream.of(arquivo.grupos(), arquivo.areas(), arquivo.lugares(), arquivo.especies(), arquivo.notas())
                .flatMap(secao -> secao.entrySet().stream())
                .forEach(entrada -> {
                    var anterior = traducoes.putIfAbsent(entrada.getKey(), entrada.getValue());
                    if (anterior != null && !anterior.equals(entrada.getValue())) {
                        throw new IllegalStateException("Texto com duas traduções diferentes: " + entrada.getKey());
                    }
                });
        return Map.copyOf(traducoes);
    }

    private static ArquivoTraducoes ler(JsonMapper jsonMapper) {
        try (var entrada = new ClassPathResource(ARQUIVO).getInputStream()) {
            return jsonMapper.readValue(entrada, ArquivoTraducoes.class);
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível ler o arquivo de traduções " + ARQUIVO, e);
        }
    }
}
