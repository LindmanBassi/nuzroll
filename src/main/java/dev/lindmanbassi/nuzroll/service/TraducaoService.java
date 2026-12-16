package dev.lindmanbassi.nuzroll.service;

import dev.lindmanbassi.nuzroll.domain.enums.Idioma;
import dev.lindmanbassi.nuzroll.repository.TraducaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.function.UnaryOperator;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TraducaoService {

    private static final String SEPARADOR = " · ";
    private static final Pattern PARTES = Pattern.compile(Pattern.quote(SEPARADOR));

    private final TraducaoRepository traducaoRepository;

    public UnaryOperator<String> tradutor(Idioma idioma) {
        return idioma == Idioma.EN ? this::paraIngles : UnaryOperator.identity();
    }

    private String paraIngles(String texto) {

        if (texto == null) {
            return null;
        }

        return traducaoRepository.buscar(texto)
                .orElseGet(() -> Arrays.stream(PARTES.split(texto))
                        .map(parte -> traducaoRepository.buscar(parte).orElse(parte))
                        .collect(Collectors.joining(SEPARADOR)));
    }
}
