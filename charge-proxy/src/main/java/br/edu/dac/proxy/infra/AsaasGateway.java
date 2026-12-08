package br.edu.dac.proxy.infra;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Camada infra do Proxy: único ponto que fala com o ASAAS.
 * Na I1 só guarda a configuração; na I2 ganha o cliente OpenFeign.
 */
@Component
public class AsaasGateway {

    private final String baseUrl;

    public AsaasGateway(@Value("${asaas.base-url}") String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String baseUrl() {
        return baseUrl;
    }
}
