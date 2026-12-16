package dev.lindmanbassi.nuzroll.controller;

import dev.lindmanbassi.nuzroll.dto.FiltroEncontrosRequest;
import dev.lindmanbassi.nuzroll.dto.SorteioResponse;
import dev.lindmanbassi.nuzroll.service.SorteioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jogos/{jogo}/areas/{areaId}/sorteios")
@RequiredArgsConstructor
public class SorteioController {

    private final SorteioService sorteioService;

    @PostMapping
    public ResponseEntity<SorteioResponse> sortear(@PathVariable String jogo,
                                                   @PathVariable String areaId,
                                                   @RequestBody @Valid FiltroEncontrosRequest filtro) {

        var sorteio = sorteioService.sortear(jogo, areaId, filtro.toFiltro());
        return ResponseEntity.ok(SorteioResponse.from(sorteio));
    }
}
