const API = 'api/jogos';
const VERSAO_IMAGENS = 4;
const CHAVE_JOGO = 'nuzroll-jogo';
const MODOS = ['simple', 'weighted'];
const TAU = Math.PI * 2;
const VOLTAS = 5;
const DURACAO_GIRO_MS = 4200;

const TEXTOS_JOGOS = {
  swsh: {
    titulo: 'Sword e Shield', areaInicial: 'route-1', escalaSprite: 1,
    dicaMetodos: 'Pesca e água exigem itens que você só ganha mais pra frente. Presentes, trocas, fósseis, estáticos e fixos também começam desmarcados: marque o que valer no seu Nuzlocke. Se a área só tiver esse tipo de encontro, ele já vem marcado.'
  },
  sv: {
    titulo: 'Scarlet e Violet', areaInicial: 'south-province-area-one', escalaSprite: 0.8,
    dicaMetodos: 'Na água só conta depois que o Koraidon/Miraidon aprende a nadar (Titã Bombirdier). Presentes, trocas, estáticos e fixos também começam desmarcados: marque o que valer no seu Nuzlocke. Se a área só tiver esse tipo de encontro, ele já vem marcado.'
  }
};
const TEXTOS_CONDICAO = {
  weather: { rotulo: 'Clima atual na área', qualquer: 'qualquer clima', todos: 'Todos os climas da área' },
  time: { rotulo: 'Horário no jogo', qualquer: 'qualquer horário', todos: 'Todos os horários' }
};

const NOMES_VERSOES = { sword: 'Sword', shield: 'Shield', scarlet: 'Scarlet', violet: 'Violet' };
const CONDICOES = { normal: 'Normal', overcast: 'Nublado', rain: 'Chuva', thunder: 'Tempestade', sun: 'Sol forte', snow: 'Neve', blizzard: 'Nevasca', sand: 'Tempestade de areia', fog: 'Neblina', morning: 'Manhã', day: 'Dia', evening: 'Fim de tarde', night: 'Noite' };
const CONDICOES_NO_JOGO = { normal: 'Normal / Clear', overcast: 'Overcast', rain: 'Raining', thunder: 'Thunderstorm', sun: 'Intense Sun', snow: 'Snowing', blizzard: 'Snowstorm', sand: 'Sandstorm', fog: 'Heavy Fog', morning: 'Morning', day: 'Day', evening: 'Evening', night: 'Night' };
const NOMES_METODOS = { ow: 'Visíveis no mapa', grass: 'Grama (!)', water: 'Na água', fish: 'Pesca', tree: 'Árvores de frutas', gift: 'Presentes', trade: 'Trocas', fossil: 'Fósseis', static: 'Lendários e estáticos', fixed: 'Fixos' };
const METODOS_CURTOS = { ow: 'visível', grass: 'grama (!)', water: 'água', fish: 'pesca', tree: 'árvore', gift: 'presente', trade: 'troca', fossil: 'fóssil', static: 'estático', fixed: 'fixo' };
const CORES_TIPOS = { Normal: '#8f918f', Fire: '#e62829', Water: '#2980ef', Grass: '#3fa129', Electric: '#e0ad00', Ice: '#2fb8dc', Fighting: '#ff8000', Poison: '#9141cb', Ground: '#915121', Flying: '#6aa4dc', Psychic: '#ef4179', Bug: '#91a119', Rock: '#a39c74', Ghost: '#704170', Dragon: '#5060e1', Dark: '#624d4e', Steel: '#5a98ad', Fairy: '#e05fe0' };
const NOMES_TIPOS = { Normal: 'Normal', Fire: 'Fogo', Water: 'Água', Grass: 'Planta', Electric: 'Elétrico', Ice: 'Gelo', Fighting: 'Lutador', Poison: 'Venenoso', Ground: 'Terrestre', Flying: 'Voador', Psychic: 'Psíquico', Bug: 'Inseto', Rock: 'Pedra', Ghost: 'Fantasma', Dragon: 'Dragão', Dark: 'Sombrio', Steel: 'Aço', Fairy: 'Fada' };

