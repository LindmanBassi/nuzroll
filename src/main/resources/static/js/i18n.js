export const IDIOMAS = ['pt', 'en'];

const TIPOS_EN = { Normal: 'Normal', Fire: 'Fire', Water: 'Water', Grass: 'Grass', Electric: 'Electric', Ice: 'Ice', Fighting: 'Fighting', Poison: 'Poison', Ground: 'Ground', Flying: 'Flying', Psychic: 'Psychic', Bug: 'Bug', Rock: 'Rock', Ghost: 'Ghost', Dragon: 'Dragon', Dark: 'Dark', Steel: 'Steel', Fairy: 'Fairy' };

export const TEXTOS = {
  pt: {
    titulo: 'Roleta Nuzlocke',
    jogos: {
      swsh: {
        titulo: 'Sword e Shield',
        dicaMetodos: 'Pesca e água exigem itens que você só ganha mais pra frente. Presentes, trocas, fósseis, estáticos e fixos também começam desmarcados: marque o que valer no seu Nuzlocke. Se a área só tiver esse tipo de encontro, ele já vem marcado.'
      },
      sv: {
        titulo: 'Scarlet e Violet',
        dicaMetodos: 'Na água só conta depois que o Koraidon/Miraidon aprende a nadar (Titã Bombirdier). Presentes, trocas, estáticos e fixos também começam desmarcados: marque o que valer no seu Nuzlocke. Se a área só tiver esse tipo de encontro, ele já vem marcado.'
      }
    },
    condicao: {
      weather: { rotulo: 'Clima atual na área', qualquer: 'qualquer clima', todos: 'Todos os climas da área' },
      time: { rotulo: 'Horário no jogo', qualquer: 'qualquer horário', todos: 'Todos os horários' }
    },
    condicoes: { normal: 'Normal', overcast: 'Nublado', rain: 'Chuva', thunder: 'Tempestade', sun: 'Sol forte', snow: 'Neve', blizzard: 'Nevasca', sand: 'Tempestade de areia', fog: 'Neblina', morning: 'Manhã', day: 'Dia', evening: 'Fim de tarde', night: 'Noite' },
    metodos: { ow: 'Visíveis no mapa', grass: 'Grama (!)', water: 'Na água', fish: 'Pesca', tree: 'Árvores de frutas', gift: 'Presentes', trade: 'Trocas', fossil: 'Fósseis', static: 'Lendários e estáticos', fixed: 'Fixos' },
    metodosCurtos: { ow: 'visível', grass: 'grama (!)', water: 'água', fish: 'pesca', tree: 'árvore', gift: 'presente', trade: 'troca', fossil: 'fóssil', static: 'estático', fixed: 'fixo' },
    tipos: { Normal: 'Normal', Fire: 'Fogo', Water: 'Água', Grass: 'Planta', Electric: 'Elétrico', Ice: 'Gelo', Fighting: 'Lutador', Poison: 'Venenoso', Ground: 'Terrestre', Flying: 'Voador', Psychic: 'Psíquico', Bug: 'Inseto', Rock: 'Pedra', Ghost: 'Fantasma', Dragon: 'Dragão', Dark: 'Sombrio', Steel: 'Aço', Fairy: 'Fada' },
    separadorDecimal: ',',
    jogoBase: 'jogo base',
    jogoBaseEDlcs: 'jogo base e DLCs',
    qualquer: 'Qualquer',
    qualquerLugar: 'Qualquer lugar',
    dicaSimples: 'Todo Pokémon possível tem a mesma chance, mesmo os raros.',
    dicaPonderado: 'Cada fatia tem o tamanho da chance real de encontrar aquele Pokémon.',
    umMetodo: 'Deixe pelo menos um tipo de encontro marcado.',
    nivel: 'Nv.',
    encontrosEm: area => `Encontros possíveis em ${area}`,
    chancesIguais: 'chances iguais',
    chancePonderada: 'chance ponderada',
    semEncontrosLista: 'Nenhum encontro com esses filtros. Escolha outro lugar ou marque outro tipo de encontro.',
    semEncontros: 'Nenhum encontro com esses filtros.',
    falhaLista: 'Não foi possível carregar os encontros desta área.',
    falhaEncontros: 'Não foi possível carregar os encontros. Tente de novo em instantes.',
    falhaGiro: 'Não foi possível girar agora. Tente de novo em instantes.',
    girePara: 'Gire para sortear o encontro desta área.',
    deChance: chance => `${chance} de chance`,
    onde: 'onde',
    jaTenho: 'Já tenho, girar de novo',
    girar: 'Girar',
    girarDeNovo: 'Girar de novo',
    carregando: 'Carregando…',
    erroDados: 'Erro ao carregar os dados'
  },
  en: {
    titulo: 'Nuzlocke Wheel',
    jogos: {
      swsh: {
        titulo: 'Sword and Shield',
        dicaMetodos: 'Fishing and water need items you only get later on. Gifts, trades, fossils, static and fixed encounters also start unchecked: check whatever counts in your Nuzlocke. If the area only has that kind of encounter, it comes checked already.'
      },
      sv: {
        titulo: 'Scarlet and Violet',
        dicaMetodos: 'Water only counts once Koraidon/Miraidon learns to swim (Bombirdier Titan). Gifts, trades, static and fixed encounters also start unchecked: check whatever counts in your Nuzlocke. If the area only has that kind of encounter, it comes checked already.'
      }
    },
    condicao: {
      weather: { rotulo: 'Current weather in the area', qualquer: 'any weather', todos: 'Every weather in the area' },
      time: { rotulo: 'In-game time', qualquer: 'any time', todos: 'Every time of day' }
    },
    condicoes: { normal: 'Normal', overcast: 'Overcast', rain: 'Rain', thunder: 'Thunderstorm', sun: 'Intense sun', snow: 'Snow', blizzard: 'Snowstorm', sand: 'Sandstorm', fog: 'Heavy fog', morning: 'Morning', day: 'Day', evening: 'Evening', night: 'Night' },
    metodos: { ow: 'Overworld', grass: 'Grass (!)', water: 'Water', fish: 'Fishing', tree: 'Berry trees', gift: 'Gifts', trade: 'Trades', fossil: 'Fossils', static: 'Legendary & static', fixed: 'Fixed' },
    metodosCurtos: { ow: 'overworld', grass: 'grass (!)', water: 'water', fish: 'fishing', tree: 'tree', gift: 'gift', trade: 'trade', fossil: 'fossil', static: 'static', fixed: 'fixed' },
    tipos: TIPOS_EN,
    separadorDecimal: '.',
    jogoBase: 'base game',
    jogoBaseEDlcs: 'base game and DLCs',
    qualquer: 'Any',
    qualquerLugar: 'Anywhere',
    dicaSimples: 'Every possible Pokémon has the same chance, even the rare ones.',
    dicaPonderado: 'Each slice is as big as the real chance of finding that Pokémon.',
    umMetodo: 'Keep at least one encounter type checked.',
    nivel: 'Lv.',
    encontrosEm: area => `Possible encounters in ${area}`,
    chancesIguais: 'equal chances',
    chancePonderada: 'weighted chance',
    semEncontrosLista: 'No encounters with these filters. Pick another place or check another encounter type.',
    semEncontros: 'No encounters with these filters.',
    falhaLista: 'Could not load the encounters for this area.',
    falhaEncontros: 'Could not load the encounters. Try again in a moment.',
    falhaGiro: 'Could not spin right now. Try again in a moment.',
    girePara: 'Spin to roll the encounter for this area.',
    deChance: chance => `${chance} chance`,
    onde: 'where',
    jaTenho: 'Already have it, spin again',
    girar: 'Spin',
    girarDeNovo: 'Spin again',
    carregando: 'Loading…',
    erroDados: 'Error loading the data'
  }
};

