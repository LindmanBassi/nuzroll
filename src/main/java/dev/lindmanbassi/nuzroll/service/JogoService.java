package dev.lindmanbassi.nuzroll.service;

import dev.lindmanbassi.nuzroll.domain.DadosJogo;
import dev.lindmanbassi.nuzroll.exception.RecursoNaoEncontradoException;
import dev.lindmanbassi.nuzroll.repository.DadosJogoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class JogoService {

    private final DadosJogoRepository dadosJogoRepository;

    public List<DadosJogo> listar() {

        return dadosJogoRepository.listar();
    }

    public DadosJogo buscar(String jogo) {

        return dadosJogoRepository.buscar(jogo)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Jogo não encontrado"));
    }
}