const $ = seletor => document.querySelector(seletor);
const escapar = texto => String(texto).replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

let jogos = [];
let jogo = null;
const areasPorJogo = {};
const folhasPorJogo = {};
let areas = [];
let filtros = null;

let encontros = [];
let climasConsiderados = [];
let metodosEfetivos = [];
let rotacao = 0;
let girando = false;
let especieSorteada = null;
let falhaNaConsulta = false;
let ultimaConsulta = 0;
let ultimaTroca = 0;

const textosJogo = () => TEXTOS_JOGOS[jogo.id];
const textosCondicao = () => TEXTOS_CONDICAO[jogo.tipoCondicao];
const chaveFiltros = () => `nuzroll-filtros-${jogo.id}`;

function carregarFiltros() {
  const carregados = { versao: jogo.versoes[0], area: textosJogo().areaInicial, dlc: false, clima: 'any', lugar: 'any', metodos: [...jogo.metodosPadrao], modo: 'weighted' };
  try {
    const salvos = JSON.parse(localStorage.getItem(chaveFiltros()) || '{}');
    if (jogo.versoes.includes(salvos.versao)) carregados.versao = salvos.versao;
    if (MODOS.includes(salvos.modo)) carregados.modo = salvos.modo;
    if (typeof salvos.area === 'string') carregados.area = salvos.area;
    if (typeof salvos.dlc === 'boolean') carregados.dlc = salvos.dlc;
    if (typeof salvos.clima === 'string') carregados.clima = salvos.clima;
    if (typeof salvos.lugar === 'string') carregados.lugar = salvos.lugar;
    if (Array.isArray(salvos.metodos) && salvos.metodos.length) carregados.metodos = salvos.metodos.filter(m => m in NOMES_METODOS);
  } catch (e) {}
  return carregados;
}

function salvarFiltros() {
  try {
    localStorage.setItem(chaveFiltros(), JSON.stringify(filtros));
    localStorage.setItem(CHAVE_JOGO, jogo.id);
  } catch (e) {}
}

async function chamarApi(caminho, opcoes) {
  const resposta = await fetch(API + caminho, opcoes);
  const corpo = await resposta.json().catch(() => null);
  if (!resposta.ok) throw new Error(corpo?.detail || `Erro ${resposta.status}`);
  return corpo;
}

const areasVisiveis = () => areas.filter(a => filtros.dlc || !a.dlc);
const areaAtual = () => areasVisiveis().find(a => a.id === filtros.area) || areasVisiveis()[0];
const caminhoArea = () => `/${jogo.id}/areas/${encodeURIComponent(filtros.area)}`;
const imagemDaFolha = () => `${jogo.folhaSprites.imagem}?v=${VERSAO_IMAGENS}`;

function estiloSprite(indice, escala) {
  const folha = jogo.folhaSprites, fator = textosJogo().escalaSprite * escala;
  const largura = folha.largura * fator, altura = folha.altura * fator;
  return `width:${largura}px;height:${altura}px;background-image:url(${imagemDaFolha()});`
    + `background-size:${folha.colunas * largura}px ${folha.linhas * altura}px;`
    + `background-position:-${(indice % folha.colunas) * largura}px -${Math.floor(indice / folha.colunas) * altura}px`;
}

const etiquetasTipos = tipos => tipos.map(t => `<span class="t" style="background:${CORES_TIPOS[t]}">${NOMES_TIPOS[t]}</span>`).join('');

const formatarChance = p => (p * 100 >= 10 ? (p * 100).toFixed(0) : p * 100 >= 1 ? (p * 100).toFixed(1) : (p * 100).toFixed(2)).replace('.', ',') + '%';

function marcar(grupo, atributo, valor) {
  grupo.querySelectorAll('button').forEach(b => b.setAttribute('aria-pressed', Array.isArray(valor) ? valor.includes(b.dataset[atributo]) : b.dataset[atributo] === valor));
}

