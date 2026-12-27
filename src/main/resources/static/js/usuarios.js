/* usuarios.js – página usuarios.html: busca, listagem e cadastro (RF02, RN05) */
(function () {
  const corpo = document.getElementById("corpoUsuarios");
  const contador = document.getElementById("contador");
  const formBusca = document.getElementById("formBusca");
  const campoBusca = document.getElementById("busca");
  const form = document.getElementById("formUsuario");
  const campoCpf = document.getElementById("cpf");

  let consultaAtual = 0;
  let temporizador = null;

  async function desenhar() {
    const numero = ++consultaAtual;
    const termo = campoBusca.value.trim();
    try {
      const lista = await Api.listarUsuarios(termo);
      if (numero !== consultaAtual) return;
      SGB.limpar(corpo);
      if (lista.length === 0) {
        corpo.appendChild(SGB.criarLinhaVazia(3, "Nenhum usuário encontrado."));
      } else {
        lista.forEach(function (u) {
          corpo.appendChild(SGB.criarLinha([u.nome, Validacoes.formatarCpf(u.cpf), u.email]));
        });
      }
      contador.textContent = lista.length + " usuário(s)" + (termo === "" ? " cadastrado(s)" : " encontrado(s)");
    } catch (erro) {
      if (numero === consultaAtual) SGB.tratarErro(erro);
    }
  }

  formBusca.addEventListener("submit", function (e) {
    e.preventDefault();
    desenhar();
  });
  campoBusca.addEventListener("input", function () {
    clearTimeout(temporizador);
    temporizador = setTimeout(desenhar, 250);
  });

  // Máscara do CPF enquanto digita
  campoCpf.addEventListener("input", function () {
    campoCpf.value = Validacoes.formatarCpf(campoCpf.value);
  });

  SGB.limparErroAoDigitar(form);
  form.addEventListener("reset", function () { SGB.limparErros(form); });

  form.addEventListener("submit", async function (e) {
    e.preventDefault();
    SGB.limparErros(form);

    const nome = document.getElementById("nome").value.trim();
    const cpf = document.getElementById("cpf").value;
    const email = document.getElementById("email").value.trim();

    const erros = {
      nome: Validacoes.textoObrigatorio(nome, 3, "Nome"),
      cpf: Validacoes.validarCpf(cpf),
      email: Validacoes.validarEmail(email)
    };
    let invalido = false;
    Object.keys(erros).forEach(function (campo) {
      if (erros[campo] !== "") {
        SGB.mostrarErro(campo, erros[campo]);
        invalido = true;
      }
    });
    if (invalido) {
      SGB.mostrarMensagem("erro", "Corrija os campos destacados.");
      return;
    }

    const botao = form.querySelector('button[type="submit"]');
    botao.disabled = true;
    try {
      await Api.cadastrarUsuario({ nome: nome, cpf: cpf, email: email });
      form.reset();
      SGB.mostrarMensagem("sucesso", "Usuário \"" + nome + "\" cadastrado com sucesso.");
      await desenhar();
    } catch (erro) {
      SGB.tratarErro(erro);
    } finally {
      botao.disabled = false;
    }
  });

  desenhar();
})();
