package br.edu.dac.manager.api;

import br.edu.dac.manager.api.dto.ClienteRequest;
import br.edu.dac.manager.api.dto.ClienteResponse;
import br.edu.dac.manager.business.ClienteService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Camada API: HTTP/JSON na entrada, delega tudo para a camada business. */
@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService service;

    public ClienteController(ClienteService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClienteResponse cadastrar(@RequestBody ClienteRequest req) {
        return ClienteResponse.de(service.cadastrar(req.nome(), req.email(), req.cpf()));
    }

    @GetMapping
    public List<ClienteResponse> listar() {
        return service.listar().stream().map(ClienteResponse::de).toList();
    }

    @GetMapping("/{id}")
    public ClienteResponse buscar(@PathVariable long id) {
        return ClienteResponse.de(service.buscar(id));
    }
}