function renderizarJogo() {
  document.title = `Roleta Nuzlocke · ${textosJogo().titulo}`;
  marcar($('#jogo'), 'g', jogo.id);
  $('#ver').innerHTML = jogo.versoes.map(v => `<button data-v="${v}">${NOMES_VERSOES[v]}</button>`).join('');
  $('#wx-lab').textContent = textosCondicao().rotulo;
  $('#wx').setAttribute('aria-label', textosCondicao().rotulo);
  $('#meth-hint').textContent = textosJogo().dicaMetodos;
  document.querySelectorAll('[data-jogo]').forEach(bloco => bloco.toggleAttribute('hidden', bloco.dataset.jogo !== jogo.id));

  renderizarAreas();
}

function renderizarAreas() {
  const temDlc = areas.some(a => a.dlc);
  $('#dlc-box').hidden = !temDlc;
  $('#dlc').checked = filtros.dlc;
  $('#sub').textContent = `Pokémon ${textosJogo().titulo} · ${temDlc && filtros.dlc ? 'jogo base e DLCs' : 'jogo base'}`;
  const visiveis = areasVisiveis();
  $('#area').innerHTML = visiveis
    .map(a => `<option value="${escapar(a.id)}">${a.grupo.startsWith('Wild') ? 'Wild Area · ' : ''}${escapar(a.nome)}</option>`)
    .join('');
  if (!visiveis.some(a => a.id === filtros.area)) filtros.area = visiveis[0].id;
}

function renderizarControles() {
  document.body.className = filtros.versao;
  marcar($('#ver'), 'v', filtros.versao);

  const area = areaAtual();
  $('#area').value = area.id;
  $('#area-hint').textContent = area.grupo;

  if (!area.lugares.includes(filtros.lugar)) filtros.lugar = 'any';
  $('#pl-box').hidden = area.lugares.length < 2;
  $('#pl').innerHTML = ['any', ...area.lugares]
    .map(l => `<button data-p="${escapar(l)}">${l === 'any' ? 'Qualquer lugar' : escapar(l)}</button>`)
    .join('');
  marcar($('#pl'), 'p', filtros.lugar);

  $('#wx-box').hidden = !area.condicaoImporta;
  if (filtros.clima !== 'any' && (!area.climas.includes(filtros.clima) || !area.condicaoImporta)) filtros.clima = 'any';
  $('#wx').innerHTML = ['any', ...area.climas]
    .map(c => `<button data-w="${c}" title="${c === 'any' ? textosCondicao().todos : CONDICOES_NO_JOGO[c]}">${c === 'any' ? 'Qualquer' : CONDICOES[c]}</button>`)
    .join('');
  marcar($('#wx'), 'w', filtros.clima);

  $('#meth').innerHTML = area.metodos[filtros.versao].map(m => `<button data-me="${m}">${NOMES_METODOS[m]}</button>`).join('');
  marcar($('#meth'), 'me', filtros.metodos);

  marcar($('#mode'), 'm', filtros.modo);
  $('#mode-hint').textContent = filtros.modo === 'simple'
    ? 'Todo Pokémon possível tem a mesma chance, mesmo os raros.'
    : 'Cada fatia tem o tamanho da chance real de encontrar aquele Pokémon.';
}

function descreverOnde(encontro) {
  const partes = [];
  if (encontro.nivel) partes.push(`Nv. ${encontro.nivel}`);
  if (encontro.notas.length) partes.push(encontro.notas.join(' / '));
  partes.push(encontro.metodos.map(m => METODOS_CURTOS[m]).join(' · '));
  const variasCondicoes = areaAtual().condicaoImporta && climasConsiderados.length > 1 && encontro.climas.length < climasConsiderados.length;
  if (variasCondicoes) partes.push(encontro.climas.map(c => CONDICOES[c]).join(', '));
  return escapar(partes.join(' · '));
}

