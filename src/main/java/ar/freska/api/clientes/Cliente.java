package ar.freska.api.clientes;

import ar.freska.api.errores.ReglaDeNegocioException;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Cliente del comercio. El saldo es lo que debe (fiado). */
@Entity
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal saldo;

    protected Cliente() {
        // para JPA
    }

    public Cliente(String nombre, BigDecimal saldoInicial) {
        this.nombre = nombre;
        this.saldo = saldoInicial;
    }

    /** Regla: un cobro descuenta del saldo, tiene que ser positivo y no puede superar lo que debe. */
    public Cobro registrarCobro(BigDecimal monto, LocalDate fecha) {
        if (monto == null || monto.signum() <= 0) {
            throw new ReglaDeNegocioException("El monto del cobro tiene que ser mayor a cero");
        }
        if (monto.compareTo(saldo) > 0) {
            throw new ReglaDeNegocioException("El cobro supera el saldo del cliente");
        }
        saldo = saldo.subtract(monto);
        return new Cobro(this, monto, fecha);
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public BigDecimal getSaldo() { return saldo; }
}
