/* livros.js – página livros.html: busca, listagem e cadastro (RF01, RN05) */
(function () {
  const corpo = document.getElementById("corpoLivros");
  const contador = document.getElementById("contador");
  const formBusca = document.getElementById("formBusca");
  const campoBusca = document.getElementById("busca");
  const form = document.getElementById("formLivro");

  let consultaAtual = 0;   // descarta respostas antigas quando há várias buscas seguidas
  let temporizador = null;

  async function desenhar() {
    const numero = ++consultaAtual;
    const termo = campoBusca.value.trim();
    try {
      const lista = await Api.listarLivros(termo);
      if (numero !== consultaAtual) return;
      SGB.limpar(corpo);
      if (lista.length === 0) {
        corpo.appendChild(SGB.criarLinhaVazia(4, "Nenhum livro encontrado."));
      } else {
        lista.forEach(function (l) {
          corpo.appendChild(SGB.criarLinha([l.titulo, l.autor, l.isbn, String(l.exemplares)]));
        });
      }
      contador.textContent = lista.length + " livro(s)" + (termo === "" ? " cadastrado(s)" : " encontrado(s)");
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

  SGB.limparErroAoDigitar(form);
  form.addEventListener("reset", function () { SGB.limparErros(form); });

  form.addEventListener("submit", async function (e) {
    e.preventDefault();
    SGB.limparErros(form);

    const titulo = document.getElementById("titulo").value.trim();
    const autor = document.getElementById("autor").value.trim();
    const isbn = document.getElementById("isbn").value;
    const exemplares = document.getElementById("exemplares").value;

    // Validação rápida no navegador (o servidor valida de novo)
    const erros = {
      titulo: Validacoes.textoObrigatorio(titulo, 2, "Título"),
      autor: Validacoes.textoObrigatorio(autor, 3, "Autor"),
      isbn: Validacoes.validarIsbn(isbn),
      exemplares: Validacoes.validarInteiroNaoNegativo(exemplares, "Exemplares")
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
      await Api.cadastrarLivro({ titulo: titulo, autor: autor, isbn: isbn, exemplares: Number(exemplares) });
      form.reset();
      SGB.mostrarMensagem("sucesso", "Livro \"" + titulo + "\" cadastrado com sucesso.");
      await desenhar();
    } catch (erro) {
      SGB.tratarErro(erro);
    } finally {
      botao.disabled = false;
    }
  });

  desenhar();
})();
