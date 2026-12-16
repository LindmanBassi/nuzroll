package dev.lindmanbassi.nuzroll.controller;

import dev.lindmanbassi.nuzroll.dto.AreaResponse;
import dev.lindmanbassi.nuzroll.dto.FiltroEncontrosRequest;
import dev.lindmanbassi.nuzroll.dto.ListaEncontrosResponse;
import dev.lindmanbassi.nuzroll.service.EncontroService;
import dev.lindmanbassi.nuzroll.service.JogoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jogos/{jogo}/areas")
@RequiredArgsConstructor
public class AreaController {

    private final JogoService jogoService;
    private final EncontroService encontroService;

    @GetMapping
    public ResponseEntity<List<AreaResponse>> listar(@PathVariable String jogo) {

        var dados = jogoService.buscar(jogo);
        return ResponseEntity.ok(dados.areas()
                .stream()
                .map(area -> AreaResponse.from(area, dados))
                .toList());
    }

    @GetMapping("/{areaId}/encontros")
    public ResponseEntity<ListaEncontrosResponse> listarEncontros(@PathVariable String jogo,
                                                                  @PathVariable String areaId,
                                                                  @Valid @ParameterObject @ModelAttribute FiltroEncontrosRequest filtro) {

        var lista = encontroService.listar(jogo, areaId, filtro.toFiltro());
        return ResponseEntity.ok(ListaEncontrosResponse.from(lista));
    }
}
