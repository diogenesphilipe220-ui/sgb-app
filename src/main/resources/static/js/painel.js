/* painel.js – página index.html: resumo, próximas devoluções e dados de demonstração */
(function () {
  const totalLivros = document.getElementById("totalLivros");
  const totalAtivos = document.getElementById("totalAtivos");
  const totalAtrasos = document.getElementById("totalAtrasos");
  const corpo = document.getElementById("corpoProximas");
  const semProximas = document.getElementById("semProximas");

  async function desenhar() {
    try {
      const dados = await Promise.all([Api.resumo(), Api.listarEmprestimos("ativos")]);
      const resumo = dados[0];
      const ativos = dados[1];

      totalLivros.textContent = String(resumo.totalLivros);
      totalAtivos.textContent = String(resumo.emprestimosAtivos);
      totalAtrasos.textContent = String(resumo.emprestimosEmAtraso);

      SGB.limpar(corpo);
      ativos.slice(0, 5).forEach(function (e) {
        corpo.appendChild(SGB.criarLinha([
          e.usuarioNome,
          e.livroTitulo,
          SGB.formatarData(e.dataPrevista)
        ], e.diasAtraso > 0 ? "linha-atraso" : ""));
      });
      semProximas.hidden = ativos.length !== 0;
      SGB.esconderMensagem();
    } catch (erro) {
      SGB.tratarErro(erro);
    }
  }

  function criarBotao(texto, aoClicar) {
    const botao = document.createElement("button");
    botao.type = "button";
    botao.className = "botao botao--secundario";
    botao.textContent = texto;
    botao.addEventListener("click", aoClicar);
    return botao;
  }

  // Área "Dados de demonstração", criada pelo JavaScript no fim da página
  const secao = document.createElement("section");
  secao.setAttribute("aria-labelledby", "titulo-demo");
  const titulo = document.createElement("h2");
  titulo.id = "titulo-demo";
  titulo.textContent = "Dados de demonstração";
  const nota = document.createElement("p");
  nota.className = "nota";
  nota.textContent = "Os dados ficam salvos no banco MySQL. Use os botões para testar o sistema.";
  const acoes = document.createElement("div");
  acoes.className = "acoes";
  acoes.appendChild(criarBotao("Carregar dados de exemplo", async function () {
    try {
      await Api.carregarExemplo();
      await desenhar();
    } catch (erro) {
      SGB.tratarErro(erro);
    }
  }));
  acoes.appendChild(criarBotao("Limpar todos os dados", async function () {
    if (!window.confirm("Apagar todos os livros, usuários e empréstimos do banco de dados?")) return;
    try {
      await Api.limparDados();
      await desenhar();
    } catch (erro) {
      SGB.tratarErro(erro);
    }
  }));
  secao.appendChild(titulo);
  secao.appendChild(nota);
  secao.appendChild(acoes);
  document.querySelector("main").appendChild(secao);

  desenhar();
})();
