package ar.freska.api.clientes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ar.freska.api.errores.ReglaDeNegocioException;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Pruebas unitarias de la regla de cobro, sin Spring ni base de datos. */
class ClienteTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 1);

    @Test
    void unCobroDescuentaDelSaldo() {
        Cliente cliente = new Cliente("Almacén Don Pepe", new BigDecimal("10000"));

        Cobro cobro = cliente.registrarCobro(new BigDecimal("4000"), HOY);

        assertThat(cliente.getSaldo()).isEqualByComparingTo("6000");
        assertThat(cobro.getMonto()).isEqualByComparingTo("4000");
        assertThat(cobro.getFecha()).isEqualTo(HOY);
    }

    @Test
    void sePuedeCobrarElSaldoCompleto() {
        Cliente cliente = new Cliente("Almacén Don Pepe", new BigDecimal("10000"));

        cliente.registrarCobro(new BigDecimal("10000"), HOY);

        assertThat(cliente.getSaldo()).isEqualByComparingTo("0");
    }

    @Test
    void noSePuedeCobrarMasDeLoQueDebe() {
        Cliente cliente = new Cliente("Almacén Don Pepe", new BigDecimal("10000"));

        assertThatThrownBy(() -> cliente.registrarCobro(new BigDecimal("12000"), HOY))
                .isInstanceOf(ReglaDeNegocioException.class)
                .hasMessage("El cobro supera el saldo del cliente");
        assertThat(cliente.getSaldo()).isEqualByComparingTo("10000");
    }

    @Test
    void elCobroTieneQueSerPositivo() {
        Cliente cliente = new Cliente("Almacén Don Pepe", new BigDecimal("10000"));

        assertThatThrownBy(() -> cliente.registrarCobro(BigDecimal.ZERO, HOY))
                .isInstanceOf(ReglaDeNegocioException.class);
    }
}
