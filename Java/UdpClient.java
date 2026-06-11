import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class
UdpClient {

    public static void main(String[] args) throws Exception {

        if (args.length != 2) {

            System.out.println(
                    "Usage: java UdpClient <name> <port>"
            );

            return;
        }

        Map<String, String> registry = new ConcurrentHashMap<>();

        String ownName = args[0];
        int ownPort = Integer.parseInt(args[1]);

        DatagramSocket socket =
                new DatagramSocket(ownPort);

        System.out.println("UDP gestartet:");
        System.out.println("Name: " + ownName);
        System.out.println("Port: " + ownPort);

        // =====================================================
        // RECEIVER THREAD
        // =====================================================

        Thread receiver = new Thread(() -> {

            byte[] buffer = new byte[4096];

            while (true) {

                try {

                    DatagramPacket packet =
                            new DatagramPacket(
                                    buffer,
                                    buffer.length
                            );

                    socket.receive(packet);

                    String message = new String(
                            packet.getData(),
                            0,
                            packet.getLength(),
                            "UTF-8"
                    );

                    System.out.println(
                            "\nEmpfangen von "
                                    + packet.getAddress()
                                    .getHostAddress()
                                    + ":"
                                    + packet.getPort()
                    );

                    System.out.println(message);

                    System.out.print("> ");

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

        receiver.start();

        BufferedReader keyboard =
                new BufferedReader(
                        new InputStreamReader(System.in)
                );

        // =====================================================
        // INPUT LOOP
        // =====================================================

        while (true) {

            System.out.print("> ");

            String input = keyboard.readLine();

            // =================================================
            // SEND
            // =================================================

            if (input.startsWith("send ")) {

                String[] parts =
                        input.split(" ", 4);

                if (parts.length != 4) {

                    System.out.println(
                            "Usage: send <ip> <port> <message>"
                    );

                    continue;
                }

                String ip = parts[1];

                int port =
                        Integer.parseInt(parts[2]);

                String message = parts[3];

                String finalMessage =
                        ownName + ": " + message;

                byte[] data =
                        finalMessage.getBytes("UTF-8");

                DatagramPacket packet =
                        new DatagramPacket(
                                data,
                                data.length,
                                InetAddress.getByName(ip),
                                port
                        );

                socket.send(packet);
            }

            // =================================================
            // REGISTER
            // =================================================
            else if (input.startsWith("register ")) {

                String[] parts = input.split(" ", 4);

                if (parts.length != 4) {
                    System.out.println("Usage: register <name> <ip> <port>");
                    continue;
                }

                String name = parts[1];
                String ip = parts[2];
                String port = parts[3];

                registry.put(name, ip + ":" + port);

                System.out.println("Registriert: " + name + " -> " + ip + ":" + port);
            }

            // CLIENT LIST
            else if (input.equals("clientlist")) {

                if (registry.isEmpty()) {
                    System.out.println("Keine Clients registriert.");
                } else {
                    System.out.println("Registrierte Clients:");

                    for (Map.Entry<String, String> entry : registry.entrySet()) {
                        System.out.println("- " + entry.getKey() + " -> " + entry.getValue());
                    }
                }
            }

            // SEND ALL
            else if (input.startsWith("sendall ")) {

                String message = input.substring(8);

                if (registry.isEmpty()) {
                    System.out.println("Keine Clients registriert.");
                    continue;
                }

                String finalMessage = ownName + " (broadcast): " + message;
                byte[] data = finalMessage.getBytes("UTF-8");

                for (Map.Entry<String, String> entry : registry.entrySet()) {

                    try {
                        String value = entry.getValue(); // ip:port
                        String[] parts = value.split(":");

                        String ip = parts[0];
                        int port = Integer.parseInt(parts[1]);

                        DatagramPacket packet = new DatagramPacket(
                                data,
                                data.length,
                                InetAddress.getByName(ip),
                                port
                        );

                        socket.send(packet);

                    } catch (Exception e) {
                        System.out.println("Fehler beim Senden an " + entry.getKey());
                        e.printStackTrace();
                    }
                }

                System.out.println("Nachricht an alle Clients gesendet.");
            }

            // =================================================
            // EXIT
            // =================================================

            else if (input.equals("exit")) {

                socket.close();

                System.exit(0);
            }

            // =================================================
            // HELP
            // =================================================

            else {

                System.out.println("Befehle:");
                System.out.println("send <ip> <port> <message>");
                System.out.println("register <name> <ip> <port>");
                System.out.println("clientlist");
                System.out.println("sendall <message>");
                System.out.println("exit");
            }
        }
    }
}