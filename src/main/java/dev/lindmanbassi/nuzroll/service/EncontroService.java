package dev.lindmanbassi.nuzroll.service;

import dev.lindmanbassi.nuzroll.domain.Area;
import dev.lindmanbassi.nuzroll.domain.DadosJogo;
import dev.lindmanbassi.nuzroll.domain.EncontroPossivel;
import dev.lindmanbassi.nuzroll.domain.FiltroEncontros;
import dev.lindmanbassi.nuzroll.domain.ListaEncontros;
import dev.lindmanbassi.nuzroll.domain.TabelaEncontro;
import dev.lindmanbassi.nuzroll.domain.enums.Clima;
import dev.lindmanbassi.nuzroll.domain.enums.Metodo;
import dev.lindmanbassi.nuzroll.domain.enums.Modo;
import dev.lindmanbassi.nuzroll.domain.enums.Versao;
import dev.lindmanbassi.nuzroll.exception.ParametroInvalidoException;
import dev.lindmanbassi.nuzroll.exception.RecursoNaoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class EncontroService {

    private static final Comparator<EncontroPossivel> MAIOR_CHANCE_PRIMEIRO = Comparator
            .comparingLong((EncontroPossivel encontro) -> Math.round(encontro.probabilidade() * 1e12))
            .reversed()
            .thenComparing(encontro -> encontro.especie().id());

    private static final Pattern NUMERO = Pattern.compile("\\d+");
    private static final String QUALQUER = "any";

    private final JogoService jogoService;

    public ListaEncontros listar(String jogo, String areaId, FiltroEncontros filtro) {

        var dados = jogoService.buscar(jogo);
        var area = dados.buscarArea(areaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Área não encontrada"));
        var versao = versaoEscolhida(dados, filtro);
        var climas = climasConsiderados(dados, area, filtro);
        var lugar = lugarEscolhido(dados, area, filtro);
        var metodos = metodosEfetivos(dados, area, versao, lugar, filtro);
        var acumulados = new LinkedHashMap<String, Acumulado>();

        for (var clima : climas) {
            var tabelasPorMetodo = tabelasAtivas(area, clima, versao, metodos, lugar);
            var pesosMetodos = pesosDosMetodos(tabelasPorMetodo, versao);

            for (var entrada : tabelasPorMetodo.entrySet()) {
                var tabelasDoMetodo = entrada.getValue();
                for (var tabela : tabelasDoMetodo) {
                    var pesoTabela = pesosMetodos.get(entrada.getKey()) / climas.size() / tabelasDoMetodo.size();
                    somarTabela(acumulados, tabela, clima, pesoTabela, versao);
                }
            }
        }

        return new ListaEncontros(climas, metodos, montarEncontros(dados, acumulados, filtro.modo()));
    }

    private Versao versaoEscolhida(DadosJogo dados, FiltroEncontros filtro) {

        if (filtro.versao() == null) {
            return dados.versaoPadrao();
        }

        if (!dados.versoes().contains(filtro.versao())) {
            var opcoes = dados.versoes().stream().map(Versao::getCodigo);
            throw new ParametroInvalidoException("versao", "Versão inválida para este jogo. Use " + listarOpcoes(opcoes));
        }

        return filtro.versao();
    }

    private List<Clima> climasConsiderados(DadosJogo dados, Area area, FiltroEncontros filtro) {

        if (filtro.isQualquerClima()) {
            return area.climas();
        }

        if (!dados.climas().contains(filtro.clima())) {
            var opcoes = Stream.concat(Stream.of(QUALQUER), dados.climas().stream().map(Clima::getCodigo));
            var mensagem = dados.tipoCondicao().getNome() + " inválido para este jogo. Use " + listarOpcoes(opcoes);
            throw new ParametroInvalidoException("clima", mensagem);
        }

        return area.climas().contains(filtro.clima()) ? List.of(filtro.clima()) : area.climas();
    }

    private List<Metodo> metodosEfetivos(DadosJogo dados, Area area, Versao versao, String lugar, FiltroEncontros filtro) {

        Collection<Metodo> marcados = filtro.metodos() == null ? dados.jogo().getMetodosPadrao() : filtro.metodos();
        var disponiveis = area.metodosDisponiveis(versao, lugar);
        var efetivos = disponiveis.stream()
                .filter(marcados::contains)
                .toList();

        return efetivos.isEmpty() ? disponiveis : efetivos;
    }

    private String lugarEscolhido(DadosJogo dados, Area area, FiltroEncontros filtro) {

        if (!dados.jogo().isFiltroDeLugar() || filtro.isQualquerLugar() || !area.lugares().contains(filtro.lugar())) {
            return null;
        }

        return filtro.lugar();
    }

    private Map<Metodo, List<TabelaEncontro>> tabelasAtivas(Area area, Clima clima, Versao versao,
                                                            List<Metodo> metodos, String lugar) {

        return area.tabelas()
                .stream()
                .filter(tabela -> metodos.contains(tabela.metodo()))
                .filter(tabela -> tabela.valePara(clima))
                .filter(tabela -> lugar == null || !tabela.isSelvagem() || tabela.lugar().equals(lugar))
                .filter(tabela -> tabela.total(versao) > 0)
                .collect(Collectors.groupingBy(TabelaEncontro::metodo, LinkedHashMap::new, Collectors.toList()));
    }

    private Map<Metodo, Double> pesosDosMetodos(Map<Metodo, List<TabelaEncontro>> tabelasPorMetodo, Versao versao) {

        var especiesComTaxa = new HashSet<String>();
        var especiesPorMetodo = new EnumMap<Metodo, Integer>(Metodo.class);
        for (var entrada : tabelasPorMetodo.entrySet()) {
            var especies = especiesDe(entrada.getValue(), versao);
            if (entrada.getKey().isPesoPorEspecie()) {
                especiesPorMetodo.put(entrada.getKey(), especies.size());
            } else {
                especiesComTaxa.addAll(especies);
            }
        }

        var metodosComTaxa = tabelasPorMetodo.size() - especiesPorMetodo.size();
        double total = especiesComTaxa.size() + especiesPorMetodo.values().stream().mapToInt(Integer::intValue).sum();
        var pesos = new EnumMap<Metodo, Double>(Metodo.class);
        for (var metodo : tabelasPorMetodo.keySet()) {
            pesos.put(metodo, metodo.isPesoPorEspecie()
                    ? especiesPorMetodo.get(metodo) / total
                    : especiesComTaxa.size() / total / metodosComTaxa);
        }
        return pesos;
    }

    private static Set<String> especiesDe(List<TabelaEncontro> tabelas, Versao versao) {

        return tabelas.stream()
                .flatMap(tabela -> tabela.encontros().stream())
                .filter(encontro -> encontro.taxa(versao) > 0)
                .map(encontro -> encontro.especie())
                .collect(Collectors.toSet());
    }

    private void somarTabela(Map<String, Acumulado> acumulados, TabelaEncontro tabela, Clima clima,
                             double pesoTabela, Versao versao) {

        double total = tabela.total(versao);

        for (var encontro : tabela.encontros()) {
            var taxa = encontro.taxa(versao);
            if (taxa == 0) {
                continue;
            }

            var acumulado = acumulados.computeIfAbsent(encontro.especie(), especie -> new Acumulado());
            acumulado.peso += pesoTabela * taxa / total;
            acumulado.metodos.add(tabela.metodo());
            acumulado.climas.add(clima);
            if (tabela.temLugar()) {
                acumulado.lugares.add(tabela.lugar());
            }
            if (encontro.nivel() != null) {
                acumulado.niveis.add(encontro.nivel());
            }
            if (encontro.nota() != null) {
                acumulado.notas.add(encontro.nota());
            }
        }
    }

    private List<EncontroPossivel> montarEncontros(DadosJogo dados, Map<String, Acumulado> acumulados, Modo modo) {

        var pesoTotal = acumulados.values()
                .stream()
                .mapToDouble(acumulado -> acumulado.peso)
                .sum();

        return acumulados.entrySet()
                .stream()
                .map(entrada -> {
                    var acumulado = entrada.getValue();
                    var probabilidade = modo == Modo.SIMPLES ? 1.0 / acumulados.size() : acumulado.peso / pesoTotal;
                    var especie = dados.buscarEspecie(entrada.getKey()).orElseThrow();

                    return new EncontroPossivel(especie, probabilidade,
                            Collections.unmodifiableSet(acumulado.metodos),
                            Collections.unmodifiableSet(acumulado.climas),
                            Collections.unmodifiableSet(acumulado.lugares),
                            juntarNiveis(acumulado.niveis),
                            Collections.unmodifiableSet(acumulado.notas));
                })
                .sorted(MAIOR_CHANCE_PRIMEIRO)
                .toList();
    }

    static String juntarNiveis(Collection<String> niveis) {

        var numeros = niveis.stream()
                .flatMap(nivel -> NUMERO.matcher(nivel).results())
                .mapToInt(numero -> Integer.parseInt(numero.group()))
                .summaryStatistics();

        if (numeros.getCount() == 0) {
            return null;
        }

        return numeros.getMin() == numeros.getMax()
                ? String.valueOf(numeros.getMin())
                : numeros.getMin() + "-" + numeros.getMax();
    }

    private static String listarOpcoes(Stream<String> opcoes) {

        var lista = opcoes.toList();
        if (lista.size() == 1) {
            return lista.getFirst();
        }
        return String.join(", ", lista.subList(0, lista.size() - 1)) + " ou " + lista.getLast();
    }

    private static final class Acumulado {

        private double peso;
        private final Set<Metodo> metodos = EnumSet.noneOf(Metodo.class);
        private final Set<Clima> climas = EnumSet.noneOf(Clima.class);
        private final Set<String> lugares = new LinkedHashSet<>();
        private final Set<String> niveis = new LinkedHashSet<>();
        private final Set<String> notas = new LinkedHashSet<>();
    }
}
