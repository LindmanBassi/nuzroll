# 🎰 Nuzroll – Roleta de encontros Nuzlocke

[![CI](https://github.com/LindmanBassi/nuzroll/actions/workflows/ci.yml/badge.svg)](https://github.com/LindmanBassi/nuzroll/actions/workflows/ci.yml)
![Java 21](https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white)
![Spring Boot 4](https://img.shields.io/badge/Spring%20Boot-4-6DB33F?logo=springboot&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-deploy-2496ED?logo=docker&logoColor=white)
[![Licença MIT](https://img.shields.io/badge/licen%C3%A7a-MIT-green)](LICENSE)

**🌐 [Abrir o Nuzroll](https://nuzroll.lindmandev.com)** · **📘 [Documentação da API (Swagger)](https://nuzroll.lindmandev.com/swagger-ui/index.html)**

<p align="center"><img src="imagens/roleta-girando.gif" alt="Roleta do Nuzroll girando e sorteando um Pokémon" width="360"></p>

O **Nuzroll** é um site que sorteia qual Pokémon capturar em cada área de **Pokémon Sword/Shield** e **Scarlet/Violet**, para quem joga **Nuzlocke**. Nos jogos atuais os Pokémon ficam visíveis no mapa, então a regra clássica do "primeiro encontro da rota" perdeu a aleatoriedade. O Nuzroll devolve essa aleatoriedade com uma roleta em que cada fatia tem o tamanho da chance real de encontrar aquele Pokémon.

O backend é em **Java 21 e Spring Boot**: os dados de encontros de cada jogo são carregados de um JSON no startup e mantidos em memória, e a regra do sorteio fica em um service testado contra casos calculados à mão. O frontend é HTML, CSS e JavaScript puro, servido pela própria aplicação.

- 🎮 Dois jogos, cada um com o próprio estado: Sword/Shield (46 áreas no jogo base) e Scarlet/Violet (36 áreas no jogo base, as mesmas que a comunidade conta no Nuzlocke), na ordem de progressão
- ⚔️ Encontros exclusivos de cada versão
- 🌦️ Clima da Wild Area, no Sword/Shield, e horário do dia, no Scarlet/Violet, que mudam os Pokémon que aparecem
- 📍 No Scarlet/Violet, escolha do bioma em que você está (pradaria, floresta, lago…)
- 🌿 Escolha dos tipos de encontro que contam: visíveis no mapa, grama, água, pesca, árvores, presentes, trocas, fósseis, estáticos e fixos
- 🏷️ Nível e observações de cada encontro (troca, presente, Pokémon forte)
- 🗺️ Ordem dos desafios e level caps nos dois jogos, com as lutas de rival e da história no caminho e o mapa de Paldea marcando onde fica cada desafio
- 🧩 DLCs dos dois jogos, que o jogador inclui ou não no Nuzlocke marcando uma caixa ao lado da área: The Isle of Armor e The Crown Tundra (35 áreas) no Sword/Shield, The Teal Mask e The Indigo Disk (23 áreas) no Scarlet/Violet
- ⚖️ Modo ponderado (taxa real do jogo) ou simples (chances iguais)
- 🌐 Site em português ou inglês, com um botão no topo; na primeira visita, segue o idioma do navegador
- 📱 Feito para o celular, com tema claro e escuro

![Roleta do Nuzroll](imagens/roleta.png)

<details>
<summary><strong>No celular</strong></summary>

<img src="imagens/celular.png" alt="Roleta no celular" width="300">

</details>

---

## 🚧 Status do Projeto

- [x] Carregamento e validação dos dados de encontros no startup
- [x] Regra do sorteio (modos ponderado e simples, clima ou horário, versão, lugar e tipos de encontro)
- [x] Cidades, presentes, trocas, fósseis, estáticos e Pokémon fixos do Sword/Shield
- [x] Scarlet e Violet (jogo base)
- [x] API REST com tratamento global de erros em `ProblemDetail`
- [x] Documentação da API com Swagger (OpenAPI)
- [x] Frontend com roleta animada em canvas
- [x] Testes unitários e de integração com MockMvc
- [x] CI com GitHub Actions
- [x] Imagem Docker
- [x] Deploy em produção
- [x] Site e API em português e inglês
- [ ] Dupes clause automática e runs salvas (PostgreSQL, Spring Data JPA e Flyway)
- [x] DLCs do Scarlet/Violet: The Teal Mask e The Indigo Disk
- [x] DLCs do Sword/Shield: The Isle of Armor e The Crown Tundra

---

## 🎲 Regra do sorteio

O sorteio imita o jogo em quatro escolhas seguidas: **um clima**, depois **um tipo de encontro**, depois **uma tabela** e, por fim, **o Pokémon pela taxa** da tabela.

No Scarlet/Violet, o papel do clima é feito pelo **horário do dia**, e cada bioma da área é uma tabela.

1. **Climas considerados (W):** com clima "qualquer", ou com um clima que a área não tem, entram todos os climas da área. Com um clima específico, só ele.
2. **Tipos de encontro efetivos:** os marcados que existem na área. Se nenhum existir (por exemplo, numa cidade que só tem troca), valem todos os tipos da área. Com um lugar escolhido (só no Scarlet/Violet), as tabelas selvagens de outros biomas saem; presentes, trocas, estáticos e fixos continuam. A regra dos tipos efetivos vale também para o lugar: num rio que só tem encontros na água, a água entra mesmo sem estar marcada.
3. **Tabelas ativas:** para cada clima, valem as tabelas dos tipos de encontro efetivos que se aplicam àquele clima e têm algum Pokémon na versão escolhida. Elas são agrupadas por tipo de encontro (M).
4. **Peso de cada espécie:**

   ```
   peso(s) = Σ_w (1/|W|) · Σ_{m ∈ M_w} p_w(m) · Σ_{t ∈ T(w,m)} (1/|T(w,m)|) · taxa_t(s) / soma_t
   ```

   O peso de cada tipo, `p_w(m)`, é proporcional ao número de Pokémon. Os tipos com taxa (visíveis, grama, água, pesca) juntam os Pokémon deles (`n_R`) e dividem essa fatia igualmente. Árvore, presentes, trocas, fósseis, estáticos e fixos têm poucos Pokémon cada e ficam com `n_m / N`, onde `N` soma tudo. Assim um fixo sozinho conta como um Pokémon a mais na área, e não como metade da roleta: no Galar Mine, com 6 visíveis e 1 fixo, o Carkol fica com 1/7. Só com tipos com taxa marcados, cada um pesa `1/|M_w|`.

5. **Normalização:** os pesos são divididos pela soma, para fechar 100%. Algumas tabelas não somam 100 nem nas fontes, por isso cada taxa é sempre relativa ao total da própria tabela.
6. **Modo simples:** a mesma lista de Pokémon, com chances iguais.
7. **Sorteio:** escolha ponderada pela probabilidade acumulada, com um `RandomGenerator` injetado (fixo nos testes, para o resultado ser determinístico).

Exemplo, na **Rota 1** em Sword, com visíveis e grama marcados:

| Pokémon | Cálculo | Chance |
|---|---|---|
| Skwovet | 0,5 × 50/100 (visíveis) + 0,5 × 40/100 (grama) | **45%** |
| Rookidee | 0,5 × 30/100 (visíveis) | **15%** |
| Blipbug | 0,5 × 30/100 (grama) | **15%** |

A lista sai em ordem decrescente de chance e, no empate, pelo nome. Presentes, trocas, fósseis, estáticos e fixos não têm taxa no jogo: dentro de cada um desses tipos, todos os Pokémon pesam igual.

---

## 🔌 API

O prefixo é por jogo: `swsh` (Sword/Shield) ou `sv` (Scarlet/Violet). Cada jogo é um arquivo de dados no mesmo formato. A documentação interativa fica em [`/swagger-ui/index.html`](https://nuzroll.lindmandev.com/swagger-ui/index.html), onde dá para testar cada endpoint pelo navegador.

| Método | Rota | Descrição |
|--------|------|-----------|
| GET | `/api/jogos` | Jogos disponíveis, com versões, climas ou horários, tipos de encontro padrão e folha de sprites |
| GET | `/api/jogos/{jogo}/areas` | Áreas em ordem de progressão, com climas, lugares e tipos de encontro disponíveis em cada versão |
| GET | `/api/jogos/{jogo}/areas/{areaId}/encontros` | Encontros possíveis com a chance de cada um |
| POST | `/api/jogos/{jogo}/areas/{areaId}/sorteios` | Sorteia um Pokémon e devolve a lista usada na roleta e o `indice` sorteado |

Filtros (na query string do GET e no corpo do POST), todos opcionais:

| Filtro | Valores | Padrão |
|--------|---------|--------|
| `versao` | `sword`, `shield` (swsh) ou `scarlet`, `violet` (sv) | `sword` ou `scarlet` |
| `clima` | `any`, `normal`, `overcast`, `rain`, `thunder`, `sun`, `snow`, `blizzard`, `sand`, `fog` (swsh) ou `any`, `morning`, `day`, `evening`, `night` (sv) | `any` |
| `lugar` | `any` ou um dos `lugares` da área (só sv) | `any` |
| `metodos` | `ow`, `grass`, `water`, `fish`, `tree`, `gift`, `trade`, `fossil`, `static`, `fixed` | `ow,grass` (swsh) ou `ow` (sv) |
| `modo` | `weighted`, `simple` | `weighted` |

Os três endpoints de áreas aceitam também `idioma` na query string (`pt`, o padrão, ou `en`, inclusive no POST). Em inglês, a API traduz nomes de área e grupos, lugares, notas e os nomes de forma como "Rotom (Forno)". Nomes de Pokémon e de lugares do jogo já vêm em inglês. Cada lugar da área vem como `{ "id", "nome" }`: o `id` é o valor do filtro `lugar` e não muda com o idioma.

Água e pesca começam de fora porque dependem de itens que o jogador só ganha mais tarde. Os tipos sem taxa também começam de fora, mas entram sozinhos numa área que só tem esse tipo de encontro. A resposta informa em `metodos` os tipos usados de fato.

```http
GET /api/jogos/swsh/areas/route-1/encontros?versao=sword&clima=any&metodos=ow,grass&modo=weighted
```

```json
{
  "climas": ["normal"],
  "metodos": ["ow", "grass"],
  "encontros": [
    {
      "especie": "Skwovet",
      "nome": "Skwovet",
      "dex": 819,
      "tipos": ["Normal"],
      "indiceSprite": 243,
      "probabilidade": 0.45,
      "metodos": ["ow", "grass"],
      "climas": ["normal"],
      "lugares": [],
      "nivel": null,
      "notas": []
    }
  ]
}
```

```http
POST /api/jogos/swsh/areas/route-1/sorteios
Content-Type: application/json

{ "versao": "sword", "clima": "any", "metodos": ["ow", "grass"], "modo": "weighted" }
```

A resposta traz `climas`, `metodos`, `encontros` (a mesma lista do GET) e `indice`, a posição do Pokémon sorteado. O frontend desenha a roleta com essa lista e anima até o `indice`.

---

## ⚠️ Tratamento de Erros

Erros padronizados no formato **`ProblemDetail` (RFC 9457)**, centralizados em um `@RestControllerAdvice`.

- Hierarquia de exceções com `NuzrollException`, em que cada exceção define seu próprio `ProblemDetail`
- `400` para filtros inválidos, com a lista de `campos-invalidos` e mensagens em português, inclusive para uma versão ou um clima de outro jogo
- `400` para corpo da requisição ausente ou malformado
- `404` para jogo ou área inexistente
- `422` para um sorteio sem nenhum Pokémon possível com os filtros escolhidos

```json
{
  "title": "Parâmetros inválidos",
  "status": 400,
  "detail": "Existem filtros inválidos na requisição",
  "campos-invalidos": [
    { "campo": "versao", "mensagem": "Versão inválida para este jogo. Use scarlet ou violet" }
  ]
}
```

---

## 🗂️ Arquitetura

API REST no padrão MVC, com pacotes por camada:

```
dev.lindmanbassi.nuzroll
├── config/        → gerador aleatório, cache dos arquivos estáticos e documentação OpenAPI
├── controller/    → endpoints REST
├── service/       → jogos (JogoService), regra do sorteio (EncontroService), sorteio (SorteioService) e tradução (TraducaoService)
├── repository/    → leitura dos JSON no startup e dados em memória
├── domain/        → áreas, tabelas, encontros e espécies
│   └── enums/     → Jogo, Versao, Clima, TipoCondicao, Metodo, Modo, Idioma
├── dto/           → records de request/response
├── exception/     → exceções de negócio
└── handler/       → tratamento global de erros
```

- **Sem banco de dados:** os dados são estáticos. Os arquivos de `src/main/resources/data` são lidos uma vez, convertidos para records imutáveis e validados: um por jogo base (`swsh_encontros.json`, `sv_encontros.json`) e um por DLC (`swsh_isle_of_armor.json`, `swsh_crown_tundra.json`, `sv_teal_mask.json`, `sv_indigo_disk.json`), que traz só as áreas e as espécies novas. Uma espécie inexistente, um sprite fora da folha, um clima desconhecido ou uma área de DLC sem "(DLC - …)" no nome impedem a aplicação de subir.
- **Tradução:** `traducoes_en.json` guarda o inglês dos textos em português dos dados, separado por grupos, áreas, lugares, espécies e notas. Um texto como "Patchy Field · Pradaria" é traduzido parte por parte. A lista `semTraducao` registra os trechos que já estão em inglês, e um teste falha se algum texto dos dados ficar sem tradução.
- **Frontend** em `src/main/resources/static`, sem framework e sem build. Os ícones vêm de uma folha de sprites por jogo, recortada no tamanho que a API informa. Os textos da página ficam em `js/i18n.js`.

---

## 🧪 Testes

- **Dados:** as 81 áreas do Sword/Shield (46 do jogo base e 35 das DLCs) e as 59 do Scarlet/Violet (36 do jogo base e 23 das DLCs) em ordem, as áreas de DLC depois das do jogo base, toda espécie citada existe, todo sprite cabe na folha e arquivos inconsistentes são rejeitados
- **Regra do sorteio:** o exemplo da Rota 1, a pradaria da South Province (Area One), a Pokémon League, Apple Hills e o ovo do Jacq nas DLCs do Scarlet/Violet, Warm-Up Tunnel, Path to the Peak e Crown Shrine nas DLCs do Sword/Shield, probabilidades somando 1 em todas as combinações de jogo, área, versão, clima, lugar, tipos de encontro e modo, exclusivos de versão nos dois jogos, restrição por clima e por horário, tipos de encontro efetivos, filtro de lugar, faixa de nível e modo simples
- **Sorteio:** resultado determinístico com gerador fixo e, em 100 mil sorteios, frequência de cada Pokémon próxima da sua chance
- **API:** os quatro endpoints com MockMvc, incluindo os casos de `400`, `404` e `422` e as respostas em inglês
- **Tradução:** todo grupo, lugar e nota dos dois jogos tem tradução, e textos compostos são traduzidos parte por parte
- **Configuração:** cache dos estáticos, health check e documentação OpenAPI (os filtros de encontros aparecem como parâmetros separados)
- Padrão: `@Nested` por método, `@DisplayName` em português e estrutura Arrange / Act / Assert

```bash
./mvnw test
```

---

## 🛠️ Tecnologias Utilizadas

- Java 21
- Spring Boot 4 (Web MVC, Validation, Actuator)
- Jackson 3
- Lombok
- springdoc-openapi (Swagger UI)
- JUnit 5, Mockito e MockMvc
- HTML, CSS e JavaScript puro (canvas)
- Maven
- Docker
- GitHub Actions

---

## ⚙️ Requisitos para rodar o projeto

- JDK 21
- Docker (opcional, para rodar em container)

| Variável | Padrão | Descrição |
|----------|--------|-----------|
| `PORT` | `8080` | Porta HTTP da aplicação |

---

## 🚀 Como rodar

### 1️⃣ Localmente

```bash
./mvnw spring-boot:run
```

Acesse **http://localhost:8080**.

### 2️⃣ Com Docker

```bash
docker build -t nuzroll .
docker run --rm -p 8080:8080 nuzroll
```

A imagem é construída em duas etapas (build com JDK e execução com JRE) e roda com um usuário sem privilégios.

---

## 🌐 Deploy

Produção roda em uma VPS, em um único container descrito em [`deploy/docker-compose.yml`](deploy/docker-compose.yml): a imagem `nuzroll`, na rede do proxy reverso, sem portas publicadas e com limite de 512 MB de memória. A Cloudflare atende em HTTPS em [nuzroll.lindmandev.com](https://nuzroll.lindmandev.com).

- A aplicação roda atrás de um proxy reverso. O Spring lê os cabeçalhos `X-Forwarded-*` (`server.forward-headers-strategy=framework`).
- Health check em `/actuator/health`, o único endpoint do Actuator exposto.
- Respostas comprimidas com gzip.
- CSS, JS e sprites com cache de um ano. O `index.html` é sempre revalidado e referencia CSS e JS com `?v=N`, que muda a cada nova versão.

Publicar uma versão (no PC, com `docker login` feito):

```powershell
./deploy/publicar.ps1 -Usuario <usuario-docker-hub> -Versao 1.0.0
```

Atualizar na VPS (`/opt/stacks/nuzroll`):

```bash
docker compose pull && docker compose up -d
```

---

## 📚 Fontes dos dados e créditos

- **Dados de encontros:** [GamerGuides](https://gamerguides.com/pokemon-sword-and-shield/guide/the-wild-area/rolling-fields/random-encounter-data), [Serebii](https://serebii.net/pokearth/galar/route1.shtml) [PokémonDB](https://pokemondb.net/location/galar-rolling-fields) e [Bulbapedia](https://bulbapedia.bulbagarden.net/wiki/South_Province_(Area_One)), conferidos tabela por tabela
- **Dados das DLCs do Sword/Shield:** taxas do [PokémonDB](https://pokemondb.net/location/galar-fields-of-honor), conferidas tabela por tabela com o [Serebii](https://serebii.net/pokearth/galar/fieldsofhonor.shtml), que também deu os climas de cada área, os encontros especiais, os presentes e os lendários
- **Dados das DLCs do Scarlet/Violet e da Pokémon League:** [TurboTime29/Scarlet-Pokedex](https://github.com/TurboTime29/Scarlet-Pokedex), conferido contra as áreas do jogo base
- **Ícones:** [PokéSprite](https://github.com/msikma/pokesprite) (Sword/Shield) e [PokéAPI](https://github.com/PokeAPI/sprites) (Scarlet/Violet)
- Ficaram de fora os encontros por curry, os Max Raids, os surtos (mass outbreaks), as Tera Raids, os lendários das Dynamax Adventures e o que só vem depois da história de cada DLC

Pokémon e nomes relacionados são marcas da Nintendo, Game Freak e The Pokémon Company. Este é um site de fã, sem fins lucrativos.

---

## 📄 Licença

Distribuído sob a licença MIT. Veja [LICENSE](LICENSE). Os dados de encontros e os ícones vêm das fontes listadas acima e seguem os termos delas.

---

Desenvolvido por Henrique Lindman ✨
