package metricas;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.time.OffsetDateTime;

public class ServidorMetricasUDP {

    // Puerto fijo donde escucha el servidor
    private static final int PUERTO = 7070;

    // Tamaño del buffer de recepción
    private static final int TAMANO_BUFFER = 1024;

    public static void main(String[] args) {
        // try-with-resources para cerrar el socket al terminar
        try (DatagramSocket socket = new DatagramSocket(PUERTO)) {
            System.out.println("Servidor UDP de métricas escuchando en el puerto " + PUERTO);

            // Bucle indefinido: el servidor no deja de escuchar
            while (true) {
                // Datagrama donde se recibe la petición
                byte[] buffer = new byte[TAMANO_BUFFER];
                DatagramPacket peticion = new DatagramPacket(buffer, buffer.length);
                socket.receive(peticion);

                // Se interpreta el payload como String
                String comando = new String(peticion.getData(), 0, peticion.getLength()).trim();
                System.out.println("Petición de " + peticion.getAddress() + ":" + peticion.getPort()
                        + " -> " + comando.toUpperCase());

                // Se calcula la respuesta según el comando
                String respuesta = responder(comando);

                // La respuesta se envía como un nuevo datagrama al origen
                byte[] datos = respuesta.getBytes();
                DatagramPacket envio = new DatagramPacket(datos, datos.length,
                        peticion.getAddress(), peticion.getPort());
                socket.send(envio);
            }
        } catch (IOException e) {
            System.err.println("Error en el servidor: " + e.getMessage());
        }
    }

    // Devuelve la respuesta del comando, sin distinguir mayúsculas
    private static String responder(String comando) {
        String comandoMayusculas = comando.toUpperCase();

        if (comandoMayusculas.equals("TIME")) {
            // Fecha y hora actual en formato ISO-8601
            return OffsetDateTime.now().toString();
        } else if (comandoMayusculas.equals("RAM")) {
            Runtime runtime = Runtime.getRuntime();
            long libre = runtime.freeMemory();
            long instalada = runtime.totalMemory();
            long maxima = runtime.maxMemory();
            return "RAM libre=" + (libre / (1024 * 1024)) + " MB (" + libre + " bytes)"
                    + "; instalada=" + (instalada / (1024 * 1024)) + " MB (" + instalada + " bytes)"
                    + "; maxima=" + (maxima / (1024 * 1024)) + " MB (" + maxima + " bytes)";
        } else if (comandoMayusculas.equals("PING")) {
            return "PONG";
        } else {
            return "ERROR: COMANDO_DESCONOCIDO";
        }
    }
}
