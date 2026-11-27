
import java.io.*;
import java.net.*;
import java.util.Map;
import java.util.concurrent.*;

public class ChatServer {

    private static final int PORT = 5000;
    private static final int MAX_CLIENTS = 20;

    // Thread-safe collection of connected clients
    private static final ConcurrentHashMap<String, ClientHandler> clients =
            new ConcurrentHashMap<String, ClientHandler>();

    // Fixed thread pool
    private static final ExecutorService pool =
            Executors.newFixedThreadPool(MAX_CLIENTS);

    public static void main(String[] args) {

        System.out.println("================================");
        System.out.println("     TCP CHAT SERVER");
        System.out.println("================================");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            System.out.println("Server started on port: " + PORT);
            System.out.println("Waiting for clients...");

            while (true) {

                Socket socket = serverSocket.accept();

                System.out.println("New connection: "
                        + socket.getInetAddress());

                ClientHandler handler = new ClientHandler(socket);

                try {
                    pool.execute(handler);
                } catch (RejectedExecutionException e) {
                    System.out.println("Server is busy. Connection rejected.");
                    socket.close();
                }
            }

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());

        } finally {
            pool.shutdown();
        }
    }

    // Send a message to all connected clients
    public static void broadcast(String message) {

        for (ClientHandler client : clients.values()) {
            client.sendMessage(message);
        }
    }

    // Return the list of online users
    public static String getUsers() {

        StringBuilder users = new StringBuilder("ONLINE USERS: ");

        for (String username : clients.keySet()) {
            users.append(username).append(" ");
        }

        return users.toString();
    }

    // Handle one client
    static class ClientHandler implements Runnable {

        private final Socket socket;
        private BufferedReader input;
        private PrintWriter output;
        private String username;
        private boolean registered = false;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        // Send message safely
        public synchronized void sendMessage(String message) {
            if (output != null) {
                output.println(message);
            }
        }

        @Override
        public void run() {

            try {

                input = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));

                output = new PrintWriter(
                        socket.getOutputStream(), true);

                // First command must be JOIN
                String joinCommand = input.readLine();

                if (joinCommand == null ||
                        !joinCommand.startsWith("JOIN ")) {
                    sendMessage("ERROR: First command must be JOIN username");
                    return;
                }

                username = joinCommand.substring(5).trim();

                // Validate username
                if (!username.matches("[a-zA-Z0-9_]{3,20}")) {
                    sendMessage("ERROR: Username must contain 3-20 letters, numbers or underscores.");
                    return;
                }

                // Prevent duplicate usernames
                ClientHandler existing = clients.putIfAbsent(username, this);

                if (existing != null) {
                    sendMessage("ERROR: Username already exists.");
                    return;
                }

                registered = true;

                sendMessage("WELCOME: You joined as " + username);

                System.out.println(username + " joined the chat.");

                broadcast("SERVER: " + username + " joined the chat.");

                // Read client commands
                String message;

                while ((message = input.readLine()) != null) {

                    if (message.equals("QUIT")) {
                        sendMessage("SERVER: Goodbye!");
                        break;
                    }

                    else if (message.equals("USERS")) {
                        sendMessage(getUsers());
                    }

                    else if (message.startsWith("MSG ")) {

                        String text = message.substring(4).trim();

                        if (!text.isEmpty()) {
                            broadcast("[" + username + "]: " + text);
                        } else {
                            sendMessage("ERROR: Message cannot be empty.");
                        }
                    }

                    else {
                        sendMessage("ERROR: Unknown command.");
                    }
                }

            } catch (IOException e) {

                System.out.println("Connection error for "
                        + username + ": " + e.getMessage());

            } finally {

                // Remove disconnected client safely
                if (registered) {
                    clients.remove(username, this);

                    System.out.println(username + " disconnected.");

                    broadcast("SERVER: " + username + " left the chat.");
                }

                try {
                    socket.close();
                } catch (IOException e) {
                    System.out.println("Socket closing error.");
                }
            }
        }
    }
}