function renderizarLista() {
  const area = areaAtual();
  const textoCondicao = climasConsiderados.length > 1 ? textosCondicao().qualquer : (CONDICOES[climasConsiderados[0]] || '').toLowerCase();

  $('#list-h').textContent = `Encontros possíveis em ${area.nome}`;
  if (falhaNaConsulta) {
    $('#list-sub').textContent = 'Não foi possível carregar os encontros desta área.';
  } else {
    $('#list-sub').textContent = encontros.length
      ? `${encontros.length} Pokémon · Pokémon ${NOMES_VERSOES[filtros.versao]} · ${filtros.lugar !== 'any' ? filtros.lugar.toLowerCase() + ' · ' : ''}${area.condicaoImporta ? textoCondicao + ' · ' : ''}${filtros.modo === 'simple' ? 'chances iguais' : 'chance ponderada'}`
      : 'Nenhum encontro com esses filtros. Escolha outro lugar ou marque outro tipo de encontro.';
  }

  const maior = encontros[0]?.probabilidade || 1;
  $('#rows').innerHTML = encontros.map(e => `<div class="row${especieSorteada === e.especie ? ' hit' : ''}">
    <span class="spr" style="${estiloSprite(e.indiceSprite, 1)}" role="img" aria-label="${escapar(e.nome)}"></span>
    <span><span class="n">${escapar(e.nome)}</span> <span class="types">${etiquetasTipos(e.tipos)}</span></span>
    <span class="p">${formatarChance(e.probabilidade)}</span>
    <span class="bar"><i style="width:${(e.probabilidade / maior * 100).toFixed(1)}%"></i></span>
    <span class="how">${descreverOnde(e)}</span>
  </div>`).join('');
}

const canvas = $('#cv'), ctx = canvas.getContext('2d');

function desenhar() {
  const tamanho = canvas.clientWidth, dpr = window.devicePixelRatio || 1;
  if (!tamanho || !jogo) return;
  if (canvas.width !== Math.round(tamanho * dpr)) canvas.width = canvas.height = Math.round(tamanho * dpr);

  ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
  ctx.clearRect(0, 0, tamanho, tamanho);
  const raio = tamanho / 2 - 4, centro = tamanho / 2;
  const folha = jogo.folhaSprites, imagem = folhasPorJogo[jogo.id];
  const imagemPronta = imagem?.complete && imagem.naturalWidth > 0;

  ctx.save();
  ctx.translate(centro, centro);
  ctx.rotate(rotacao);

  if (!encontros.length) {
    ctx.beginPath();
    ctx.arc(0, 0, raio, 0, TAU);
    ctx.fillStyle = getComputedStyle($('#res')).backgroundColor;
    ctx.fill();
  }

  let inicio = -Math.PI / 2;
  encontros.forEach((e, i) => {
    const fatia = e.probabilidade * TAU;
    ctx.beginPath();
    ctx.moveTo(0, 0);
    ctx.arc(0, 0, raio, inicio, inicio + fatia);
    ctx.closePath();
    ctx.fillStyle = CORES_TIPOS[e.tipos[0]];
    ctx.fill();
    if (i % 2) { ctx.fillStyle = 'rgba(255,255,255,.12)'; ctx.fill(); }
    if (encontros.length > 1) { ctx.strokeStyle = 'rgba(0,0,0,.35)'; ctx.lineWidth = 1.5; ctx.stroke(); }

    const meio = inicio + fatia / 2, distancia = raio * 0.7, arco = distancia * fatia;
    if (imagemPronta && arco > 26) {
      const escala = Math.min(1, arco / 72, raio / 150), largura = folha.largura * escala, altura = folha.altura * escala;
      ctx.save();
      ctx.rotate(meio);
      ctx.translate(distancia, 0);
      ctx.rotate(-meio - rotacao);
      ctx.imageSmoothingEnabled = false;
      ctx.drawImage(imagem,
        (e.indiceSprite % folha.colunas) * folha.largura, Math.floor(e.indiceSprite / folha.colunas) * folha.altura, folha.largura, folha.altura,
        -largura / 2, -altura / 2, largura, altura);
      ctx.restore();
    }
    inicio += fatia;
  });
  ctx.restore();

  ctx.beginPath();
  ctx.arc(centro, centro, raio, 0, TAU);
  ctx.lineWidth = 6;
  ctx.strokeStyle = getComputedStyle(document.body).color;
  ctx.stroke();
}

