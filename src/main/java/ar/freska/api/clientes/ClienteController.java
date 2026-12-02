package ar.freska.api.clientes;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/clientes")
public class ClienteController {

    public record NuevoCliente(@NotBlank String nombre, @NotNull @PositiveOrZero BigDecimal saldoInicial) {}
    public record NuevoCobro(@NotNull @Positive BigDecimal monto) {}
    public record ClienteDto(Long id, String nombre, BigDecimal saldo) {
        static ClienteDto de(Cliente c) { return new ClienteDto(c.getId(), c.getNombre(), c.getSaldo()); }
    }
    public record CobroDto(Long id, BigDecimal monto, LocalDate fecha) {
        static CobroDto de(Cobro c) { return new CobroDto(c.getId(), c.getMonto(), c.getFecha()); }
    }

    private final ClienteService servicio;

    public ClienteController(ClienteService servicio) {
        this.servicio = servicio;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClienteDto crear(@Valid @RequestBody NuevoCliente pedido) {
        return ClienteDto.de(servicio.crear(pedido.nombre(), pedido.saldoInicial()));
    }

    @GetMapping("/{id}")
    public ClienteDto ver(@PathVariable Long id) {
        return ClienteDto.de(servicio.buscar(id));
    }

    @PostMapping("/{id}/cobros")
    @ResponseStatus(HttpStatus.CREATED)
    public CobroDto cobrar(@PathVariable Long id, @Valid @RequestBody NuevoCobro pedido) {
        return CobroDto.de(servicio.registrarCobro(id, pedido.monto()));
    }

    @GetMapping("/{id}/cobros")
    public List<CobroDto> cobros(@PathVariable Long id) {
        return servicio.cobrosDe(id).stream().map(CobroDto::de).toList();
    }
}
