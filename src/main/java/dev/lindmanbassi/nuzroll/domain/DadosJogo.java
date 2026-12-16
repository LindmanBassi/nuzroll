package dev.lindmanbassi.nuzroll.domain;

import dev.lindmanbassi.nuzroll.domain.enums.Clima;
import dev.lindmanbassi.nuzroll.domain.enums.Jogo;
import dev.lindmanbassi.nuzroll.domain.enums.TipoCondicao;
import dev.lindmanbassi.nuzroll.domain.enums.Versao;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public record DadosJogo(Jogo jogo, List<Versao> versoes, List<Clima> climas, TipoCondicao tipoCondicao,
                        List<Area> areas, Map<String, Especie> especies, FolhaSprites folhaSprites) {

    public Optional<Area> buscarArea(String id) {
        return areas.stream()
                .filter(area -> area.id().equals(id))
                .findFirst();
    }

    public Optional<Especie> buscarEspecie(String id) {
        return Optional.ofNullable(especies.get(id));
    }

    public Versao versaoPadrao() {
        return versoes.getFirst();
    }
}
