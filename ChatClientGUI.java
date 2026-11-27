
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;

public class ChatClientGUI extends JFrame {

    private JTextField hostField;
    private JTextField portField;
    private JTextField usernameField;
    private JTextField messageField;

    private JComboBox<String> protocolBox;

    private JTextArea chatArea;

    private JButton connectButton;
    private JButton disconnectButton;
    private JButton sendButton;
    private JButton clearButton;

    private Socket socket;
    private BufferedReader input;
    private PrintWriter output;

    private Thread receiverThread;

    public ChatClientGUI() {

        setTitle("Java TCP Chat Client");
        setSize(650, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createInterface();

        setVisible(true);
    }

    private void createInterface() {

        JPanel topPanel = new JPanel(new GridLayout(2, 4, 5, 5));

        hostField = new JTextField("localhost");
        portField = new JTextField("5000");
        usernameField = new JTextField();

        protocolBox = new JComboBox<>(
                new String[]{"TCP"});

        topPanel.add(new JLabel("Host:"));
        topPanel.add(new JLabel("Port:"));
        topPanel.add(new JLabel("Username:"));
        topPanel.add(new JLabel("Protocol:"));

        topPanel.add(hostField);
        topPanel.add(portField);
        topPanel.add(usernameField);
        topPanel.add(protocolBox);

        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);

        JScrollPane scrollPane =
                new JScrollPane(chatArea);

        connectButton = new JButton("Connect");
        disconnectButton = new JButton("Disconnect");
        sendButton = new JButton("Send");
        clearButton = new JButton("Clear");

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(connectButton);
        buttonPanel.add(disconnectButton);
        buttonPanel.add(sendButton);
        buttonPanel.add(clearButton);

        messageField = new JTextField();

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(messageField, BorderLayout.CENTER);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        connectButton.addActionListener(e -> connect());
        disconnectButton.addActionListener(e -> disconnect());
        sendButton.addActionListener(e -> sendMessage());
        clearButton.addActionListener(e -> chatArea.setText(""));

        messageField.addActionListener(e -> sendMessage());

        disconnectButton.setEnabled(false);
        sendButton.setEnabled(false);
    }

    private void connect() {

        String host = hostField.getText().trim();
        String username = usernameField.getText().trim();

        if (host.isEmpty() ||
                !portField.getText().trim().matches("\\d{1,5}") ||
                username.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this, "Enter valid host, port and username.");
            return;
        }

        int port = Integer.parseInt(portField.getText().trim());

        if (port < 1 || port > 65535 ||
                !username.matches("[a-zA-Z0-9_]{3,20}")) {

            JOptionPane.showMessageDialog(
                    this, "Invalid port or username.");
            return;
        }

        connectButton.setEnabled(false);

        new Thread(() -> {

            try {

                Socket newSocket = new Socket(host, port);

                BufferedReader newInput = new BufferedReader(
                        new InputStreamReader(
                                newSocket.getInputStream()));

                PrintWriter newOutput = new PrintWriter(
                        newSocket.getOutputStream(), true);

                synchronized (this) {
                    socket = newSocket;
                    input = newInput;
                    output = newOutput;
                }

                output.println("JOIN " + username);

                SwingUtilities.invokeLater(() -> {

                    chatArea.append("Connecting to server...\n");
                    disconnectButton.setEnabled(true);
                    sendButton.setEnabled(true);
                });

                receiveMessages();

            } catch (IOException e) {

                SwingUtilities.invokeLater(() -> {
                    chatArea.append("Connection failed: "
                            + e.getMessage() + "\n");
                    connectButton.setEnabled(true);
                });
            }

        }).start();
    }

    private void receiveMessages() {

        try {

            String message;

            while ((message = input.readLine()) != null) {

                final String received = message;

                SwingUtilities.invokeLater(() -> {
                    chatArea.append(received + "\n");
                });
            }

        } catch (IOException e) {

            SwingUtilities.invokeLater(() -> {
                chatArea.append("Connection closed.\n");
            });

        } finally {

            closeConnection();
        }
    }

    private void sendMessage() {

        if (output == null || socket == null ||
                socket.isClosed()) {
            return;
        }

        String message = messageField.getText().trim();

        if (message.isEmpty()) {
            return;
        }

        if (message.equalsIgnoreCase("QUIT")) {
            disconnect();
            return;
        }

        if (message.equalsIgnoreCase("USERS")) {
            output.println("USERS");
        }

        else if (message.regionMatches(
                true, 0, "MSG ", 0, 4)) {

            output.println(message);
        }

        else {
            output.println("MSG " + message);
        }

        messageField.setText("");
    }

    private void disconnect() {

        PrintWriter currentOutput = output;

        if (currentOutput != null) {
            currentOutput.println("QUIT");
        }

        closeConnection();
    }

    private void closeConnection() {

        Socket currentSocket;

        synchronized (this) {
            currentSocket = socket;
            socket = null;
            input = null;
            output = null;
        }

        try {
            if (currentSocket != null) {
                currentSocket.close();
            }
        } catch (IOException e) {
            System.out.println("Closing error.");
        }

        SwingUtilities.invokeLater(() -> {
            connectButton.setEnabled(true);
            disconnectButton.setEnabled(false);
            sendButton.setEnabled(false);
        });
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
                new ChatClientGUI());
    }
}

