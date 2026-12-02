package ar.freska.api.bdd;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.Before;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import io.cucumber.java.es.Y;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

/** Traduce cada frase de los escenarios a pedidos HTTP contra la API. */
public class CobrosSteps {

    @Value("${local.server.port}")
    private int puerto;

    private RestClient api;
    private Long clienteId;
    private ResponseEntity<Map> ultimaRespuesta;

    @Before
    public void prepararCliente() {
        api = RestClient.builder()
                .baseUrl("http://localhost:" + puerto)
                .defaultStatusHandler(estado -> true, (pedido, respuesta) -> { })
                .build();
    }

    @Dado("un cliente {string} con saldo de ${int}")
    public void unClienteConSaldo(String nombre, int saldo) {
        ResponseEntity<Map> respuesta = api.post().uri("/clientes")
                .body(Map.of("nombre", nombre, "saldoInicial", saldo))
                .retrieve().toEntity(Map.class);
        assertThat(respuesta.getStatusCode().value()).isEqualTo(201);
        clienteId = ((Number) respuesta.getBody().get("id")).longValue();
    }

    @Cuando("registro un cobro de ${int}")
    public void registroUnCobro(int monto) {
        ultimaRespuesta = api.post().uri("/clientes/{id}/cobros", clienteId)
                .body(Map.of("monto", monto))
                .retrieve().toEntity(Map.class);
    }

    @Entonces("la respuesta es {int}")
    public void laRespuestaEs(int codigo) {
        assertThat(ultimaRespuesta.getStatusCode().value()).isEqualTo(codigo);
    }

    @Y("el saldo del cliente queda en ${int}")
    public void elSaldoQuedaEn(int esperado) {
        Map cliente = api.get().uri("/clientes/{id}", clienteId).retrieve().body(Map.class);
        assertThat(new BigDecimal(cliente.get("saldo").toString())).isEqualByComparingTo(BigDecimal.valueOf(esperado));
    }

    @Y("el mensaje de error dice {string}")
    public void elMensajeDeErrorDice(String mensaje) {
        assertThat(ultimaRespuesta.getBody().get("error")).isEqualTo(mensaje);
    }

    @Y("el cliente tiene {int} cobro(s) registrado(s)")
    public void elClienteTieneCobros(int cantidad) {
        List lista = api.get().uri("/clientes/{id}/cobros", clienteId).retrieve().body(List.class);
        assertThat(lista).hasSize(cantidad);
    }
}
