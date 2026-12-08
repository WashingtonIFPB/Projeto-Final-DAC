package br.edu.dac.proxy.api;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;

/**
 * Contrato SOAP (JAX-WS) exposto pelo Charge Proxy.
 * O Charge Manager mantém uma cópia desta interface (mesmo targetNamespace).
 */
@WebService(name = "ChargeProxy", targetNamespace = "http://dac.edu.br/chargeproxy")
public interface ChargeProxyApi {

    @WebMethod(operationName = "ping")
    @WebResult(name = "mensagem")
    String ping(@WebParam(name = "origem") String origem);
}
