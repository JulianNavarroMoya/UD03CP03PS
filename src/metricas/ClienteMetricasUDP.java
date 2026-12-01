package metricas;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;

public class ClienteMetricasUDP {

    // Dirección y puerto del servidor
    private static final String HOST = "localhost";
    private static final int PUERTO = 7070;

    // Tiempo máximo de espera de la respuesta (3 segundos)
    private static final int TIMEOUT = 3000;

    // Tamaño del buffer de recepción
    private static final int TAMANO_BUFFER = 1024;

    public static void main(String[] args) {
        // try-with-resources para cerrar el socket y la entrada de teclado
        try (DatagramSocket socket = new DatagramSocket();
             BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in))) {

            // Timeout de recepción de la respuesta
            socket.setSoTimeout(TIMEOUT);

            // Se resuelve la dirección del servidor
            InetAddress direccion = InetAddress.getByName(HOST);

            System.out.println("Cliente UDP de métricas. Servidor: " + HOST + ":" + PUERTO);
            System.out.println("Comandos: TIME, RAM, PING, SALIR");

            while (true) {
                System.out.print("Comando> ");
                String comando = teclado.readLine();

                // Fin si no hay más entrada
                if (comando == null) {
                    break;
                }
                comando = comando.trim();

                // Se ignora una línea vacía
                if (comando.isEmpty()) {
                    continue;
                }

                // SALIR termina el cliente, sin distinguir mayúsculas
                if (comando.toUpperCase().equals("SALIR")) {
                    break;
                }

                // Se envía la petición al servidor
                byte[] datos = comando.toUpperCase().getBytes();
                DatagramPacket peticion = new DatagramPacket(datos, datos.length, direccion, PUERTO);
                socket.send(peticion);
                System.out.println("Petición enviada: " + comando.toUpperCase());

                // Se espera la respuesta
                byte[] buffer = new byte[TAMANO_BUFFER];
                DatagramPacket respuesta = new DatagramPacket(buffer, buffer.length);
                try {
                    socket.receive(respuesta);
                    String texto = new String(respuesta.getData(), 0, respuesta.getLength());
                    System.out.println("Respuesta: " + texto);
                } catch (SocketTimeoutException e) {
                    System.out.println("Error: Paquete UDP perdido o servidor inalcanzable");
                }
            }
        } catch (IOException e) {
            System.err.println("Error en el cliente: " + e.getMessage());
        }
    }
}
