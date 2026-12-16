package dev.lindmanbassi.nuzroll.dto;

import dev.lindmanbassi.nuzroll.domain.DadosJogo;
import dev.lindmanbassi.nuzroll.domain.enums.Clima;
import dev.lindmanbassi.nuzroll.domain.enums.Metodo;
import dev.lindmanbassi.nuzroll.domain.enums.TipoCondicao;
import dev.lindmanbassi.nuzroll.domain.enums.Versao;

import java.util.List;

public record JogoResponse(String id, List<Versao> versoes, List<Clima> climas, TipoCondicao tipoCondicao,
                           List<Metodo> metodosPadrao, boolean filtroDeLugar, FolhaSpritesResponse folhaSprites) {

    public record FolhaSpritesResponse(String imagem, int colunas, int largura, int altura, int linhas) {
    }

    public static JogoResponse from(DadosJogo dados) {
        var jogo = dados.jogo();
        var folha = dados.folhaSprites();
        return new JogoResponse(
                jogo.getCodigo(),
                dados.versoes(),
                dados.climas(),
                dados.tipoCondicao(),
                jogo.getMetodosPadrao(),
                jogo.isFiltroDeLugar(),
                new FolhaSpritesResponse(jogo.getImagemSprites(), folha.colunas(), folha.largura(), folha.altura(), folha.linhas()));
    }
}
