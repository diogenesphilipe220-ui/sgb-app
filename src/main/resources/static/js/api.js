/* ==========================================================
   api.js – comunicação com o back-end (Spring REST)
   Substitui o antigo armazenamento.js (localStorage): agora os
   dados ficam no MySQL e são acessados pelos endpoints /api/...
   ========================================================== */
class ErroApi extends Error {
  constructor(mensagem, campo, erros, status) {
    super(mensagem);
    this.campo = campo || null;   // campo do formulário a destacar (regra de negócio)
    this.erros = erros || null;   // mapa campo -> mensagem (validação do servidor)
    this.status = status;
  }
}

const Api = (function () {

  async function requisicao(metodo, url, corpo) {
    const opcoes = { method: metodo, headers: {} };
    if (corpo !== undefined) {
      opcoes.headers["Content-Type"] = "application/json";
      opcoes.body = JSON.stringify(corpo);
    }

    let resposta;
    try {
      resposta = await fetch(url, opcoes);
    } catch (erro) {
      throw new ErroApi("Não foi possível conectar ao servidor. Verifique se a aplicação está rodando.", null, null, 0);
    }

    if (resposta.status === 204) return null;

    let dados = null;
    try {
      dados = await resposta.json();
    } catch (erro) {
      dados = null;
    }
    if (!resposta.ok) {
      throw new ErroApi((dados && dados.mensagem) || "Erro inesperado no servidor (" + resposta.status + ").",
        dados && dados.campo, dados && dados.erros, resposta.status);
    }
    return dados;
  }

  function consulta(parametros) {
    const partes = Object.keys(parametros)
      .filter(function (chave) { return parametros[chave] !== undefined && parametros[chave] !== ""; })
      .map(function (chave) { return encodeURIComponent(chave) + "=" + encodeURIComponent(parametros[chave]); });
    return partes.length ? "?" + partes.join("&") : "";
  }

  return {
    listarLivros: function (busca) { return requisicao("GET", "/api/livros" + consulta({ busca: busca })); },
    cadastrarLivro: function (livro) { return requisicao("POST", "/api/livros", livro); },
    listarUsuarios: function (busca) { return requisicao("GET", "/api/usuarios" + consulta({ busca: busca })); },
    cadastrarUsuario: function (usuario) { return requisicao("POST", "/api/usuarios", usuario); },
    // situacao: "ativos" ou "atraso"; referencia: aaaa-mm-dd (padrão: hoje)
    listarEmprestimos: function (situacao, referencia) {
      return requisicao("GET", "/api/emprestimos" + consulta({ situacao: situacao, referencia: referencia }));
    },
    registrarEmprestimo: function (usuarioId, livroId) {
      return requisicao("POST", "/api/emprestimos", { usuarioId: usuarioId, livroId: livroId });
    },
    registrarDevolucao: function (id, dataDevolucao) {
      return requisicao("POST", "/api/emprestimos/" + id + "/devolucao", { dataDevolucao: dataDevolucao });
    },
    resumo: function () { return requisicao("GET", "/api/resumo"); },
    carregarExemplo: function () { return requisicao("POST", "/api/demo/exemplo"); },
    limparDados: function () { return requisicao("DELETE", "/api/demo"); }
  };
})();
