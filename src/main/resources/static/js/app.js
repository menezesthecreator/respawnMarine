/* Interface do Respawn Marine (HTML + JS puro, sem build). */
(() => {
  'use strict';

  // ---------- utilitários ----------
  const $ = (seletor, raiz = document) => raiz.querySelector(seletor);
  const $$ = (seletor, raiz = document) => [...raiz.querySelectorAll(seletor)];
  const esc = (v) => String(v ?? '').replace(/[&<>"']/g, c =>
    ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

  const STATUS_ACAO = {
    ABERTA: ['Aberta', 'azul'], GRUPO_MINIMO_ATINGIDO: ['Grupo mínimo atingido', 'verde'],
    CONCLUIDA: ['Concluída', 'cinza'], CANCELADA: ['Cancelada', 'vermelho'],
  };
  const STATUS_VALIDACAO = {
    PENDENTE_MANUAL: ['Em análise', 'amarelo'], APROVADA: ['Aprovada', 'verde'], REJEITADA: ['Rejeitada', 'vermelho'],
  };
  const STATUS_SOLICITACAO = {
    EM_TRANSFERENCIA: ['Buscando novo responsável', 'amarelo'], EM_VOTACAO: ['Em votação', 'azul'],
    ACAO_MANTIDA: ['Ação mantida', 'verde'], ACAO_CANCELADA: ['Ação cancelada', 'vermelho'],
  };
  // Mesmos limites do enum Nivel do backend (apenas para a barra de progresso).
  const NIVEIS = [['Iniciante', 0], ['Voluntário', 5], ['Guardião da Praia', 25], ['Protetor do Mar', 75], ['Lenda do Oceano', 150]];

  const badge = (mapa, chave) => {
    const [texto, cor] = mapa[chave] || [chave, 'cinza'];
    return `<span class="badge ${cor}">${esc(texto)}</span>`;
  };
  const fmtData = (iso) => new Date(iso + 'T00:00:00').toLocaleDateString('pt-BR');
  const fmtHora = (h) => String(h).slice(0, 5);
  const fmtDataHora = (iso) => new Date(iso).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' });
  const hojeISO = () => {
    const d = new Date(), p = (n) => String(n).padStart(2, '0');
    return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())}`;
  };

  let user = null;
  let timerToast = null;

  function toast(msg, tipo = 'ok') {
    const el = $('#toast');
    el.textContent = msg;
    el.className = 'toast' + (tipo === 'erro' ? ' erro' : '');
    el.hidden = false;
    clearTimeout(timerToast);
    timerToast = setTimeout(() => { el.hidden = true; }, 4500);
  }

  function abrirModal(html) {
    $('#modal-corpo').innerHTML = html;
    $('#modal').hidden = false;
  }
  function fecharModal() { $('#modal').hidden = true; $('#modal-corpo').innerHTML = ''; }
  $('#modal').addEventListener('click', (e) => { if (e.target.id === 'modal' || e.target.classList.contains('modal-fechar')) fecharModal(); });
  document.addEventListener('keydown', (e) => { if (e.key === 'Escape') fecharModal(); });

  /** Executa uma operação tratando erros de forma amigável. Devolve undefined se falhar. */
  async function seguro(fn) {
    try { return await fn(); }
    catch (e) {
      if (e.status === 401 && user) { sair(); toast('Sessão expirada. Entre novamente.', 'erro'); return undefined; }
      toast(e.message || 'Algo deu errado', 'erro');
      return undefined;
    }
  }

  async function mostrarImagem(caminho) {
    abrirModal('<p class="vazio">Carregando imagem…</p>');
    try { abrirModal(`<img src="${await Api.urlImagem(caminho)}" alt="Foto">`); }
    catch (e) { fecharModal(); toast(e.message, 'erro'); }
  }

  // ---------- autenticação (Tela 1) ----------
  $$('.aba').forEach(btn => btn.addEventListener('click', () => {
    $$('.aba').forEach(b => b.classList.toggle('ativa', b === btn));
    $('#form-login').hidden = btn.dataset.aba !== 'login';
    $('#form-cadastro').hidden = btn.dataset.aba !== 'cadastro';
  }));

  async function entrarComCredenciais(email, senha) {
    Api.definir(email, senha);
    try {
      user = await Api.get('/api/usuarios/me');
      Api.salvar();
      mostrarApp();
    } catch (e) {
      Api.limpar();
      user = null;
      toast(e.status === 401 ? 'E-mail ou senha inválidos' : e.message, 'erro');
    }
  }

  $('#form-login').addEventListener('submit', (e) => {
    e.preventDefault();
    entrarComCredenciais($('#login-email').value.trim().toLowerCase(), $('#login-senha').value);
  });

  $('#form-cadastro').addEventListener('submit', async (e) => {
    e.preventDefault();
    const nome = $('#cad-nome').value.trim();
    const email = $('#cad-email').value.trim().toLowerCase();
    const senha = $('#cad-senha').value;
    const criado = await seguro(() => Api.post('/api/usuarios', { json: { nome, email, senha } }));
    if (criado) { toast('Conta criada! Entrando…'); entrarComCredenciais(email, senha); }
  });

  function mostrarApp() {
    $('#tela-auth').hidden = true;
    $('#app').hidden = false;
    ir('acoes');
  }

  function sair() {
    Api.limpar();
    user = null;
    $('#app').hidden = true;
    $('#tela-auth').hidden = false;
    $('#form-login').reset();
  }
  $('#btn-sair').addEventListener('click', sair);

  // ---------- navegação ----------
  const VIEWS = {};
  $$('#nav button').forEach(b => b.addEventListener('click', () => ir(b.dataset.view)));

  async function ir(view, arg) {
    $$('#nav button').forEach(b => b.classList.toggle('ativa', b.dataset.view === view));
    const c = $('#conteudo');
    c.innerHTML = '<p class="vazio">Carregando…</p>';
    window.scrollTo(0, 0);
    await seguro(() => VIEWS[view](c, arg));
    atualizarContadores();
  }

  async function atualizarContadores() {
    const mostrar = (id, n) => { const el = $(id); el.textContent = n; el.hidden = !n; };
    try { mostrar('#cont-ofertas', (await Api.get('/api/transferencias/pendentes')).length); } catch (e) { /* ignora */ }
    try { mostrar('#cont-analises', (await Api.get('/api/confirmacoes/pendentes')).length); } catch (e) { /* ignora */ }
  }

  // ---------- Ações: lista e criação (Telas 2, 3) ----------
  function cardAcao(a) {
    return `<article class="card acao" data-id="${a.id}">
      <div class="meta">${badge(STATUS_ACAO, a.status)}</div>
      <h3>${esc(a.local)}</h3>
      <div class="meta"><span>📅 ${fmtData(a.data)}</span><span>🕗 ${fmtHora(a.horario)}</span>
        <span>👥 ${a.quantidadeParticipantes} / mín. ${a.grupoMinimo}</span></div>
    </article>`;
  }
  function ligarCards(c) { $$('.acao', c).forEach(el => el.addEventListener('click', () => ir('acao', el.dataset.id))); }

  VIEWS.acoes = async (c) => {
    const lista = await Api.get('/api/acoes');
    c.innerHTML = `
      <div class="titulo"><div><h2>Ações abertas</h2><p class="sub-titulo">Escolha uma ação para participar ou crie a sua.</p></div>
        <button class="btn" id="btn-nova" type="button">+ Nova ação</button></div>
      <form id="form-nova" class="card form" hidden>
        <h3>Propor ação de limpeza</h3>
        <div class="linha">
          <label>Local (praia)<input id="n-local" required placeholder="Ex.: Praia de Boa Viagem"></label>
          <label>Data<input id="n-data" type="date" required min="${hojeISO()}"></label>
          <label>Horário<input id="n-hora" type="time" required value="08:00"></label>
        </div>
        <p class="aviso">Você será o responsável e já conta como participante. O grupo mínimo é de 2 pessoas.</p>
        <div><button class="btn" type="submit">Criar ação</button></div>
      </form>
      <div class="grid">${lista.map(cardAcao).join('') || '<p class="vazio">Nenhuma ação aberta no momento. Crie a primeira!</p>'}</div>`;
    ligarCards(c);
    $('#btn-nova').onclick = () => { const f = $('#form-nova'); f.hidden = !f.hidden; };
    $('#form-nova').onsubmit = async (e) => {
      e.preventDefault();
      const nova = await seguro(() => Api.post('/api/acoes', { json: {
        local: $('#n-local').value.trim(), data: $('#n-data').value, horario: $('#n-hora').value + ':00' } }));
      if (nova) { toast('Ação criada!'); ir('acao', nova.id); }
    };
  };

  VIEWS.minhas = async (c) => {
    const lista = await Api.get('/api/acoes/minhas');
    c.innerHTML = `<div class="titulo"><div><h2>Minhas ações</h2>
      <p class="sub-titulo">Ações em que você participa, inclusive as concluídas.</p></div></div>
      <div class="grid">${lista.map(cardAcao).join('') || '<p class="vazio">Você ainda não participa de nenhuma ação.</p>'}</div>`;
    ligarCards(c);
  };

  // ---------- Detalhes da ação (Telas 4, 5, 6, 7) ----------
  VIEWS.acao = async (c, id) => {
    const a = await Api.get(`/api/acoes/${id}`);
    const sou = a.participantes.some(p => p.usuarioId === user.id);
    const resp = a.responsavelAtualId === user.id;
    const aberta = a.status === 'ABERTA' || a.status === 'GRUPO_MINIMO_ATINGIDO';
    const canc = sou ? await Api.get(`/api/acoes/${id}/cancelamento`) : null;
    const tentativas = sou && a.status === 'CONCLUIDA' ? await Api.get(`/api/acoes/${id}/confirmacoes/minhas`) : [];
    const outros = a.participantes.filter(p => p.usuarioId !== user.id);

    let html = `<p><button class="btn contorno" id="voltar" type="button">← Voltar</button></p>
      <div class="card">
        <div class="meta">${badge(STATUS_ACAO, a.status)}</div>
        <h2>${esc(a.local)}</h2>
        <div class="meta"><span>📅 ${fmtData(a.data)}</span><span>🕗 ${fmtHora(a.horario)}</span>
          <span>👥 ${a.quantidadeParticipantes} participante(s), mínimo ${a.grupoMinimo}</span></div>
        <div class="chips">${a.participantes.map(p => `<span class="chip ${p.usuarioId === a.responsavelAtualId ? 'resp' : ''}">
          ${p.usuarioId === a.responsavelAtualId ? '⭐ ' : ''}${esc(p.nome)}${p.usuarioId === user.id ? ' (você)' : ''}</span>`).join('')}</div>
        <p class="sub-titulo">⭐ = responsável pela ação</p>`;

    // participação
    if (!sou && aberta) html += `<div class="acoes-linha"><button class="btn verde" id="b-entrar" type="button">Quero participar</button></div>`;
    if (sou && !resp && aberta) html += `<div class="acoes-linha"><button class="btn contorno" id="b-sair" type="button">Sair da ação</button></div>`;
    if (resp && a.status === 'GRUPO_MINIMO_ATINGIDO') {
      const liberada = a.data <= hojeISO();
      html += `<div class="acoes-linha"><button class="btn verde" id="b-concluir" type="button" ${liberada ? '' : 'disabled'}>Concluir ação</button></div>
        ${liberada ? '' : `<p class="aviso">A conclusão fica disponível a partir de ${fmtData(a.data)}.</p>`}`;
    }
    if (resp && a.status === 'ABERTA') html += `<p class="aviso">Falta ${Math.max(0, a.grupoMinimo - a.quantidadeParticipantes)} pessoa(s) para o grupo mínimo.</p>`;
    html += '</div>';

    // responsabilidade (Tela 5)
    if (resp && aberta) {
      html += `<div class="card"><h3>Responsabilidade pela ação</h3>
        ${outros.length ? `<div class="linha"><label>Transferir para<select id="s-transf">
            ${outros.map(p => `<option value="${p.usuarioId}">${esc(p.nome)}</option>`).join('')}</select></label>
          <button class="btn" id="b-transf" type="button">Oferecer responsabilidade</button></div>`
          : '<p class="sub-titulo">Ninguém além de você participa, então não há para quem transferir.</p>'}
        <div class="secao"><label>Motivo para cancelar a ação<textarea id="t-motivo" placeholder="Explique ao grupo por que não será possível realizar a ação"></textarea></label>
        <div class="acoes-linha"><button class="btn vermelho" id="b-cancelar" type="button">Solicitar cancelamento</button></div>
        <p class="sub-titulo">Até 3 participantes: oferecemos a transferência primeiro. Acima disso: votação do grupo.</p></div></div>`;
    }
    if (canc) {
      html += `<div class="card"><h3>Solicitação de cancelamento ${badge(STATUS_SOLICITACAO, canc.status)}</h3>
        <p>Motivo: ${esc(canc.motivo)}</p>`;
      if (canc.status === 'EM_VOTACAO') {
        html += `<p>Votos: <b>${canc.votosManter}</b> manter · <b>${canc.votosCancelar}</b> cancelar (de ${canc.totalParticipantes} participantes)</p>`;
        if (!canc.jaVotei) html += `<div class="acoes-linha"><button class="btn verde" data-voto="MANTER" type="button">Manter a ação</button>
          <button class="btn vermelho" data-voto="CANCELAR" type="button">Cancelar a ação</button></div>`;
        else html += '<p class="aviso">Seu voto já foi registrado.</p>';
        if (resp) html += `<div class="acoes-linha"><button class="btn contorno" id="b-apurar" type="button">Encerrar votação agora</button></div>`;
      } else if (canc.status === 'EM_TRANSFERENCIA') {
        html += '<p class="aviso">Aguardando alguém assumir a responsabilidade. Se todos recusarem, a ação é cancelada.</p>';
      }
      html += '</div>';
    }

    // confirmação com foto privada (Tela 6)
    if (sou && a.status === 'CONCLUIDA') {
      const aprovada = tentativas.some(t => t.status === 'APROVADA');
      const pendente = tentativas.some(t => t.status === 'PENDENTE_MANUAL');
      html += `<div class="card"><h3>Confirmar minha participação</h3>
        <p class="sub-titulo">Envie uma foto privada (JPEG ou PNG, até 5 MB). Ela não aparece na timeline. Cada participação aprovada vale 5 estrelas.</p>
        ${tentativas.map(t => `<div class="item"><span>Tentativa ${t.tentativa} · ${fmtDataHora(t.dataEnvio)}</span>
          <span>${badge(STATUS_VALIDACAO, t.status)} ${t.motivoRejeicao ? esc(t.motivoRejeicao) : ''}</span></div>`).join('')}`;
      if (aprovada) html += '<p class="aviso">Participação aprovada! As estrelas já foram para o seu perfil.</p>';
      else if (pendente) html += '<p class="aviso">Sua foto está em análise manual. Aguarde.</p>';
      else if (tentativas.length >= 3) html += '<p class="aviso">Você usou as 3 tentativas.</p>';
      else html += `<div class="linha"><label>Foto<input id="f-conf" type="file" accept="image/jpeg,image/png"></label>
          <button class="btn" id="b-conf" type="button">Enviar (${3 - tentativas.length} tentativa(s) restante(s))</button></div>`;
      html += '</div>';
    }

    // publicação na timeline (Tela 7)
    if (sou && a.status !== 'CANCELADA') {
      html += `<div class="card"><h3>Publicar na timeline</h3>
        <p class="sub-titulo">Opcional: compartilhe 1 foto ou um álbum de até 5 fotos desta ação.</p>
        <label>Legenda (opcional)<textarea id="p-legenda"></textarea></label>
        <div class="linha"><label>Fotos<input id="p-fotos" type="file" accept="image/jpeg,image/png" multiple></label>
        <button class="btn" id="b-publicar" type="button">Publicar</button></div></div>`;
    }
    c.innerHTML = html;

    // ---- eventos ----
    const recarregar = () => ir('acao', id);
    const acao = (el, fn, msg) => { if (el) el.onclick = async () => { const r = await seguro(fn); if (r !== undefined) { toast(msg); recarregar(); } }; };
    $('#voltar').onclick = () => ir(sou ? 'minhas' : 'acoes');
    acao($('#b-entrar'), () => Api.post(`/api/acoes/${id}/interesse`), 'Você entrou na ação!');
    acao($('#b-sair'), () => Api.del(`/api/acoes/${id}/interesse`), 'Você saiu da ação.');
    acao($('#b-concluir'), () => Api.post(`/api/acoes/${id}/concluir`), 'Ação concluída! Agora os participantes podem enviar a foto de confirmação.');
    acao($('#b-transf'), () => Api.post(`/api/acoes/${id}/transferencias`, { json: { novoResponsavelId: Number($('#s-transf').value) } }), 'Oferta enviada ao participante.');
    acao($('#b-cancelar'), () => {
      const motivo = $('#t-motivo').value.trim();
      if (!motivo) throw new Error('Informe o motivo do cancelamento');
      return Api.post(`/api/acoes/${id}/cancelamento`, { json: { motivo } });
    }, 'Solicitação registrada.');
    acao($('#b-apurar'), () => Api.post(`/api/cancelamentos/${canc.id}/apurar`), 'Votação encerrada.');
    $$('[data-voto]', c).forEach(b => { b.onclick = async () => {
      const r = await seguro(() => Api.post(`/api/cancelamentos/${canc.id}/votos`, { json: { decisao: b.dataset.voto } }));
      if (r) { toast('Voto registrado.'); recarregar(); }
    }; });
    acao($('#b-conf'), () => {
      const f = $('#f-conf').files[0];
      if (!f) throw new Error('Escolha uma foto');
      const form = new FormData(); form.append('foto', f);
      return Api.post(`/api/acoes/${id}/confirmacoes`, { form });
    }, 'Foto enviada.');
    acao($('#b-publicar'), () => {
      const fotos = [...$('#p-fotos').files];
      if (!fotos.length) throw new Error('Escolha ao menos uma foto');
      if (fotos.length > 5) throw new Error('O álbum pode ter no máximo 5 fotos');
      const form = new FormData();
      fotos.forEach(f => form.append('fotos', f));
      form.append('legenda', $('#p-legenda').value);
      return Api.post(`/api/acoes/${id}/publicacoes`, { form });
    }, 'Publicado na timeline!');
  };

  // ---------- Ofertas de responsabilidade (Tela 5) ----------
  VIEWS.ofertas = async (c) => {
    const lista = await Api.get('/api/transferencias/pendentes');
    c.innerHTML = `<div class="titulo"><div><h2>Ofertas de responsabilidade</h2>
      <p class="sub-titulo">Alguém quer passar para você a responsabilidade por uma ação.</p></div></div>
      ${lista.map(t => `<div class="card"><h3>${esc(t.acaoLocal)}</h3>
        <p>${esc(t.responsavelAnteriorNome)} ofereceu a responsabilidade a você.</p>
        <div class="acoes-linha"><button class="btn verde" data-aceitar="${t.id}" type="button">Aceitar</button>
        <button class="btn contorno" data-recusar="${t.id}" type="button">Recusar</button>
        <button class="btn contorno" data-ver="${t.acaoId}" type="button">Ver ação</button></div></div>`).join('')
        || '<p class="vazio">Nenhuma oferta pendente.</p>'}`;
    const responder = (sel, caminho, msg) => $$(sel, c).forEach(b => { b.onclick = async () => {
      const r = await seguro(() => Api.post(`/api/transferencias/${b.dataset[caminho]}/${caminho === 'aceitar' ? 'aceitar' : 'recusar'}`));
      if (r) { toast(msg); ir('ofertas'); }
    }; });
    responder('[data-aceitar]', 'aceitar', 'Você agora é o responsável pela ação.');
    responder('[data-recusar]', 'recusar', 'Oferta recusada.');
    $$('[data-ver]', c).forEach(b => { b.onclick = () => ir('acao', b.dataset.ver); });
  };

  // ---------- Publicações: cartão, curtir, comentar, excluir (Telas 2 e 8) ----------
  function cartaoPost(p) {
    return `<article class="card post" data-post="${p.id}">
      <div class="cab"><b>${esc(p.autorNome)}</b><span class="sub-titulo">${fmtDataHora(p.dataPublicacao)}</span></div>
      ${p.legenda ? `<p>${esc(p.legenda)}</p>` : ''}
      <div class="fotos ${p.fotoIds.length === 1 ? 'um' : ''}">${p.fotoIds.map(f => `<img data-foto="${f}" alt="Foto da ação">`).join('')}</div>
      <div class="acoes-linha">
        <button class="btn ${p.curtiu ? '' : 'contorno'}" data-curtir="${p.id}" type="button" aria-pressed="${p.curtiu}">♥ ${p.curtidas}</button>
        <button class="btn contorno" data-ver="${p.acaoId}" type="button">Ver ação</button>
        ${p.podeExcluir ? `<button class="btn contorno" data-editar-post="${p.id}" data-legenda="${esc(p.legenda || '')}" type="button">Editar legenda</button>` : ''}
        ${p.podeExcluir ? `<button class="btn vermelho" data-excluir-post="${p.id}" type="button">Excluir publicação</button>` : ''}
      </div>
      <div class="secao comentarios">
        ${p.comentarios.map(cm => `<div class="item"><span><b>${esc(cm.autorNome)}</b> ${esc(cm.texto)}<br>
          <small class="sub-titulo">${fmtDataHora(cm.data)}</small></span>
          ${cm.podeEditar ? `<button class="btn contorno" data-editar-com="${cm.id}" data-texto-com="${esc(cm.texto)}" type="button">Editar</button>` : ''}
          ${cm.podeExcluir ? `<button class="btn contorno" data-excluir-com="${cm.id}" type="button">Excluir</button>` : ''}</div>`).join('')}
        <div class="linha novo-comentario"><input data-texto="${p.id}" maxlength="500" placeholder="Escreva um comentário" aria-label="Comentário">
          <button class="btn" data-comentar="${p.id}" type="button">Comentar</button></div>
      </div></article>`;
  }

  /** Liga os botões de um ou mais cartões. Ao curtir/comentar, só o cartão é redesenhado. */
  function ligarPosts(raiz) {
    const atualizar = (el, novo) => {
      const t = document.createElement('div');
      t.innerHTML = cartaoPost(novo);
      const card = t.firstElementChild;
      el.closest('article').replaceWith(card);
      ligarPosts(card);
    };
    $$('[data-ver]', raiz).forEach(b => { b.onclick = () => ir('acao', b.dataset.ver); });
    $$('img[data-foto]', raiz).forEach(img => {
      const caminho = `/api/publicacoes/fotos/${img.dataset.foto}`;
      Api.urlImagem(caminho).then(u => { img.src = u; img.onclick = () => mostrarImagem(caminho); }).catch(() => { img.alt = 'Imagem indisponível'; });
    });
    $$('[data-curtir]', raiz).forEach(b => { b.onclick = async () => {
      const novo = await seguro(() => Api.post(`/api/publicacoes/${b.dataset.curtir}/curtida`));
      if (novo) atualizar(b, novo);
    }; });
    $$('[data-comentar]', raiz).forEach(b => {
      const campo = $(`[data-texto="${b.dataset.comentar}"]`, b.closest('article'));
      const enviar = async () => {
        const texto = campo.value.trim();
        if (!texto) { toast('Escreva o comentário', 'erro'); return; }
        const novo = await seguro(() => Api.post(`/api/publicacoes/${b.dataset.comentar}/comentarios`, { json: { texto } }));
        if (novo) atualizar(b, novo);
      };
      b.onclick = enviar;
      campo.onkeydown = (e) => { if (e.key === 'Enter') { e.preventDefault(); enviar(); } };
    });
    $$('[data-editar-post]', raiz).forEach(b => { b.onclick = async () => {
      const nova = window.prompt('Nova legenda:', b.dataset.legenda);
      if (nova === null) return;
      const novo = await seguro(() => Api.patch(`/api/publicacoes/${b.dataset.editarPost}`, { json: { legenda: nova } }));
      if (novo) atualizar(b, novo);
    }; });
    $$('[data-editar-com]', raiz).forEach(b => { b.onclick = async () => {
      const novo_texto = window.prompt('Editar comentário:', b.dataset.textoCom);
      if (novo_texto === null) return;
      const novo = await seguro(() => Api.put(`/api/comentarios/${b.dataset.editarCom}`, { json: { texto: novo_texto } }));
      if (novo) atualizar(b, novo);
    }; });
    $$('[data-excluir-com]', raiz).forEach(b => { b.onclick = async () => {
      if (!window.confirm('Excluir este comentário?')) return;
      const novo = await seguro(() => Api.del(`/api/comentarios/${b.dataset.excluirCom}`));
      if (novo) atualizar(b, novo);
    }; });
    $$('[data-excluir-post]', raiz).forEach(b => { b.onclick = async () => {
      if (!window.confirm('Excluir esta publicação? As fotos, curtidas e comentários serão apagados.')) return;
      const ok = await seguro(async () => { await Api.del(`/api/publicacoes/${b.dataset.excluirPost}`); return true; });
      if (ok) { b.closest('article').remove(); toast('Publicação excluída.'); }
    }; });
  }

  VIEWS.timeline = async (c) => {
    const lista = await Api.get('/api/publicacoes');
    c.innerHTML = `<div class="titulo"><div><h2>Timeline</h2><p class="sub-titulo">Registros compartilhados pelos voluntários.</p></div></div>
      ${lista.map(cartaoPost).join('') || '<p class="vazio">Ainda não há publicações. Participe de uma ação e compartilhe!</p>'}`;
    ligarPosts(c);
  };

  // ---------- Análises manuais (moderador ou responsável) ----------
  VIEWS.analises = async (c) => {
    const lista = await Api.get('/api/confirmacoes/pendentes');
    c.innerHTML = `<div class="titulo"><div><h2>Análises pendentes</h2>
      <p class="sub-titulo">Fotos de confirmação que precisam de revisão manual. Você nunca analisa a sua própria foto.</p></div></div>
      ${lista.map(p => `<div class="card"><h3>${esc(p.participanteNome)} · ${esc(p.acaoLocal)}</h3>
        <p class="sub-titulo">Tentativa ${p.tentativa} · enviada em ${fmtDataHora(p.dataEnvio)}</p>
        <div class="acoes-linha"><button class="btn contorno" data-foto="${p.id}" type="button">Ver foto</button>
        <button class="btn verde" data-ok="${p.id}" type="button">Aprovar</button>
        <button class="btn vermelho" data-no="${p.id}" type="button">Rejeitar</button></div></div>`).join('')
        || '<p class="vazio">Nenhuma foto aguardando análise.</p>'}`;
    $$('[data-foto]', c).forEach(b => { b.onclick = () => mostrarImagem(`/api/confirmacoes/${b.dataset.foto}/foto`); });
    const revisar = (id, aprovar, motivo) => seguro(() => Api.post(`/api/confirmacoes/${id}/revisao`, { json: { aprovar, motivo } }));
    $$('[data-ok]', c).forEach(b => { b.onclick = async () => { if (await revisar(b.dataset.ok, true)) { toast('Participação aprovada.'); ir('analises'); } }; });
    $$('[data-no]', c).forEach(b => { b.onclick = async () => {
      const motivo = window.prompt('Motivo da rejeição:');
      if (!motivo || !motivo.trim()) return;
      if (await revisar(b.dataset.no, false, motivo)) { toast('Confirmação rejeitada.'); ir('analises'); }
    }; });
  };

  // ---------- Perfil (Tela 8) ----------
  VIEWS.perfil = async (c) => {
    const p = await Api.get('/api/usuarios/me');
    const minhas = await Api.get('/api/publicacoes/minhas');
    user = p;
    let idx = 0;
    NIVEIS.forEach(([, min], i) => { if (p.estrelas >= min) idx = i; });
    const prox = NIVEIS[idx + 1];
    const base = NIVEIS[idx][1];
    const pct = prox ? Math.min(100, Math.round(((p.estrelas - base) / (prox[1] - base)) * 100)) : 100;
    c.innerHTML = `<div class="card"><div class="perfil-topo">
        <div class="avatar">${esc(p.nome.charAt(0).toUpperCase())}</div>
        <div><h2>${esc(p.nome)}</h2><p class="sub-titulo">${esc(p.email)}${p.perfil === 'MODERADOR' ? ' · Moderador' : ''}</p></div></div>
      <div class="numeros">
        <div class="numero"><b>★ ${p.estrelas}</b><span>estrelas</span></div>
        <div class="numero"><b>${p.acoesValidadas}</b><span>ações validadas</span></div>
        <div class="numero"><b>${esc(p.nivel)}</b><span>nível atual</span></div></div>
      <div class="secao"><div class="barra"><div style="width:${pct}%"></div></div>
        <p class="sub-titulo">${prox ? `Faltam ${prox[1] - p.estrelas} estrela(s) para ${esc(prox[0])}.` : 'Você alcançou o nível máximo!'}</p></div>
      <div class="secao"><h3>Tags desbloqueadas</h3>
        <div class="chips">${p.tags.map(t => `<span class="chip">🏅 ${esc(t)}</span>`).join('') || '<span class="sub-titulo">Participe de ações para desbloquear tags.</span>'}</div></div></div>
      <div class="titulo"><div><h2>Minhas publicações</h2><p class="sub-titulo">Fotos que você compartilhou ficam salvas aqui.</p></div></div>
      ${minhas.map(cartaoPost).join('') || '<p class="vazio">Você ainda não publicou fotos. Participe de uma ação e compartilhe!</p>'}`;
    ligarPosts(c);
  };

  // ---------- início ----------
  (async () => {
    if (Api.carregar()) {
      try { user = await Api.get('/api/usuarios/me'); mostrarApp(); }
      catch (e) { Api.limpar(); user = null; }
    }
  })();
})();