const PAGINA_EN = {
  'Roleta Nuzlocke': 'Nuzlocke Wheel',
  'Carregando…': 'Loading…',
  'Jogo': 'Game',
  'Versão': 'Version',
  'Idioma': 'Language',
  'Filtros': 'Filters',
  'Área': 'Area',
  'Incluir áreas das DLCs': 'Include DLC areas',
  'Onde você está': 'Where you are',
  'Clima atual na área': 'Current weather in the area',
  'Clima': 'Weather',
  'Tipos de encontro que contam': 'Encounter types that count',
  'Tipos de encontro': 'Encounter types',
  'Modo da roleta': 'Wheel mode',
  'Modo': 'Mode',
  'Simples · chances iguais': 'Simple · equal chances',
  'Ponderado · taxa do jogo': 'Weighted · in-game rates',
  'Roleta': 'Wheel',
  'Escolha a área e gire para sortear o encontro.': 'Pick an area and spin to roll your encounter.',
  'Ative o JavaScript para usar a roleta.': 'Turn on JavaScript to use the wheel.',
  'Encontros possíveis': 'Possible encounters',
  'Ordem e level caps': 'Order and level caps',
  'Mapa de Paldea com os 18 desafios numerados na ordem recomendada: ginásios em vermelho, Titãs em verde e Equipe Star em azul': 'Map of Paldea with the 18 challenges numbered in the recommended order: gyms in red, Titans in green and Team Star in blue',
  'Ginásio': 'Gym',
  'Copa': 'Cup',
  'Lendário': 'Legendary',
  'Campeão': 'Champion',
  'Campeã': 'Champion',
  'Titã': 'Titan',
  'Equipe Star': 'Team Star',
  'Liga': 'League',
  'História': 'Story',
  'Planta': 'Grass',
  'Água': 'Water',
  'Fogo': 'Fire',
  'Lutador': 'Fighting',
  'Fantasma': 'Ghost',
  'Fada': 'Fairy',
  'Pedra': 'Rock',
  'Gelo': 'Ice',
  'Sombrio': 'Dark',
  'Dragão': 'Dragon',
  'Inseto': 'Bug',
  'Elétrico': 'Electric',
  'Venenoso': 'Poison',
  'Psíquico': 'Psychic',
  'Terrestre': 'Ground',
  'Aço': 'Steel',
  'Voador': 'Flying',
  'Rota 2': 'Route 2',
  'Rota 5': 'Route 5',
  'Rota 7': 'Route 7',
  'Rota 9': 'Route 9',
  'Stow-on-Side (depois do ginásio)': 'Stow-on-Side (after the gym)',
  'Circhester (depois do ginásio)': 'Circhester (after the gym)',
  'Entrada de Mesagoza': 'Mesagoza entrance',
  'No 3º ginásio': 'At the 3rd gym',
  'No 5º ginásio': 'At the 5th gym',
  'No 7º ginásio': 'At the 7th gym',
  'Dondozo e Tatsugiri': 'Dondozo and Tatsugiri',
  'Elite dos Quatro': 'Elite Four',
  'Mesagoza (Academia)': 'Mesagoza (Academy)',
  'Diretor Clavell': 'Director Clavell',
  'Poco Path (farol)': 'Poco Path (lighthouse)',
  'Nemona (Campeã)': 'Nemona (Champion)',
  'Professora Sada (IA)': 'Professor Sada (AI)',
  'Professor Turo (IA)': 'Professor Turo (AI)',
  'Como funciona e de onde vêm os dados': 'How it works and where the data comes from',
  'Pokémon e nomes relacionados são marcas da Nintendo, Game Freak e The Pokémon Company. Este é um site de fã, sem fins lucrativos.': 'Pokémon and related names are trademarks of Nintendo, Game Freak and The Pokémon Company. This is a non-profit fan site.'
};

