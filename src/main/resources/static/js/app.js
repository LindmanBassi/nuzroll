import { IDIOMAS, TEXTOS, traduzirPagina } from './i18n.js?v=1';

const API = 'api/jogos';
const VERSAO_IMAGENS = 4;
const CHAVE_JOGO = 'nuzroll-jogo';
const CHAVE_IDIOMA = 'nuzroll-idioma';
const MODOS = ['simple', 'weighted'];
const TAU = Math.PI * 2;
const VOLTAS = 5;
const DURACAO_GIRO_MS = 4200;

const CONFIG_JOGOS = {
  swsh: { areaInicial: 'route-1', escalaSprite: 1 },
  sv: { areaInicial: 'south-province-area-one', escalaSprite: 0.8 }
};

const NOMES_VERSOES = { sword: 'Sword', shield: 'Shield', scarlet: 'Scarlet', violet: 'Violet' };
const CONDICOES_NO_JOGO = { normal: 'Normal / Clear', overcast: 'Overcast', rain: 'Raining', thunder: 'Thunderstorm', sun: 'Intense Sun', snow: 'Snowing', blizzard: 'Snowstorm', sand: 'Sandstorm', fog: 'Heavy Fog', morning: 'Morning', day: 'Day', evening: 'Evening', night: 'Night' };
const CORES_TIPOS = { Normal: '#8f918f', Fire: '#e62829', Water: '#2980ef', Grass: '#3fa129', Electric: '#e0ad00', Ice: '#2fb8dc', Fighting: '#ff8000', Poison: '#9141cb', Ground: '#915121', Flying: '#6aa4dc', Psychic: '#ef4179', Bug: '#91a119', Rock: '#a39c74', Ghost: '#704170', Dragon: '#5060e1', Dark: '#624d4e', Steel: '#5a98ad', Fairy: '#e05fe0' };

const $ = seletor => document.querySelector(seletor);
const escapar = texto => String(texto).replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

let idioma = idiomaInicial();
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
let jogoPedido = null;

const t = () => TEXTOS[idioma];
const textosJogo = () => t().jogos[jogo.id];
const configJogo = () => CONFIG_JOGOS[jogo.id];
const textosCondicao = () => t().condicao[jogo.tipoCondicao];
const chaveFiltros = () => `nuzroll-filtros-${jogo.id}`;

function idiomaInicial() {
  try {
    const salvo = localStorage.getItem(CHAVE_IDIOMA);
    if (IDIOMAS.includes(salvo)) return salvo;
  } catch (e) {}
  const idiomasDoNavegador = navigator.languages?.length ? navigator.languages : [navigator.language || ''];
  return idiomasDoNavegador.some(codigo => /^pt\b/i.test(codigo)) ? 'pt' : 'en';
}

