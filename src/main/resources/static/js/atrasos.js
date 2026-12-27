/* atrasos.js – página atrasos.html: empréstimos ativos e em atraso (RF05) */
(function () {
  const corpo = document.getElementById("corpoEmprestimos");
  const semResultados = document.getElementById("semResultados");
  const campoReferencia = document.getElementById("dataReferencia");
  const abas = document.querySelectorAll(".aba");
  const resumoAtivos = document.getElementById("resumoAtivos");
  const resumoAtrasos = document.getElementById("resumoAtrasos");
  const resumoMultaTotal = document.getElementById("resumoMultaTotal");

  let filtro = "ativos";
  let consultaAtual = 0;

  async function desenhar() {
    const numero = ++consultaAtual;
    const referencia = campoReferencia.value || SGB.hoje();
    try {
      // O servidor calcula "diasAtraso" em relação à data de referência
      const ativos = await Api.listarEmprestimos("ativos", referencia);
      if (numero !== consultaAtual) return;

      const emAtraso = ativos.filter(function (e) { return e.diasAtraso > 0; });
      const multaTotal = emAtraso.reduce(function (soma, e) { return soma + e.diasAtraso * SGB.MULTA_POR_DIA; }, 0);
      const exibidos = filtro === "atraso" ? emAtraso : ativos;

      SGB.limpar(corpo);
      exibidos.forEach(function (e) {
        const situacao = e.diasAtraso > 0
          ? SGB.criarEtiqueta("Atraso de " + e.diasAtraso + " dia(s)", "atraso")
          : SGB.criarEtiqueta("No prazo", "ok");
        corpo.appendChild(SGB.criarLinha([
          String(e.id),
          e.usuarioNome,
          e.livroTitulo,
          SGB.formatarData(e.dataEmprestimo),
          SGB.formatarData(e.dataPrevista),
          situacao
        ], e.diasAtraso > 0 ? "linha-atraso" : ""));
      });
      semResultados.hidden = exibidos.length !== 0;
      resumoAtivos.textContent = String(ativos.length);
      resumoAtrasos.textContent = String(emAtraso.length);
      resumoMultaTotal.textContent = SGB.formatarMoeda(multaTotal);
      SGB.esconderMensagem();
    } catch (erro) {
      if (numero === consultaAtual) SGB.tratarErro(erro);
    }
  }

  abas.forEach(function (aba) {
    aba.setAttribute("aria-pressed", aba.classList.contains("aba--ativa") ? "true" : "false");
    aba.addEventListener("click", function () {
      filtro = aba.getAttribute("data-filtro");
      abas.forEach(function (outra) {
        const ativa = outra === aba;
        outra.classList.toggle("aba--ativa", ativa);
        outra.setAttribute("aria-pressed", ativa ? "true" : "false");
      });
      desenhar();
    });
  });

  campoReferencia.addEventListener("input", desenhar);
  campoReferencia.addEventListener("change", desenhar);

  campoReferencia.value = SGB.hoje();
  desenhar();
})();
