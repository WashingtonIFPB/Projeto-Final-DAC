package br.edu.dac.manager.business;

import br.edu.dac.manager.business.NegocioException.Tipo;
import br.edu.dac.manager.infra.ClienteRepository;
import br.edu.dac.manager.infra.TransacaoJdbc;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Pattern;

/** Regras do cadastro de cliente (f1). */
@Service
public class ClienteService {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final ClienteRepository repositorio;
    private final TransacaoJdbc tx;

    public ClienteService(ClienteRepository repositorio, TransacaoJdbc tx) {
        this.repositorio = repositorio;
        this.tx = tx;
    }

    public Cliente cadastrar(String nome, String email, String cpf) {
        final String nomeOk = nome == null ? "" : nome.trim();
        final String emailOk = email == null ? "" : email.trim();
        final String cpfOk = cpf == null ? "" : cpf.replaceAll("\\D", "");

        if (nomeOk.isEmpty() || nomeOk.length() > 150) {
            throw new NegocioException(Tipo.VALIDACAO, "Nome é obrigatório (máx. 150 caracteres)");
        }
        if (!EMAIL.matcher(emailOk).matches()) {
            throw new NegocioException(Tipo.VALIDACAO, "E-mail inválido");
        }
        if (!cpfValido(cpfOk)) {
            throw new NegocioException(Tipo.VALIDACAO, "CPF inválido");
        }

        return tx.executar(() -> {
            if (repositorio.existePorCpf(cpfOk)) {
                throw new NegocioException(Tipo.CONFLITO, "Já existe cliente com este CPF");
            }
            return repositorio.inserir(new Cliente(null, nomeOk, emailOk, cpfOk, null));
        });
    }

    public List<Cliente> listar() {
        return tx.executar(repositorio::listar);
    }

    public Cliente buscar(long id) {
        return tx.executar(() -> repositorio.buscarPorId(id)
                .orElseThrow(() -> new NegocioException(Tipo.NAO_ENCONTRADO, "Cliente não encontrado")));
    }

    static boolean cpfValido(String cpf) {
        if (cpf == null || !cpf.matches("\\d{11}")) return false;
        if (cpf.chars().distinct().count() == 1) return false;
        return digito(cpf, 9) == cpf.charAt(9) - '0' && digito(cpf, 10) == cpf.charAt(10) - '0';
    }

    private static int digito(String cpf, int n) {
        int soma = 0;
        for (int i = 0; i < n; i++) {
            soma += (cpf.charAt(i) - '0') * (n + 1 - i);
        }
        int resto = (soma * 10) % 11;
        return resto == 10 ? 0 : resto;
    }
}
