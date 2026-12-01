# Caso práctico 3: Servidor UDP de Métricas de Sistema y Tiempo

Servidor y cliente UDP en Java (proyecto IntelliJ, sin Maven).

- Servidor: `metricas.ServidorMetricasUDP`, escucha en el puerto **7070**.
- Cliente: `metricas.ClienteMetricasUDP`, envía comandos al servidor.

## Comandos y respuestas

Los comandos **no distinguen mayúsculas ni minúsculas** (`TIME`, `Time` y `time` son equivalentes).

| Comando | Respuesta |
|---|---|
| `TIME` | Fecha y hora actual en formato ISO-8601, obtenida con `OffsetDateTime.now().toString()`. Ejemplo: `2026-11-17T09:43:30.651773+01:00` |
| `RAM` | Memoria libre, instalada y máxima del sistema (ver formato abajo) |
| `PING` | `PONG` |
| Cualquier otro | `ERROR: COMANDO_DESCONOCIDO` |

### Formato exacto de `RAM`

```
RAM libre=<MB> MB (<bytes> bytes); instalada=<MB> MB (<bytes> bytes); maxima=<MB> MB (<bytes> bytes)
```

- Los valores en bytes proceden de `Runtime.getRuntime().freeMemory()`, `totalMemory()` y `maxMemory()`.
- Los megabytes se calculan con división entera: `bytes / (1024 * 1024)`.
- Los campos se separan con `"; "` (punto y coma seguido de un espacio).
- Ejemplo:

```
RAM libre=26 MB (27580200 bytes); instalada=30 MB (31457280 bytes); maxima=4096 MB (4294967296 bytes)
```

### Formato exacto de `TIME`

Fecha y hora ISO-8601 con offset de la zona horaria local, por ejemplo:

```
2026-11-17T09:43:30.651773+01:00
```

El número de decimales de segundo puede variar según el instante.

### Comando desconocido

```
ERROR: COMANDO_DESCONOCIDO
```

## Cliente

- Muestra `Comando> ` y espera una línea de teclado.
- Muestra `Petición enviada: <COMANDO>` antes de la respuesta.
- Espera la respuesta con un timeout de **3000 ms** (`DatagramSocket.setSoTimeout(3000)`).
- Si no llega respuesta en 3 segundos muestra:

```
Error: Paquete UDP perdido o servidor inalcanzable
```

- `SALIR` (en cualquier combinación de mayúsculas) termina el cliente.
- Los comandos desconocidos **se envían igualmente** al servidor, que responde con
  `ERROR: COMANDO_DESCONOCIDO`. Así se reproduce el ejemplo de ejecución del enunciado.

## Ejecución

Desde la raíz del proyecto:

```
javac -d out src/metricas/ServidorMetricasUDP.java src/metricas/ClienteMetricasUDP.java
java -cp out metricas.ServidorMetricasUDP
java -cp out metricas.ClienteMetricasUDP
```

En IntelliJ IDEA basta con ejecutar cada clase desde su método `main`.
