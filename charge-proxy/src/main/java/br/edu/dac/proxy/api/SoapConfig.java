package br.edu.dac.proxy.api;

import jakarta.xml.ws.Endpoint;
import org.apache.cxf.Bus;
import org.apache.cxf.jaxws.EndpointImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Publica o serviço em http://host:8081/services/chargeProxy (WSDL em ?wsdl). */
@Configuration
public class SoapConfig {

    @Bean
    public Endpoint soapEndpointPublicado(Bus bus, ChargeProxyEndpoint implementacao) {
        EndpointImpl endpoint = new EndpointImpl(bus, implementacao);
        endpoint.publish("/chargeProxy");
        return endpoint;
    }
}
