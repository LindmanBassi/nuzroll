package dev.lindmanbassi.nuzroll.dto;

import dev.lindmanbassi.nuzroll.domain.FiltroEncontros;
import dev.lindmanbassi.nuzroll.domain.enums.Clima;
import dev.lindmanbassi.nuzroll.domain.enums.Metodo;
import dev.lindmanbassi.nuzroll.domain.enums.Modo;
import dev.lindmanbassi.nuzroll.domain.enums.Versao;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.EnumSet;
import java.util.List;
import java.util.stream.Collectors;

public record FiltroEncontrosRequest(

        @Pattern(regexp = "sword|shield|scarlet|violet", message = "Versão inválida. Use sword, shield, scarlet ou violet")
        String versao,

        @Pattern(regexp = "any|normal|overcast|rain|thunder|sun|snow|blizzard|sand|fog|morning|day|evening|night",
                message = "Clima inválido. Use any, um clima (normal, overcast, rain, thunder, sun, snow, blizzard, sand, fog) ou um horário (morning, day, evening, night)")
        String clima,

        @Size(max = 100, message = "Lugar inválido")
        String lugar,

        List<@NotNull(message = "Método inválido. Use ow, grass, water, fish, tree, gift, trade, fossil, static ou fixed")
             @Pattern(regexp = "ow|grass|water|fish|tree|gift|trade|fossil|static|fixed",
                     message = "Método inválido. Use ow, grass, water, fish, tree, gift, trade, fossil, static ou fixed")
             String> metodos,

        @Pattern(regexp = "simple|weighted", message = "Modo inválido. Use simple ou weighted")
        String modo) {

    private static final String QUALQUER = "any";

    public FiltroEncontrosRequest {
        clima = clima == null ? QUALQUER : clima;
        lugar = lugar == null ? QUALQUER : lugar;
        modo = modo == null ? Modo.PONDERADO.getCodigo() : modo;
    }

    public FiltroEncontros toFiltro() {

        var versaoEscolhida = versao == null ? null : Versao.deCodigo(versao);
        var climaEscolhido = QUALQUER.equals(clima) ? null : Clima.deCodigo(clima);
        var lugarEscolhido = QUALQUER.equals(lugar) ? null : lugar;
        var metodosEscolhidos = metodos == null ? null : metodos.stream()
                .map(Metodo::deCodigo)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(Metodo.class)));

        return new FiltroEncontros(versaoEscolhida, climaEscolhido, metodosEscolhidos, lugarEscolhido, Modo.deCodigo(modo));
    }
}