function mostrarResultado(encontro) {
  const res = $('#res');
  if (!encontro) {
    res.className = 'res empty';
    res.textContent = encontros.length ? 'Gire para sortear o encontro desta área.' : 'Nenhum encontro com esses filtros.';
    return;
  }
  const nivel = encontro.nivel ? ` · Nv. ${escapar(encontro.nivel)}` : '';
  const lugares = encontro.lugares.length ? ' · onde: ' + escapar(encontro.lugares.join(', ')) : '';
  const notas = encontro.notas.length ? '<br>' + escapar(encontro.notas.join(' / ')) : '';
  res.className = 'res';
  res.innerHTML = `<span class="spr big" style="${estiloSprite(encontro.indiceSprite, 2)}" role="img" aria-label="${escapar(encontro.nome)}"></span>
    <h3>${escapar(encontro.nome)}</h3>
    <div class="meta"><span class="types">${etiquetasTipos(encontro.tipos)}</span> ${formatarChance(encontro.probabilidade)} de chance · ${encontro.metodos.map(m => METODOS_CURTOS[m]).join(', ')}${nivel}${lugares}${notas}</div>
    <button class="again" id="again">Já tenho, girar de novo</button>`;
  $('#again').onclick = girar;
}

function mostrarErro(mensagem) {
  const res = $('#res');
  res.className = 'res empty';
  res.textContent = mensagem;
}

function parametrosDaConsulta() {
  return new URLSearchParams({ versao: filtros.versao, clima: filtros.clima, lugar: filtros.lugar, metodos: filtros.metodos.join(','), modo: filtros.modo });
}

function corpoDoSorteio() {
  return JSON.stringify({ versao: filtros.versao, clima: filtros.clima, lugar: filtros.lugar, metodos: filtros.metodos, modo: filtros.modo });
}

function aplicarLista(lista) {
  encontros = lista.encontros;
  climasConsiderados = lista.climas;
  metodosEfetivos = lista.metodos;
  marcar($('#meth'), 'me', metodosEfetivos);
}

async function atualizar() {
  const consulta = ++ultimaConsulta;
  especieSorteada = null;
  salvarFiltros();
  $('#go').disabled = true;

  try {
    const lista = await chamarApi(`${caminhoArea()}/encontros?${parametrosDaConsulta()}`);
    if (consulta !== ultimaConsulta) return;
    falhaNaConsulta = false;
    aplicarLista(lista);
    $('#go').textContent = 'Girar';
    $('#go').disabled = !encontros.length;
    mostrarResultado(null);
  } catch (erro) {
    if (consulta !== ultimaConsulta) return;
    falhaNaConsulta = true;
    encontros = [];
    $('#go').textContent = 'Girar';
    mostrarErro('Não foi possível carregar os encontros. Tente de novo em instantes.');
  }

  $('#hub').textContent = encontros.length;
  renderizarLista();
  desenhar();
}

function definirGirando(valor) {
  girando = valor;
  $('#go').disabled = valor || !encontros.length;
  $('#area').disabled = valor;
  $('#dlc').disabled = valor;
}

function animarAte(indice) {
  let inicioFatia = 0;
  for (let i = 0; i < indice; i++) inicioFatia += encontros[i].probabilidade * TAU;
  const fatia = encontros[indice].probabilidade * TAU;
  const alvo = inicioFatia + fatia * (0.5 + (Math.random() - 0.5) * 0.7);

  const de = rotacao;
  const para = de + TAU * VOLTAS + (((-alvo - de) % TAU) + TAU) % TAU;
  const semAnimacao = matchMedia('(prefers-reduced-motion: reduce)').matches;
  const duracao = semAnimacao ? 0 : DURACAO_GIRO_MS;
  const comeco = performance.now();

  return new Promise(resolver => {
    const passo = agora => {
      const progresso = duracao ? Math.min(1, (agora - comeco) / duracao) : 1;
      rotacao = de + (para - de) * (1 - Math.pow(1 - progresso, 4));
      desenhar();
      if (progresso < 1) {
        requestAnimationFrame(passo);
      } else {
        rotacao = para % TAU;
        resolver();
      }
    };
    requestAnimationFrame(passo);
  });
}

