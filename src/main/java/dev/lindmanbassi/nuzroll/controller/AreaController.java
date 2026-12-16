package dev.lindmanbassi.nuzroll.controller;

import dev.lindmanbassi.nuzroll.domain.enums.Idioma;
import dev.lindmanbassi.nuzroll.dto.AreaResponse;
import dev.lindmanbassi.nuzroll.dto.FiltroEncontrosRequest;
import dev.lindmanbassi.nuzroll.dto.ListaEncontrosResponse;
import dev.lindmanbassi.nuzroll.service.EncontroService;
import dev.lindmanbassi.nuzroll.service.JogoService;
import dev.lindmanbassi.nuzroll.service.TraducaoService;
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
    private final TraducaoService traducaoService;

    @GetMapping
    public ResponseEntity<List<AreaResponse>> listar(@PathVariable String jogo,
                                                     @RequestParam(defaultValue = "pt") Idioma idioma) {

        var dados = jogoService.buscar(jogo);
        var traduzir = traducaoService.tradutor(idioma);
        return ResponseEntity.ok(dados.areas()
                .stream()
                .map(area -> AreaResponse.from(area, dados, traduzir))
                .toList());
    }

    @GetMapping("/{areaId}/encontros")
    public ResponseEntity<ListaEncontrosResponse> listarEncontros(@PathVariable String jogo,
                                                                  @PathVariable String areaId,
                                                                  @Valid @ParameterObject @ModelAttribute FiltroEncontrosRequest filtro,
                                                                  @RequestParam(defaultValue = "pt") Idioma idioma) {

        var lista = encontroService.listar(jogo, areaId, filtro.toFiltro());
        return ResponseEntity.ok(ListaEncontrosResponse.from(lista, traducaoService.tradutor(idioma)));
    }
}
