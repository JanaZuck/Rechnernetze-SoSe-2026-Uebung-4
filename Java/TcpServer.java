import java.io.*;
import java.net.*;
import java.util.Arrays;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

// =========================================================
// CLIENT HANDLER
// =========================================================

class ClientHandler {

    String name;
    Socket socket;
    BufferedReader in;
    PrintWriter out;

    ClientHandler(
            String name,
            Socket socket,
            BufferedReader in,
            PrintWriter out
    ) {
        this.name = name;
        this.socket = socket;
        this.in = in;
        this.out = out;
    }
}

// =========================================================
// TCP SERVER
// =========================================================

public class TcpServer {

    private static class DiceGame {
        String player1;
        String player2;
    }

    private static DiceGame currentGame = null;

    private static int rollDice() {
        return new Random().nextInt(6) + 1;
    }

    private static void startGame(String p1, String p2) {

        int[] p1rolls = {rollDice(), rollDice()};
        int[] p2rolls = {rollDice(), rollDice()};

        int sum1 = p1rolls[0] + p1rolls[1];
        int sum2 = p2rolls[0] + p2rolls[1];

        String result1;
        String result2;

        if (sum1 > sum2) {
            result1 = "GEWONNEN";
            result2 = "VERLOREN";
        } else if (sum2 > sum1) {
            result1 = "VERLOREN";
            result2 = "GEWONNEN";
        } else {
            result1 = "UNENTSCHIEDEN";
            result2 = "UNENTSCHIEDEN";
        }

        clients.get(p1).out.println(
                "SPIEL ENDE\n" +
                        "Deine Würfe: " + Arrays.toString(p1rolls) +
                        " Summe: " + sum1 +
                        "\nErgebnis: " + result1
        );

        clients.get(p2).out.println(
                "SPIEL ENDE\n" +
                        "Deine Würfe: " + Arrays.toString(p2rolls) +
                        " Summe: " + sum2 +
                        "\nErgebnis: " + result2
        );

        currentGame = null;
    }

    private static final Map<String, ClientHandler> clients =
            new ConcurrentHashMap<>();

    public static void main(String[] args) {

        start(5000);
    }

    public static void start(int port) {

        try (ServerSocket serverSocket =
                     new ServerSocket(port)) {

            System.out.println(
                    "TCP Server läuft auf Port " + port
            );

            while (true) {

                Socket socket = serverSocket.accept();

                new Thread(() ->
                        handle(socket)
                ).start();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void clientList() {
        System.out.println("CLIENT LIST");

        if (clients.isEmpty()) {
            System.out.println("Keine Clients verbunden.");
            return;
        }

        for (String name : clients.keySet()) {
            System.out.println("- " + name);
        }
    }

    private static void sendAll(String sender, String message) {

        for (ClientHandler client : clients.values()) {
            client.out.println(sender + ": " + message);
        }
    }

    // =====================================================
    // CLIENT THREAD
    // =====================================================

    private static void handle(Socket socket) {

        String name = null;

        try (

                BufferedReader in = new BufferedReader(
                        new InputStreamReader(
                                socket.getInputStream()
                        )
                );

                PrintWriter out = new PrintWriter(
                        socket.getOutputStream(),
                        true
                )

        ) {

            // =================================================
            // REGISTRIERUNG
            // =================================================

            while (true) {

                out.println("register <name>");

                String reg = in.readLine();

                if (reg == null) {
                    socket.close();
                    return;
                }

                String[] parts = reg.split(" ");

                // =============================================
                // FORMAT PRÜFEN
                // =============================================

                if (parts.length != 2 ||
                        !parts[0].equalsIgnoreCase("register")) {

                    out.println(
                            "Erwartet: register <name>"
                    );

                    continue;
                }

                name = parts[1];

                // =============================================
                // NAME SCHON VERGEBEN
                // =============================================

                if (clients.containsKey(name)) {

                    out.println(
                            "Name bereits vergeben!"
                    );

                    continue;
                }

                break;
            }

            // =================================================
            // CLIENT REGISTRIEREN
            // =================================================

            ClientHandler handler =
                    new ClientHandler(
                            name,
                            socket,
                            in,
                            out
                    );

            clients.put(name, handler);

            System.out.println(name + " connected");

            for (ClientHandler c : clients.values()) {
                if (!c.name.equals(name)) {
                    c.out.println("SERVER: " + name + " hat den Chat betreten");
                }
            }

            // =================================================
            // MESSAGE LOOP
            // =================================================

            String msg;

            while ((msg = in.readLine()) != null) {

                System.out.println(name + ": " + msg);

                if (msg.equals("lientlist")) {

                    clientList();

                    out.println("Verbundene Clients: " + clients.keySet());

                    continue;
                }

                if (msg.startsWith("dice invite ")) {

                    String target = msg.substring(12).trim();

                    if (!clients.containsKey(target)) {
                        out.println("Client nicht gefunden.");
                        continue;
                    }

                    if (currentGame != null) {
                        out.println("Es läuft bereits ein Spiel.");
                        continue;
                    }

                    currentGame = new DiceGame();
                    currentGame.player1 = name;
                    currentGame.player2 = target;

                    clients.get(target).out.println(
                            "SPIELANFRAGE: " + name + " lädt dich zu einem Würfelspiel ein. Antworte mit dice join oder dice decline"
                    );

                    out.println("Einladung gesendet an " + target);

                    continue;
                }
                else if (msg.equals("dice join")) {

                    if (currentGame == null || !name.equals(currentGame.player2)) {
                        out.println("Keine aktive Einladung für dich.");
                        continue;
                    }

                    startGame(currentGame.player1, currentGame.player2);
                    continue;
                }
                else if (msg.equals("dice decline")) {

                    if (currentGame == null || !name.equals(currentGame.player2)) {
                        out.println("Keine aktive Einladung für dich.");
                        continue;
                    }

                    String inviter = currentGame.player1;

                    clients.get(inviter).out.println("Spiel wurde abgelehnt von " + name);
                    clients.get(currentGame.player2).out.println("Du hast das Spiel abgelehnt.");

                    currentGame = null;

                    continue;
                }

                // =============================================
                // SEND
                // =============================================

                if (msg.startsWith("send ")) {

                    String[] parts =
                            msg.split(" ", 3);

                    if (parts.length == 3) {

                        String target = parts[1];
                        String text = parts[2];

                        if (clients.containsKey(target)) {

                            clients.get(target).out.println(
                                    name + ": " + text
                            );
                        }
                    }
                }
                else if (msg.startsWith("sendall ")) {

                    String text = msg.substring(8);

                    sendAll(name, text);

                    continue;
                }
            }

        } catch (Exception e) {

            System.out.println(name + " disconnected");

        } finally {

            // =================================================
            // DISCONNECT
            // =================================================

            if (name != null) {

                clients.remove(name);

                System.out.println(
                        "Removed: " + name
                );

                for (ClientHandler c : clients.values()) {
                    c.out.println("SERVER: " + name + " hat den Chat verlassen");
                }

            }

            try {
                socket.close();
            } catch (IOException ignored) {}
        }
    }
}