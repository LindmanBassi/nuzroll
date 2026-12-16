package dev.lindmanbassi.nuzroll.service;

import dev.lindmanbassi.nuzroll.domain.EncontroPossivel;
import dev.lindmanbassi.nuzroll.domain.FiltroEncontros;
import dev.lindmanbassi.nuzroll.domain.Sorteio;
import dev.lindmanbassi.nuzroll.exception.RegraNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.random.RandomGenerator;

@Service
@RequiredArgsConstructor
public class SorteioService {

    private final EncontroService encontroService;
    private final RandomGenerator randomGenerator;

    public Sorteio sortear(String jogo, String areaId, FiltroEncontros filtro) {

        var listaEncontros = encontroService.listar(jogo, areaId, filtro);

        if (listaEncontros.encontros().isEmpty()) {
            throw new RegraNegocioException("Nenhum Pokémon aparece com esses filtros. Escolha outro lugar ou marque outro tipo de encontro");
        }

        var indice = escolherIndice(listaEncontros.encontros(), randomGenerator.nextDouble());
        return new Sorteio(listaEncontros, indice);
    }

    static int escolherIndice(List<EncontroPossivel> encontros, double sorteado) {

        var acumulado = 0.0;

        for (int i = 0; i < encontros.size() - 1; i++) {
            acumulado += encontros.get(i).probabilidade();
            if (sorteado < acumulado) {
                return i;
            }
        }

        return encontros.size() - 1;
    }
}
