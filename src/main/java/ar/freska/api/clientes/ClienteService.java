package ar.freska.api.clientes;

import ar.freska.api.errores.NoEncontradoException;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClienteService {

    private final ClienteRepository clientes;
    private final CobroRepository cobros;
    private final Clock reloj;

    public ClienteService(ClienteRepository clientes, CobroRepository cobros) {
        this.clientes = clientes;
        this.cobros = cobros;
        this.reloj = Clock.systemDefaultZone();
    }

    @Transactional
    public Cliente crear(String nombre, BigDecimal saldoInicial) {
        return clientes.save(new Cliente(nombre, saldoInicial));
    }

    @Transactional(readOnly = true)
    public Cliente buscar(Long id) {
        return clientes.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe el cliente " + id));
    }

    @Transactional
    public Cobro registrarCobro(Long clienteId, BigDecimal monto) {
        Cliente cliente = buscar(clienteId);
        Cobro cobro = cliente.registrarCobro(monto, LocalDate.now(reloj));
        return cobros.save(cobro);
    }

    @Transactional(readOnly = true)
    public List<Cobro> cobrosDe(Long clienteId) {
        buscar(clienteId);
        return cobros.findByClienteIdOrderByFechaAscIdAsc(clienteId);
    }
}
