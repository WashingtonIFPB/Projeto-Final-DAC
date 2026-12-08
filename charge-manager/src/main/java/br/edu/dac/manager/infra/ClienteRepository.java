package br.edu.dac.manager.infra;

import br.edu.dac.manager.business.Cliente;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Persistência de clientes com JDBC puro (m1) em PostgreSQL (m7). */
@Repository
public class ClienteRepository {

    private final TransacaoJdbc tx;

    public ClienteRepository(TransacaoJdbc tx) {
        this.tx = tx;
    }

    public Cliente inserir(Cliente c) {
        String sql = "INSERT INTO cliente (nome, email, cpf) VALUES (?, ?, ?) RETURNING id, criado_em";
        try (PreparedStatement ps = tx.conexao().prepareStatement(sql)) {
            ps.setString(1, c.nome());
            ps.setString(2, c.email());
            ps.setString(3, c.cpf());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return new Cliente(rs.getLong("id"), c.nome(), c.email(), c.cpf(),
                        rs.getTimestamp("criado_em").toLocalDateTime());
            }
        } catch (SQLException e) {
            throw new InfraException("Erro ao inserir cliente", e);
        }
    }

    public boolean existePorCpf(String cpf) {
        String sql = "SELECT 1 FROM cliente WHERE cpf = ?";
        try (PreparedStatement ps = tx.conexao().prepareStatement(sql)) {
            ps.setString(1, cpf);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new InfraException("Erro ao consultar CPF", e);
        }
    }

    public Optional<Cliente> buscarPorId(long id) {
        String sql = "SELECT id, nome, email, cpf, criado_em FROM cliente WHERE id = ?";
        try (PreparedStatement ps = tx.conexao().prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new InfraException("Erro ao buscar cliente", e);
        }
    }

    public List<Cliente> listar() {
        String sql = "SELECT id, nome, email, cpf, criado_em FROM cliente ORDER BY id";
        try (PreparedStatement ps = tx.conexao().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Cliente> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new InfraException("Erro ao listar clientes", e);
        }
    }

    public long contar() {
        try (PreparedStatement ps = tx.conexao().prepareStatement("SELECT count(*) FROM cliente");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getLong(1);
        } catch (SQLException e) {
            throw new InfraException("Erro ao contar clientes", e);
        }
    }

    private Cliente mapear(ResultSet rs) throws SQLException {
        return new Cliente(rs.getLong("id"), rs.getString("nome"), rs.getString("email"),
                rs.getString("cpf"), rs.getTimestamp("criado_em").toLocalDateTime());
    }
}