const BLOCOS_EN = {
  'caps': 'Level cap: no Pokémon on your team goes above the level of the strongest Pokémon in the next challenge. The number on the right is that level. Battles without a number are against rivals and story bosses, on the way from one challenge to the next.',
  'caps-sv': 'In Scarlet and Violet the order is up to you: this is the order recommended by level. Gyms, Titans and Team Star can be mixed, and the League comes after the 8 gyms. Nemona shows up depending on how many gyms you have beaten: after 2, when you reach the 3rd; after 4, when you reach the 5th; and when you reach the 7th. For the ending (The Way Home) you need to finish all three stories: League, Team Star (Clavell and Penny) and Path of Legends (Arven). After the AI comes its Koraidon (Scarlet) or Miraidon (Violet), Lv. 72, fought with only your own legendary.',
  'swsh-ponderado': 'In weighted mode the roll mimics the game: if the weather is set to "Any", every weather in the area has the same weight; within it, each encounter type you checked (overworld, grass, water, fishing) also has the same weight; and then each Pokémon weighs by its table rate. Berry trees, gifts, trades, fossils, static and fixed encounters weigh by their number of Pokémon: a lone fixed encounter counts as one more Pokémon in the area, not as half of the wheel. In the Wild Area, where there are several grass patches, each patch counts as one table.',
  'swsh-simples': 'In simple mode, every Pokémon that shows up with the chosen filters has the same chance, no matter how rare it is in the game.',
  'swsh-sem-taxa': 'Gifts, trades, fossils, static and fixed encounters have no rate in the game: within each of these types, every Pokémon weighs the same. The strong Wild Area Pokémon count as fixed; they are high level and change with the weather. Left out: the starters (everyone picks their own), curry encounters, Max Raids, the Pikachu and Eevee that need a Let\'s Go save, the Galarian Slowpoke from Wedgehurst station and everything that only comes after becoming Champion: Charmander, Type: Null and Zacian/Zamazenta. The DLCs include the Master Dojo gifts (Kubfu, Bulbasaur or Squirtle, and Porygon), the Cosmog from Freezington, Calyrex with the steed you choose and the Regis from the ruins. Left out: the Galarian legendary birds, the Dynamax Adventures legendaries and the Diglett hunt rewards.',
  'swsh-weald': 'Slumbering Weald counts as the 2nd visit, on the Darkest Day, before the final against Leon: on the first visit you can\'t catch anything yet. The forest entrance has level 2-3 Pokémon and the deep forest, level 45-47.',
  'swsh-honra': 'In the Wild Area, some Pokémon show up at a higher level than you can catch with the badges you have. If you roll one of those, or a duplicate (dupes clause), just spin again. Nuzlocke is on the honor system.',
  'swsh-fontes': 'Wild Area rates: <a href="https://gamerguides.com/pokemon-sword-and-shield/guide/the-wild-area/rolling-fields/random-encounter-data">GamerGuides</a>, checked table by table against <a href="https://pokemondb.net/location/galar-rolling-fields">PokémonDB</a> and, where the two disagreed, against Serebii. Routes, caves, cities, gifts, trades and strong Pokémon: <a href="https://serebii.net/pokearth/galar/route1.shtml">Serebii</a>. The few tables that don\'t add up to 100% even in the sources were normalized. Isle of Armor and Crown Tundra DLCs: PokémonDB rates checked against Serebii, which also provided the weather of each area, the special encounters, the gifts and the legendaries. Icons: <a href="https://github.com/msikma/pokesprite">PokéSprite</a>.',
  'sv-ponderado': 'In weighted mode: if the time is set to "Any", every time of day has the same weight; within it, overworld and water split their share equally, and gifts, trades, static and fixed encounters weigh by their number of Pokémon (a lone fixed encounter counts as one more Pokémon in the area); each biome in the area (grassland, forest, lake, cave…) counts as one table; and, within the biome, each Pokémon weighs by its in-game spawn weight. The game doesn\'t say how much of each biome the area has, so with "Anywhere" a small biome counts as much as a big one. For a more faithful roll, pick the biome you are walking in under "Where you are": then only its spawns count.',
  'sv-simples': 'In simple mode, every Pokémon that shows up with the chosen filters has the same chance, no matter how rare it is in the game.',
  'sv-formas': 'Forms that only change appearance (Flabébé colors, Squawkabilly plumages, Basculin stripes, gender, Deerling seasons, Tatsugiri forms) count as a single Pokémon. Forms with a different type or style count separately: the Paldean Tauros, the Paldean Wooper, Oricorio and the Lycanroc forms.',
  'sv-sem-taxa': 'Gifts, trades, static and fixed encounters have no rate in the game: within each type, they all weigh the same. "Fixed" includes the Pokémon standing at spots on the map, the Tera Pokémon that are already Terastallized, the Gimmighoul in chests and the former Titans. Left out: mass outbreaks, Tera Raids, the Snacksworth legendaries and everything that comes after the DLC stories: the Loyal Three, Bloodmoon Ursaluna, Pecharunt and the new Paradox Pokémon.',
  'sv-honra': 'The level shown is the range the Pokémon appears at in that area. If you roll a duplicate (dupes clause), just spin again. Nuzlocke is on the honor system.',
  'sv-fontes': 'Spawns, weights, times, levels and fixed Pokémon: <a href="https://bulbapedia.bulbagarden.net/wiki/South_Province_(Area_One)">Bulbapedia</a>, area by area, with data extracted from the game; the version exclusives were checked against the official list. Trades, gifts and Titans: <a href="https://serebii.net/scarletviolet/ingametrades.shtml">Serebii</a>. The Teal Mask and The Indigo Disk DLCs and Pokémon League: <a href="https://github.com/TurboTime29/Scarlet-Pokedex">TurboTime29/Scarlet-Pokedex</a>. Icons: <a href="https://github.com/PokeAPI/sprites">PokéAPI</a>.'
};

