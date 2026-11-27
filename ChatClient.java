
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ChatClient {

    public static void main(String[] args) {

        String host = "localhost";
        int port = 5000;

        try (
            Socket socket = new Socket(host, port);

            BufferedReader input = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            PrintWriter output = new PrintWriter(
                    socket.getOutputStream(), true);

            Scanner scanner = new Scanner(System.in)
        ) {

            System.out.println("================================");
            System.out.println("       TCP CHAT CLIENT");
            System.out.println("================================");

            System.out.print("Enter username: ");
            String username = scanner.nextLine().trim();

            // Send JOIN command
            output.println("JOIN " + username);

            // Receive server response in a separate thread
            Thread receiver = new Thread(() -> {

                try {
                    String response;

                    while ((response = input.readLine()) != null) {
                        System.out.println("\n" + response);
                        System.out.print("> ");
                    }

                    System.out.println("\nServer disconnected.");

                } catch (IOException e) {
                    System.out.println("\nConnection closed.");
                }
            });

            receiver.setDaemon(true);
            receiver.start();

            System.out.println("\nCommands:");
            System.out.println("MSG Hello       - Send a message");
            System.out.println("USERS           - Show online users");
            System.out.println("QUIT            - Leave chat");

            while (true) {

                String command = scanner.nextLine().trim();

                if (command.equalsIgnoreCase("QUIT")) {
                    output.println("QUIT");
                    break;
                }

                else if (command.equalsIgnoreCase("USERS")) {
                    output.println("USERS");
                }

                else if (command.regionMatches(
                        true, 0, "MSG ", 0, 4)) {

                    output.println("MSG " + command.substring(4));
                }

                else {
                    System.out.println(
                            "Invalid command. Use MSG, USERS or QUIT.");
                }
            }

            System.out.println("You left the chat.");

        } catch (UnknownHostException e) {

            System.out.println("Server host not found.");

        } catch (ConnectException e) {

            System.out.println("Cannot connect. Start the server first.");

        } catch (IOException e) {

            System.out.println("Network error: " + e.getMessage());
        }
    }
}

