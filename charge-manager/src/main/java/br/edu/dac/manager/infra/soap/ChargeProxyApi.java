package br.edu.dac.manager.infra.soap;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;

/** Cópia do contrato SOAP do Charge Proxy. O targetNamespace deve ser idêntico. */
@WebService(name = "ChargeProxy", targetNamespace = "http://dac.edu.br/chargeproxy")
public interface ChargeProxyApi {

    @WebMethod(operationName = "ping")
    @WebResult(name = "mensagem")
    String ping(@WebParam(name = "origem") String origem);
}
