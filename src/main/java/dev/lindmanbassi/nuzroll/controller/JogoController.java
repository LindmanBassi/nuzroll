package dev.lindmanbassi.nuzroll.controller;

import dev.lindmanbassi.nuzroll.dto.JogoResponse;
import dev.lindmanbassi.nuzroll.service.JogoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/jogos")
@RequiredArgsConstructor
public class JogoController {

    private final JogoService jogoService;

    @GetMapping
    public ResponseEntity<List<JogoResponse>> listar() {

        return ResponseEntity.ok(jogoService.listar()
                .stream()
                .map(JogoResponse::from)
                .toList());
    }
}
