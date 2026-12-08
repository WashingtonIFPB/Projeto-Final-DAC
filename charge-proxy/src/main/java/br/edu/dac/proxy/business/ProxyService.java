package br.edu.dac.proxy.business;

import br.edu.dac.proxy.infra.AsaasGateway;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Camada business do Proxy. Na I2 passa a traduzir as regras do ASAAS
 * para as regras do sistema (criar/cancelar cobrança PIX, webhook).
 */
@Service
public class ProxyService {

    private final AsaasGateway asaas;

    public ProxyService(AsaasGateway asaas) {
        this.asaas = asaas;
    }

    public String ping(String origem) {
        String quem = (origem == null || origem.isBlank()) ? "desconhecido" : origem;
        return "pong para '" + quem + "' | charge-proxy ativo em " + LocalDateTime.now()
                + " | ASAAS: " + asaas.baseUrl();
    }
}
