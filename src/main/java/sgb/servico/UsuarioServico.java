package sgb.servico;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sgb.excecao.RegraDeNegocioException;
import sgb.modelo.Usuario;
import sgb.repositorio.UsuarioRepositorio;
import sgb.util.Documentos;

@Service
public class UsuarioServico {

    private final UsuarioRepositorio usuarios;

    public UsuarioServico(UsuarioRepositorio usuarios) {
        this.usuarios = usuarios;
    }

    @Transactional
    public Usuario cadastrar(String nome, String cpf, String email) {
        if (!Documentos.cpfValido(cpf)) {
            throw new RegraDeNegocioException("cpf", "CPF inválido.");
        }
        String cpfNormalizado = Documentos.somenteDigitos(cpf);
        if (usuarios.existsByCpf(cpfNormalizado)) { // RN05
            throw new RegraDeNegocioException("cpf", "CPF já cadastrado.");
        }
        return usuarios.save(new Usuario(nome.trim(), cpfNormalizado, email.trim()));
    }

    @Transactional(readOnly = true)
    public List<Usuario> buscar(String termo) {
        String busca = termo == null ? "" : termo.trim();
        return usuarios.buscar(busca, Documentos.somenteDigitos(busca));
    }
}
