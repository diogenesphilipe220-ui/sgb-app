/* devolucao.js – página devolucao.html: devolução e multa (RF04, RN04) */
(function () {
  const form = document.getElementById("formDevolucao");
  const selEmprestimo = document.getElementById("emprestimo");
  const campoData = document.getElementById("dataDevolucao");
  const resumoPrevista = document.getElementById("resumoPrevista");
  const resumoAtraso = document.getElementById("resumoAtraso");
  const resumoMulta = document.getElementById("resumoMulta");

  let ativos = [];

  function preencherOpcoes() {
    const atual = selEmprestimo.value;
    selEmprestimo.length = 1;
    ativos.forEach(function (e) {
      const opcao = document.createElement("option");
      opcao.value = String(e.id);
      opcao.textContent = "Nº " + e.id + " – " + e.usuarioNome + " – " + e.livroTitulo +
        " (prevista " + SGB.formatarData(e.dataPrevista) + ")";
      selEmprestimo.appendChild(opcao);
    });
    selEmprestimo.value = atual;
  }

  async function carregar() {
    ativos = await Api.listarEmprestimos("ativos");
    preencherOpcoes();
    atualizarResumo();
  }

  function emprestimoSelecionado() {
    return ativos.filter(function (e) { return String(e.id) === selEmprestimo.value; })[0] || null;
  }

  // Prévia na tela; o valor definitivo da multa é calculado pelo servidor
  function atualizarResumo() {
    const emprestimo = emprestimoSelecionado();
    if (!emprestimo) {
      resumoPrevista.textContent = "–";
      resumoAtraso.textContent = "–";
      resumoMulta.textContent = SGB.formatarMoeda(0);
      return;
    }
    resumoPrevista.textContent = SGB.formatarData(emprestimo.dataPrevista);
    if (!campoData.value) {
      resumoAtraso.textContent = "–";
      resumoMulta.textContent = SGB.formatarMoeda(0);
      return;
    }
    const atraso = SGB.diasDeAtraso(emprestimo.dataPrevista, campoData.value);
    resumoAtraso.textContent = String(atraso);
    resumoMulta.textContent = SGB.formatarMoeda(atraso * SGB.MULTA_POR_DIA);
  }

  selEmprestimo.addEventListener("change", atualizarResumo);
  campoData.addEventListener("input", atualizarResumo);
  campoData.addEventListener("change", atualizarResumo);

  SGB.limparErroAoDigitar(form);
  form.addEventListener("reset", function () {
    SGB.limparErros(form);
    setTimeout(function () {
      campoData.value = SGB.hoje();
      atualizarResumo();
    }, 0);
  });

  form.addEventListener("submit", async function (e) {
    e.preventDefault();
    SGB.limparErros(form);

    let invalido = false;
    if (!selEmprestimo.value) { SGB.mostrarErro("emprestimo", "Selecione um empréstimo."); invalido = true; }
    if (!campoData.value) { SGB.mostrarErro("dataDevolucao", "Informe a data da devolução."); invalido = true; }
    if (invalido) {
      SGB.mostrarMensagem("erro", "Corrija os campos destacados.");
      return;
    }

    const emprestimo = emprestimoSelecionado();
    if (emprestimo && campoData.value < emprestimo.dataEmprestimo) {
      SGB.mostrarErro("dataDevolucao", "A devolução não pode ser anterior ao empréstimo (" +
        SGB.formatarData(emprestimo.dataEmprestimo) + ").");
      SGB.mostrarMensagem("erro", "Corrija os campos destacados.");
      return;
    }

    const botao = form.querySelector('button[type="submit"]');
    botao.disabled = true;
    try {
      const devolvido = await Api.registrarDevolucao(Number(selEmprestimo.value), campoData.value);
      form.reset();
      await carregar();
      SGB.mostrarMensagem(devolvido.multa > 0 ? "aviso" : "sucesso",
        "Devolução do empréstimo nº " + devolvido.id + " registrada. Multa: " + SGB.formatarMoeda(devolvido.multa) + ".");
    } catch (erro) {
      SGB.tratarErro(erro);
      carregar().catch(function () { /* mantém a lista atual */ });
    } finally {
      botao.disabled = false;
    }
  });

  campoData.value = SGB.hoje();
  carregar().then(function () {
    if (ativos.length === 0) {
      SGB.mostrarMensagem("aviso", "Não há empréstimos ativos para devolver.");
    }
  }).catch(function (erro) { SGB.tratarErro(erro); });
})();
