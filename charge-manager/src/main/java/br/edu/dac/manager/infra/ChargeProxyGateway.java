package br.edu.dac.manager.infra;

import br.edu.dac.manager.infra.soap.ChargeProxyApi;
import org.apache.cxf.frontend.ClientProxy;
import org.apache.cxf.jaxws.JaxWsProxyFactoryBean;
import org.apache.cxf.transport.http.HTTPConduit;
import org.apache.cxf.transports.http.configuration.HTTPClientPolicy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Único ponto por onde o Manager fala com o Proxy (SOAP/JAX-WS).
 * O cliente é criado sob demanda, então o Manager sobe mesmo que o Proxy ainda não esteja no ar.
 */
@Component
public class ChargeProxyGateway {

    private final String url;
    private volatile ChargeProxyApi porta;

    public ChargeProxyGateway(@Value("${proxy.url}") String url) {
        this.url = url;
    }

    public String ping() {
        try {
            return porta().ping("charge-manager");
        } catch (Exception e) {
            throw new InfraException("Charge Proxy indisponível em " + url, e);
        }
    }

    private ChargeProxyApi porta() {
        if (porta == null) {
            synchronized (this) {
                if (porta == null) {
                    JaxWsProxyFactoryBean fabrica = new JaxWsProxyFactoryBean();
                    fabrica.setServiceClass(ChargeProxyApi.class);
                    fabrica.setAddress(url);
                    ChargeProxyApi nova = (ChargeProxyApi) fabrica.create();

                    HTTPConduit conduit = (HTTPConduit) ClientProxy.getClient(nova).getConduit();
                    HTTPClientPolicy politica = new HTTPClientPolicy();
                    politica.setConnectionTimeout(3000);
                    politica.setReceiveTimeout(5000);
                    conduit.setClient(politica);

                    porta = nova;
                }
            }
        }
        return porta;
    }
}
