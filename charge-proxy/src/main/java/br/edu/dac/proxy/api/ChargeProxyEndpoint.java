package br.edu.dac.proxy.api;

import br.edu.dac.proxy.business.ProxyService;
import jakarta.jws.WebService;
import org.springframework.stereotype.Component;

/** Camada API: recebe a chamada SOAP e delega para a camada business. */
@Component
@WebService(
        serviceName = "ChargeProxyService",
        portName = "ChargeProxyPort",
        targetNamespace = "http://dac.edu.br/chargeproxy",
        endpointInterface = "br.edu.dac.proxy.api.ChargeProxyApi")
public class ChargeProxyEndpoint implements ChargeProxyApi {

    private final ProxyService service;

    public ChargeProxyEndpoint(ProxyService service) {
        this.service = service;
    }

    @Override
    public String ping(String origem) {
        return service.ping(origem);
    }
}