async function girar() {
  if (girando || !encontros.length) return;
  definirGirando(true);

  let sorteio;
  try {
    sorteio = await chamarApi(`${caminhoArea()}/sorteios`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: corpoDoSorteio()
    });
  } catch (erro) {
    definirGirando(false);
    mostrarErro('Não foi possível girar agora. Tente de novo em instantes.');
    return;
  }

  aplicarLista(sorteio);
  $('#hub').textContent = encontros.length;
  const encontro = encontros[sorteio.indice];

  await animarAte(sorteio.indice);

  especieSorteada = encontro.especie;
  definirGirando(false);
  $('#go').textContent = 'Girar de novo';
  mostrarResultado(encontro);
  renderizarLista();
}

function carregarFolha(id, caminho) {
  if (folhasPorJogo[id]) return;
  const imagem = new Image();
  imagem.onload = () => { if (jogo?.id === id) desenhar(); };
  imagem.src = caminho;
  folhasPorJogo[id] = imagem;
}

async function trocarJogo(id) {
  if (girando) return;
  const troca = ++ultimaTroca;
  const escolhido = jogos.find(j => j.id === id);
  $('#go').disabled = true;
  $('#go').textContent = 'Carregando…';

  try {
    areasPorJogo[id] ||= await chamarApi(`/${id}/areas`);
  } catch (erro) {
    if (troca === ultimaTroca) $('#go').textContent = 'Erro ao carregar os dados';
    return;
  }
  if (troca !== ultimaTroca) return;

  jogo = escolhido;
  areas = areasPorJogo[id];
  filtros = carregarFiltros();
  rotacao = 0;
  carregarFolha(id, imagemDaFolha());

  renderizarJogo();
  renderizarControles();
  atualizar();
}

function aoClicar(grupo, acao) {
  grupo.addEventListener('click', evento => {
    const botao = evento.target.closest('button');
    if (!botao || girando || !jogo) return;
    acao(botao);
  });
}

aoClicar($('#jogo'), botao => { if (botao.dataset.g !== jogo.id) trocarJogo(botao.dataset.g); });
aoClicar($('#ver'), botao => { filtros.versao = botao.dataset.v; renderizarControles(); atualizar(); });
aoClicar($('#pl'), botao => { filtros.lugar = botao.dataset.p; marcar($('#pl'), 'p', filtros.lugar); atualizar(); });
aoClicar($('#wx'), botao => { filtros.clima = botao.dataset.w; marcar($('#wx'), 'w', filtros.clima); atualizar(); });
aoClicar($('#meth'), botao => {
  const metodo = botao.dataset.me;
  const presentes = areaAtual().metodos[filtros.versao];
  const marcados = metodosEfetivos.includes(metodo)
    ? metodosEfetivos.filter(m => m !== metodo)
    : [...metodosEfetivos, metodo];
  if (!marcados.length) {
    $('#meth-hint').textContent = 'Deixe pelo menos um tipo de encontro marcado.';
    return;
  }
  $('#meth-hint').textContent = textosJogo().dicaMetodos;
  filtros.metodos = [...filtros.metodos.filter(m => !presentes.includes(m)), ...marcados];
  atualizar();
});
aoClicar($('#mode'), botao => { filtros.modo = botao.dataset.m; renderizarControles(); atualizar(); });
$('#dlc').addEventListener('change', evento => { filtros.dlc = evento.target.checked; filtros.clima = 'any'; filtros.lugar = 'any'; renderizarAreas(); renderizarControles(); atualizar(); });
$('#area').addEventListener('change', evento => { filtros.area = evento.target.value; filtros.clima = 'any'; filtros.lugar = 'any'; renderizarControles(); atualizar(); });
$('#go').addEventListener('click', girar);

new ResizeObserver(desenhar).observe(canvas);

async function iniciar() {
  try {
    jogos = await chamarApi('');
  } catch (erro) {
    $('#go').textContent = 'Erro ao carregar os dados';
    return;
  }

  let id = jogos[0].id;
  try {
    const salvo = localStorage.getItem(CHAVE_JOGO);
    if (jogos.some(j => j.id === salvo)) id = salvo;
  } catch (e) {}
  trocarJogo(id);
}

iniciar();
