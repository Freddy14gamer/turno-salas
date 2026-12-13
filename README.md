# Turno | Reservas de salas de estudio

Dos grupos pueden ver el mismo horario disponible en una biblioteca. Turno deja que solo uno confirme y entrega un comprobante para que pueda liberar la sala sin publicar datos personales.

**Java 27 · Spring Boot 4.2 · JPA · H2 · API REST**

## Ejecutar

Con JDK 27 y Maven 3.9, ejecuta `mvn verify` y luego `java -jar target/turno-salas.jar`. La API escucha en el puerto 8082 y guarda los turnos en `data/`.

## Reservar y cancelar

Las salas A, B y C ofrecen bloques de una hora entre las 08:00 y las 20:00 de Lima. Se admiten reservas desde el siguiente bloque futuro hasta 30 días después de hoy.

```sh
api=http://127.0.0.1:8082/api
dia=$(python3 -c 'from datetime import date,timedelta;print(date.today()+timedelta(days=2))')
curl "$api/availability?room=A&date=$dia"
curl -i -X POST "$api/bookings?room=A&date=$dia&hour=15"
```

Recibirás HTTP 201 con un campo `ticket`. Repite la solicitud para comprobar el conflicto 409. Copia el valor del comprobante y ejecuta lo siguiente.

```sh
curl -i -X DELETE "$api/bookings" -H 'X-Booking-Ticket: REEMPLAZAR_POR_TICKET'
curl "$api/availability?room=A&date=$dia"
```

El código 204 confirma la cancelación y la hora 15 vuelve a estar disponible. Un comprobante desconocido da 404.

## Diseño y límites

- [Schedule](src/main/java/dev/freddy/turno/Schedule.java) aplica el calendario y las ventanas de reserva. La disponibilidad es una instantánea.
- [Booking](src/main/java/dev/freddy/turno/Booking.java) exige una combinación única de sala, día y hora en la base de datos, incluso si llegan dos solicitudes simultáneas.
- [Pruebas](src/test/java/dev/freddy/turno/ScheduleTest.java) verifican aislamiento entre salas, conflictos, fechas inválidas y cancelación.

Prototipo local. Quien conoce el comprobante puede cancelar. Evita compartirlo. Para un despliegue multiusuario harían falta identidad, cuotas y recuperación del comprobante.

## Integración continua

El archivo [docs/tests.yml](docs/tests.yml) contiene un flujo opcional para GitHub Actions. Para activarlo, muévelo a `.github/workflows/tests.yml`.
