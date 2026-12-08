package br.edu.dac.manager.business;

import br.edu.dac.manager.infra.ChargeProxyGateway;
import br.edu.dac.manager.infra.ClienteRepository;
import br.edu.dac.manager.infra.TransacaoJdbc;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

/** Rota de teste da I1: prova Manager -> Proxy (SOAP) e Manager -> PostgreSQL (JDBC). */
@Service
public class TesteService {

    private final ChargeProxyGateway proxy;
    private final ClienteRepository clientes;
    private final TransacaoJdbc tx;

    public TesteService(ChargeProxyGateway proxy, ClienteRepository clientes, TransacaoJdbc tx) {
        this.proxy = proxy;
        this.clientes = clientes;
        this.tx = tx;
    }

    public Map<String, Object> executar() {
        String respostaProxy = proxy.ping();
        long total = tx.executar(clientes::contar);

        Map<String, Object> resultado = new LinkedHashMap<>();
        resultado.put("manager", "ok");
        resultado.put("proxy", respostaProxy);
        resultado.put("banco", "ok");
        resultado.put("clientesCadastrados", total);
        return resultado;
    }
}
