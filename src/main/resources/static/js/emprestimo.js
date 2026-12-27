/* emprestimo.js – página emprestimo.html: novo empréstimo (RF03, RN01, RN02, RN03) */
(function () {
  const form = document.getElementById("formEmprestimo");
  const selUsuario = document.getElementById("usuario");
  const selLivro = document.getElementById("livro");
  const resumoDisponiveis = document.getElementById("resumoDisponiveis");
  const resumoAtivos = document.getElementById("resumoAtivos");
  const resumoPrazo = document.getElementById("resumoPrazo");

  let usuarios = [];
  let livros = [];
  let ativos = [];

  function criarOpcao(valor, texto) {
    const opcao = document.createElement("option");
    opcao.value = String(valor);
    opcao.textContent = texto;
    return opcao;
  }

  function preencherOpcoes() {
    const usuarioAtual = selUsuario.value;
    const livroAtual = selLivro.value;
    selUsuario.length = 1;
    selLivro.length = 1;
    usuarios.forEach(function (u) {
      selUsuario.appendChild(criarOpcao(u.id, u.nome + " – CPF " + Validacoes.formatarCpf(u.cpf)));
    });
    livros.forEach(function (l) {
      const rotulo = l.exemplares === 1 ? "disponível" : "disponíveis";
      selLivro.appendChild(criarOpcao(l.id, l.titulo + " (" + l.exemplares + " " + rotulo + ")"));
    });
    selUsuario.value = usuarioAtual;
    selLivro.value = livroAtual;
  }

  async function carregar() {
    const dados = await Promise.all([
      Api.listarUsuarios(""), Api.listarLivros(""), Api.listarEmprestimos("ativos")
    ]);
    usuarios = dados[0];
    livros = dados[1];
    ativos = dados[2];
    preencherOpcoes();
    atualizarResumo();
  }

  function atualizarResumo() {
    const livro = livros.filter(function (l) { return String(l.id) === selLivro.value; })[0];
    resumoDisponiveis.textContent = livro ? String(livro.exemplares) : "–";
    if (selUsuario.value) {
      const quantos = ativos.filter(function (e) { return String(e.usuarioId) === selUsuario.value; }).length;
      resumoAtivos.textContent = quantos + " de " + SGB.LIMITE_EMPRESTIMOS;
    } else {
      resumoAtivos.textContent = "–";
    }
    resumoPrazo.textContent = (selUsuario.value && selLivro.value)
      ? SGB.formatarData(SGB.somarDias(SGB.hoje(), SGB.PRAZO_EM_DIAS))
      : "–";
  }

  selUsuario.addEventListener("change", atualizarResumo);
  selLivro.addEventListener("change", atualizarResumo);

  SGB.limparErroAoDigitar(form);
  form.addEventListener("reset", function () {
    SGB.limparErros(form);
    setTimeout(atualizarResumo, 0);
  });

  form.addEventListener("submit", async function (e) {
    e.preventDefault();
    SGB.limparErros(form);

    let invalido = false;
    if (!selUsuario.value) { SGB.mostrarErro("usuario", "Selecione um usuário."); invalido = true; }
    if (!selLivro.value) { SGB.mostrarErro("livro", "Selecione um livro."); invalido = true; }
    if (invalido) {
      SGB.mostrarMensagem("erro", "Corrija os campos destacados.");
      return;
    }

    const botao = form.querySelector('button[type="submit"]');
    botao.disabled = true;
    try {
      // O servidor aplica as regras RN01 (prazo), RN02 (limite) e RN03 (disponibilidade)
      const emprestimo = await Api.registrarEmprestimo(Number(selUsuario.value), Number(selLivro.value));
      form.reset();
      await carregar();
      SGB.mostrarMensagem("sucesso", "Empréstimo registrado. Devolução prevista para " +
        SGB.formatarData(emprestimo.dataPrevista) + ".");
    } catch (erro) {
      SGB.tratarErro(erro);
    } finally {
      botao.disabled = false;
    }
  });

  carregar().then(function () {
    if (usuarios.length === 0 || livros.length === 0) {
      SGB.mostrarMensagem("aviso", "Cadastre ao menos um usuário e um livro antes de registrar empréstimos.");
    }
  }).catch(function (erro) { SGB.tratarErro(erro); });
})();
