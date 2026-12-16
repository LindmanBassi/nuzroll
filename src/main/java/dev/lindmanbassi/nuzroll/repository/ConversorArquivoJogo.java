package dev.lindmanbassi.nuzroll.repository;

import dev.lindmanbassi.nuzroll.domain.Area;
import dev.lindmanbassi.nuzroll.domain.DadosJogo;
import dev.lindmanbassi.nuzroll.domain.Encontro;
import dev.lindmanbassi.nuzroll.domain.Especie;
import dev.lindmanbassi.nuzroll.domain.FolhaSprites;
import dev.lindmanbassi.nuzroll.domain.TabelaEncontro;
import dev.lindmanbassi.nuzroll.domain.enums.Clima;
import dev.lindmanbassi.nuzroll.domain.enums.Jogo;
import dev.lindmanbassi.nuzroll.domain.enums.Metodo;
import dev.lindmanbassi.nuzroll.domain.enums.TipoCondicao;
import dev.lindmanbassi.nuzroll.domain.enums.Versao;
import dev.lindmanbassi.nuzroll.repository.ArquivoJogo.AreaArquivo;
import dev.lindmanbassi.nuzroll.repository.ArquivoJogo.EncontroArquivo;
import dev.lindmanbassi.nuzroll.repository.ArquivoJogo.EspecieArquivo;
import dev.lindmanbassi.nuzroll.repository.ArquivoJogo.TabelaArquivo;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

final class ConversorArquivoJogo {

    private static final String TODOS_OS_CLIMAS = "*";

    private ConversorArquivoJogo() {
    }

    static DadosJogo converter(ArquivoJogo arquivo) {
        return converter(arquivo, List.of());
    }

    static DadosJogo converter(ArquivoJogo arquivo, List<ArquivoDlc> dlcs) {

        var jogo = Jogo.deCodigo(arquivo.game());
        var versoes = arquivo.versions()
                .stream()
                .map(Versao::deCodigo)
                .toList();
        var climas = arquivo.weathers()
                .stream()
                .map(Clima::deCodigo)
                .toList();
        var tipoCondicao = arquivo.conditionKind() == null ? TipoCondicao.CLIMA : TipoCondicao.deCodigo(arquivo.conditionKind());

        var sheet = arquivo.sheet();
        var folha = new FolhaSprites(sheet.cols(), sheet.w(), sheet.h(), sheet.rows());
        var especies = converterEspecies(juntarEspecies(jogo, arquivo, dlcs), folha);

        var areas = new ArrayList<Area>();
        arquivo.areas().forEach(area -> areas.add(converterArea(area, null, climas, versoes, especies)));
        dlcs.forEach(dlc -> dlc.areas().forEach(area -> areas.add(converterArea(area, dlc.dlc(), climas, versoes, especies))));

        var ids = new HashSet<String>();
        areas.forEach(area -> {
            if (!ids.add(area.id())) {
                throw new IllegalStateException("Área '" + area.id() + "' aparece mais de uma vez");
            }
        });

        return new DadosJogo(jogo, versoes, climas, tipoCondicao, List.copyOf(areas), especies, folha);
    }

    private static Map<String, EspecieArquivo> juntarEspecies(Jogo jogo, ArquivoJogo arquivo, List<ArquivoDlc> dlcs) {

        var especies = new HashMap<>(arquivo.species());

        for (var dlc : dlcs) {
            if (Jogo.deCodigo(dlc.game()) != jogo) {
                throw new IllegalStateException("A DLC " + dlc.dlc() + " é de outro jogo: " + dlc.game());
            }
            dlc.species().forEach((id, especie) -> {
                if (especies.putIfAbsent(id, especie) != null) {
                    throw new IllegalStateException("Espécie '" + id + "' da DLC " + dlc.dlc() + " já foi cadastrada antes");
                }
            });
        }

        return especies;
    }

    private static Map<String, Especie> converterEspecies(Map<String, EspecieArquivo> especies, FolhaSprites folha) {

        var convertidas = new HashMap<String, Especie>();

        especies.forEach((id, especie) -> {
            if (especie.i() < 0 || especie.i() >= folha.capacidade()) {
                throw new IllegalStateException("Espécie '" + id + "' com índice de sprite fora da folha: " + especie.i());
            }
            convertidas.put(id, new Especie(id, especie.name(), especie.dex(), List.copyOf(especie.types()), especie.i()));
        });

        return Map.copyOf(convertidas);
    }

    private static Area converterArea(AreaArquivo area, String dlc, List<Clima> climasDoJogo, List<Versao> versoes,
                                      Map<String, Especie> especies) {

        if (dlc != null && !area.name().endsWith(" (DLC - " + dlc + ")")) {
            throw new IllegalStateException("Área '" + area.id() + "' da DLC " + dlc + " precisa terminar com (DLC - " + dlc + ")");
        }

        var climas = area.weathers()
                .stream()
                .map(Clima::deCodigo)
                .toList();

        if (!climasDoJogo.containsAll(climas)) {
            throw new IllegalStateException("Área '" + area.id() + "' tem clima fora dos climas do jogo: " + area.weathers());
        }

        var tabelas = area.tables()
                .stream()
                .map(tabela -> converterTabela(area.id(), tabela, climas, versoes, especies))
                .toList();

        return new Area(area.id(), area.name(), area.group(), climas, tabelas, dlc);
    }

    private static TabelaEncontro converterTabela(String areaId, TabelaArquivo tabela, List<Clima> climasDaArea,
                                                  List<Versao> versoes, Map<String, Especie> especies) {

        var climas = converterClimas(areaId, tabela.weather(), climasDaArea);

        var encontros = tabela.encounters()
                .stream()
                .map(encontro -> converterEncontro(areaId, encontro, versoes, especies))
                .toList();

        var lugar = tabela.place() == null ? "" : tabela.place();
        return new TabelaEncontro(Metodo.deCodigo(tabela.method()), climas, lugar, encontros);
    }

    private static Set<Clima> converterClimas(String areaId, List<String> codigos, List<Clima> climasDaArea) {

        if (codigos.contains(TODOS_OS_CLIMAS)) {
            return Set.copyOf(climasDaArea);
        }

        var climas = codigos.stream()
                .map(Clima::deCodigo)
                .collect(Collectors.toUnmodifiableSet());

        if (!climasDaArea.containsAll(climas)) {
            throw new IllegalStateException("Área '" + areaId + "' tem tabela com clima fora dos climas da área: " + codigos);
        }

        return climas;
    }

    private static Encontro converterEncontro(String areaId, EncontroArquivo encontro, List<Versao> versoes,
                                              Map<String, Especie> especies) {

        if (!especies.containsKey(encontro.species())) {
            throw new IllegalStateException("Área '" + areaId + "' cita a espécie '" + encontro.species() + "', que não existe no arquivo");
        }

        var taxas = new EnumMap<Versao, Integer>(Versao.class);
        versoes.forEach(versao -> taxas.put(versao, encontro.taxa(versao)));

        return new Encontro(encontro.species(), Map.copyOf(taxas), encontro.level(), encontro.note());
    }
}
