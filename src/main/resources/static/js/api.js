/* Camada de acesso à API (HTTP Basic com e-mail e senha). */
const Api = (() => {
  const CHAVE = 'respawn.cred';
  let cred = null;
  const cacheFotos = new Map();

  function b64(texto) {
    const bytes = new TextEncoder().encode(texto);
    let bin = '';
    bytes.forEach(b => { bin += String.fromCharCode(b); });
    return btoa(bin);
  }

  function cabecalhos(extra = {}) {
    const h = { ...extra };
    if (cred) h.Authorization = 'Basic ' + b64(cred.email + ':' + cred.senha);
    return h;
  }

  async function request(metodo, caminho, opcoes = {}) {
    const headers = cabecalhos();
    let body;
    if (opcoes.json !== undefined) {
      headers['Content-Type'] = 'application/json';
      body = JSON.stringify(opcoes.json);
    } else if (opcoes.form) {
      body = opcoes.form; // FormData: o navegador define o Content-Type
    }
    const res = await fetch(caminho, { method: metodo, headers, body });
    if (res.status === 204) return null;
    const tipo = res.headers.get('content-type') || '';
    const dados = tipo.includes('json') ? await res.json() : await res.text();
    if (!res.ok) {
      const msg = (dados && dados.erro) || (typeof dados === 'string' && dados) || ('Erro ' + res.status);
      const erro = new Error(msg);
      erro.status = res.status;
      throw erro;
    }
    return dados;
  }

  /** Baixa uma imagem protegida (precisa de login) e devolve uma URL local para <img>. */
  async function urlImagem(caminho) {
    if (cacheFotos.has(caminho)) return cacheFotos.get(caminho);
    const res = await fetch(caminho, { headers: cabecalhos() });
    if (!res.ok) throw new Error('Não foi possível carregar a imagem');
    const url = URL.createObjectURL(await res.blob());
    cacheFotos.set(caminho, url);
    return url;
  }

  return {
    definir(email, senha) { cred = { email, senha }; },
    salvar() { sessionStorage.setItem(CHAVE, JSON.stringify(cred)); },
    carregar() {
      try { cred = JSON.parse(sessionStorage.getItem(CHAVE)); } catch (e) { cred = null; }
      return !!cred;
    },
    limpar() { cred = null; sessionStorage.removeItem(CHAVE); },
    get: (c) => request('GET', c),
    post: (c, opcoes) => request('POST', c, opcoes),
    put: (c, opcoes) => request('PUT', c, opcoes),
    patch: (c, opcoes) => request('PATCH', c, opcoes),
    del: (c) => request('DELETE', c),
    urlImagem,
  };
})();