const ATRIBUTOS = ['aria-label', 'alt'];
const SEPARADOR = ' · ';
const NIVEL = /^Nv\. (.+)$/;

const textosOriginais = new WeakMap();
const atributosOriginais = new WeakMap();
const blocosOriginais = new WeakMap();

function paraIngles(texto) {
  if (texto in PAGINA_EN) return PAGINA_EN[texto];
  const nivel = texto.match(NIVEL);
  if (nivel) return `Lv. ${nivel[1]}`;
  if (!texto.includes(SEPARADOR)) return null;
  const partes = texto.split(SEPARADOR);
  return partes.some(parte => parte in PAGINA_EN) ? partes.map(parte => PAGINA_EN[parte] ?? parte).join(SEPARADOR) : null;
}

function traduzirTexto(no, idioma) {
  if (!textosOriginais.has(no)) {
    const original = no.nodeValue.trim();
    if (!original || !paraIngles(original)) return;
    textosOriginais.set(no, no.nodeValue);
  }
  const original = textosOriginais.get(no);
  no.nodeValue = idioma === 'en' ? original.replace(original.trim(), paraIngles(original.trim())) : original;
}

function traduzirAtributos(elemento, idioma) {
  for (const atributo of ATRIBUTOS) {
    const valor = elemento.getAttribute(atributo);
    if (valor === null) continue;
    const originais = atributosOriginais.get(elemento) || {};
    if (!(atributo in originais)) {
      if (!paraIngles(valor)) continue;
      originais[atributo] = valor;
      atributosOriginais.set(elemento, originais);
    }
    elemento.setAttribute(atributo, idioma === 'en' ? paraIngles(originais[atributo]) : originais[atributo]);
  }
}

export function traduzirPagina(idioma) {
  document.documentElement.lang = idioma === 'en' ? 'en' : 'pt-BR';

  document.querySelectorAll('[data-i18n]').forEach(bloco => {
    if (!blocosOriginais.has(bloco)) blocosOriginais.set(bloco, bloco.innerHTML);
    bloco.innerHTML = idioma === 'en' ? BLOCOS_EN[bloco.dataset.i18n] : blocosOriginais.get(bloco);
  });

  const textos = document.createTreeWalker(document.body, NodeFilter.SHOW_TEXT, {
    acceptNode: no => no.parentElement.closest('[data-i18n], script, style') ? NodeFilter.FILTER_REJECT : NodeFilter.FILTER_ACCEPT
  });
  for (let no = textos.nextNode(); no; no = textos.nextNode()) traduzirTexto(no, idioma);

  document.querySelectorAll(ATRIBUTOS.map(atributo => `[${atributo}]`).join(',')).forEach(elemento => traduzirAtributos(elemento, idioma));
}
