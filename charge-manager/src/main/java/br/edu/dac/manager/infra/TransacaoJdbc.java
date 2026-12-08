package br.edu.dac.manager.infra;

import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.Supplier;

/**
 * Controle de transação explícito com JDBC (m2).
 * Abre a conexão, desliga o auto-commit, faz commit se tudo deu certo e
 * rollback se qualquer exceção acontecer. Se já houver transação na thread,
 * o trabalho apenas participa dela.
 */
@Component
public class TransacaoJdbc {

    private static final ThreadLocal<Connection> ATUAL = new ThreadLocal<>();

    private final DataSource dataSource;

    public TransacaoJdbc(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public <T> T executar(Supplier<T> trabalho) {
        if (ATUAL.get() != null) {
            return trabalho.get();
        }
        Connection con = null;
        try {
            con = dataSource.getConnection();
            con.setAutoCommit(false);
            ATUAL.set(con);
            T resultado = trabalho.get();
            con.commit();
            return resultado;
        } catch (SQLException e) {
            rollback(con);
            throw new InfraException("Erro de banco de dados", e);
        } catch (RuntimeException e) {
            rollback(con);
            throw e;
        } finally {
            ATUAL.remove();
            fechar(con);
        }
    }

    /** Conexão da transação em andamento; usada pelos repositórios. */
    public Connection conexao() {
        Connection con = ATUAL.get();
        if (con == null) {
            throw new IllegalStateException("Nenhuma transação ativa");
        }
        return con;
    }

    private void rollback(Connection con) {
        if (con == null) return;
        try {
            con.rollback();
        } catch (SQLException ignorada) {
            // a conexão será fechada em seguida
        }
    }

    private void fechar(Connection con) {
        if (con == null) return;
        try {
            con.setAutoCommit(true);
            con.close();
        } catch (SQLException ignorada) {
            // nada a fazer
        }
    }
}
