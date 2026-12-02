package ar.freska.api.clientes;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
public class Cobro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Cliente cliente;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal monto;

    @Column(nullable = false)
    private LocalDate fecha;

    protected Cobro() {
        // para JPA
    }

    Cobro(Cliente cliente, BigDecimal monto, LocalDate fecha) {
        this.cliente = cliente;
        this.monto = monto;
        this.fecha = fecha;
    }

    public Long getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public BigDecimal getMonto() { return monto; }
    public LocalDate getFecha() { return fecha; }
}