function carregarFiltros() {
  const carregados = { versao: jogo.versoes[0], area: configJogo().areaInicial, dlc: false, clima: 'any', lugar: 'any', metodos: [...jogo.metodosPadrao], modo: 'weighted' };
  try {
    const salvos = JSON.parse(localStorage.getItem(chaveFiltros()) || '{}');
    if (jogo.versoes.includes(salvos.versao)) carregados.versao = salvos.versao;
    if (MODOS.includes(salvos.modo)) carregados.modo = salvos.modo;
    if (typeof salvos.area === 'string') carregados.area = salvos.area;
    if (typeof salvos.dlc === 'boolean') carregados.dlc = salvos.dlc;
    if (typeof salvos.clima === 'string') carregados.clima = salvos.clima;
    if (typeof salvos.lugar === 'string') carregados.lugar = salvos.lugar;
    if (Array.isArray(salvos.metodos) && salvos.metodos.length) carregados.metodos = salvos.metodos.filter(m => m in TEXTOS.pt.metodos);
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
  const folha = jogo.folhaSprites, fator = configJogo().escalaSprite * escala;
  const largura = folha.largura * fator, altura = folha.altura * fator;
  return `width:${largura}px;height:${altura}px;background-image:url(${imagemDaFolha()});`
    + `background-size:${folha.colunas * largura}px ${folha.linhas * altura}px;`
    + `background-position:-${(indice % folha.colunas) * largura}px -${Math.floor(indice / folha.colunas) * altura}px`;
}

const etiquetasTipos = tipos => tipos.map(tipo => `<span class="t" style="background:${CORES_TIPOS[tipo]}">${t().tipos[tipo]}</span>`).join('');

const formatarChance = p => (p * 100 >= 10 ? (p * 100).toFixed(0) : p * 100 >= 1 ? (p * 100).toFixed(1) : (p * 100).toFixed(2)).replace('.', t().separadorDecimal) + '%';

function marcar(grupo, atributo, valor) {
  grupo.querySelectorAll('button').forEach(b => b.setAttribute('aria-pressed', Array.isArray(valor) ? valor.includes(b.dataset[atributo]) : b.dataset[atributo] === valor));
}

function renderizarJogo() {
  document.title = `${t().titulo} · ${textosJogo().titulo}`;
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
  $('#sub').textContent = `Pokémon ${textosJogo().titulo} · ${temDlc && filtros.dlc ? t().jogoBaseEDlcs : t().jogoBase}`;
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

  if (!area.lugares.some(lugar => lugar.id === filtros.lugar)) filtros.lugar = 'any';
  $('#pl-box').hidden = area.lugares.length < 2;
  $('#pl').innerHTML = [{ id: 'any', nome: t().qualquerLugar }, ...area.lugares]
    .map(lugar => `<button data-p="${escapar(lugar.id)}">${escapar(lugar.nome)}</button>`)
    .join('');
  marcar($('#pl'), 'p', filtros.lugar);

  $('#wx-box').hidden = !area.condicaoImporta;
  if (filtros.clima !== 'any' && (!area.climas.includes(filtros.clima) || !area.condicaoImporta)) filtros.clima = 'any';
  $('#wx').innerHTML = ['any', ...area.climas]
    .map(c => `<button data-w="${c}" title="${c === 'any' ? textosCondicao().todos : CONDICOES_NO_JOGO[c]}">${c === 'any' ? t().qualquer : t().condicoes[c]}</button>`)
    .join('');
  marcar($('#wx'), 'w', filtros.clima);

  $('#meth').innerHTML = area.metodos[filtros.versao].map(m => `<button data-me="${m}">${t().metodos[m]}</button>`).join('');
  marcar($('#meth'), 'me', filtros.metodos);

  marcar($('#mode'), 'm', filtros.modo);
  $('#mode-hint').textContent = filtros.modo === 'simple' ? t().dicaSimples : t().dicaPonderado;
}

function descreverOnde(encontro) {
  const partes = [];
  if (encontro.nivel) partes.push(`${t().nivel} ${encontro.nivel}`);
  if (encontro.notas.length) partes.push(encontro.notas.join(' / '));
  partes.push(encontro.metodos.map(m => t().metodosCurtos[m]).join(' · '));
  const variasCondicoes = areaAtual().condicaoImporta && climasConsiderados.length > 1 && encontro.climas.length < climasConsiderados.length;
  if (variasCondicoes) partes.push(encontro.climas.map(c => t().condicoes[c]).join(', '));
  return escapar(partes.join(' · '));
}

function renderizarLista() {
  const area = areaAtual();
  const textoCondicao = climasConsiderados.length > 1 ? textosCondicao().qualquer : (t().condicoes[climasConsiderados[0]] || '').toLowerCase();
  const lugar = area.lugares.find(l => l.id === filtros.lugar);

  $('#list-h').textContent = t().encontrosEm(area.nome);
  if (falhaNaConsulta) {
    $('#list-sub').textContent = t().falhaLista;
  } else {
    $('#list-sub').textContent = encontros.length
      ? `${encontros.length} Pokémon · Pokémon ${NOMES_VERSOES[filtros.versao]} · ${lugar ? lugar.nome.toLowerCase() + ' · ' : ''}${area.condicaoImporta ? textoCondicao + ' · ' : ''}${filtros.modo === 'simple' ? t().chancesIguais : t().chancePonderada}`
      : t().semEncontrosLista;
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
    res.textContent = encontros.length ? t().girePara : t().semEncontros;
    return;
  }
  const nivel = encontro.nivel ? ` · ${t().nivel} ${escapar(encontro.nivel)}` : '';
  const lugares = encontro.lugares.length ? ` · ${t().onde}: ` + escapar(encontro.lugares.join(', ')) : '';
  const notas = encontro.notas.length ? '<br>' + escapar(encontro.notas.join(' / ')) : '';
  res.className = 'res';
  res.innerHTML = `<span class="spr big" style="${estiloSprite(encontro.indiceSprite, 2)}" role="img" aria-label="${escapar(encontro.nome)}"></span>
    <h3>${escapar(encontro.nome)}</h3>
    <div class="meta"><span class="types">${etiquetasTipos(encontro.tipos)}</span> ${t().deChance(formatarChance(encontro.probabilidade))} · ${encontro.metodos.map(m => t().metodosCurtos[m]).join(', ')}${nivel}${lugares}${notas}</div>
    <button class="again" id="again">${t().jaTenho}</button>`;
  $('#again').onclick = girar;
}

function mostrarErro(mensagem) {
  const res = $('#res');
  res.className = 'res empty';
  res.textContent = mensagem;
}

function parametrosDaConsulta() {
  return new URLSearchParams({ versao: filtros.versao, clima: filtros.clima, lugar: filtros.lugar, metodos: filtros.metodos.join(','), modo: filtros.modo, idioma });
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
    $('#go').textContent = t().girar;
    $('#go').disabled = !encontros.length;
    mostrarResultado(null);
  } catch (erro) {
    if (consulta !== ultimaConsulta) return;
    falhaNaConsulta = true;
    encontros = [];
    $('#go').textContent = t().girar;
    mostrarErro(t().falhaEncontros);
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
    sorteio = await chamarApi(`${caminhoArea()}/sorteios?idioma=${idioma}`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: corpoDoSorteio()
    });
  } catch (erro) {
    definirGirando(false);
    mostrarErro(t().falhaGiro);
    return;
  }

  aplicarLista(sorteio);
  $('#hub').textContent = encontros.length;
  const encontro = encontros[sorteio.indice];

  await animarAte(sorteio.indice);

  especieSorteada = encontro.especie;
  definirGirando(false);
  $('#go').textContent = t().girarDeNovo;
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
  jogoPedido = id;
  $('#go').disabled = true;
  $('#go').textContent = t().carregando;
  const chaveAreas = `${id}:${idioma}`;

  try {
    areasPorJogo[chaveAreas] ||= await chamarApi(`/${id}/areas?idioma=${idioma}`);
  } catch (erro) {
    if (troca === ultimaTroca) $('#go').textContent = t().erroDados;
    return;
  }
  if (troca !== ultimaTroca) return;

  jogo = escolhido;
  areas = areasPorJogo[chaveAreas];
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
    $('#meth-hint').textContent = t().umMetodo;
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
$('#idioma').addEventListener('click', evento => {
  const botao = evento.target.closest('button');
  if (botao && !girando) trocarIdioma(botao.dataset.l);
});

function aplicarIdioma() {
  traduzirPagina(idioma);
  marcar($('#idioma'), 'l', idioma);
}

function trocarIdioma(novo) {
  if (novo === idioma || !IDIOMAS.includes(novo)) return;
  idioma = novo;
  try {
    localStorage.setItem(CHAVE_IDIOMA, idioma);
  } catch (e) {}
  aplicarIdioma();
  if (jogoPedido) trocarJogo(jogoPedido);
}

new ResizeObserver(desenhar).observe(canvas);

async function iniciar() {
  aplicarIdioma();
  try {
    jogos = await chamarApi('');
  } catch (erro) {
    $('#go').textContent = t().erroDados;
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
