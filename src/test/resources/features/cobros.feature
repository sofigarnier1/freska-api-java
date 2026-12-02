# language: es
Característica: Cobros a clientes con fiado
  Como dueño del comercio
  quiero registrar lo que me pagan los clientes
  para saber cuánto me sigue debiendo cada uno

  Antecedentes:
    Dado un cliente "Almacén Don Pepe" con saldo de $10000

  Escenario: Un cobro parcial descuenta del saldo
    Cuando registro un cobro de $4000
    Entonces la respuesta es 201
    Y el saldo del cliente queda en $6000
    Y el cliente tiene 1 cobro registrado

  Escenario: Dos cobros seguidos se acumulan
    Cuando registro un cobro de $4000
    Y registro un cobro de $3500
    Entonces el saldo del cliente queda en $2500
    Y el cliente tiene 2 cobros registrados

  Escenario: Se puede cancelar toda la deuda
    Cuando registro un cobro de $10000
    Entonces la respuesta es 201
    Y el saldo del cliente queda en $0

  Escenario: No se puede cobrar más de lo que debe
    Cuando registro un cobro de $12000
    Entonces la respuesta es 422
    Y el mensaje de error dice "El cobro supera el saldo del cliente"
    Y el saldo del cliente queda en $10000
    Y el cliente tiene 0 cobros registrados

  Esquema del escenario: Montos inválidos se rechazan
    Cuando registro un cobro de $<monto>
    Entonces la respuesta es 400
    Y el saldo del cliente queda en $10000

    Ejemplos:
      | monto |
      | 0     |
      | -500  |
