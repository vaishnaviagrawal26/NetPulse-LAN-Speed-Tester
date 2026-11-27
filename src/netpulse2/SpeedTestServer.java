
package netpulse2;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;

public class SpeedTestServer extends JFrame {

    private JTextArea logArea;
    private ServerSocket serverSocket;
    private boolean running = false;

    public SpeedTestServer() {

        setTitle("NetPulse - Server");
        setSize(500, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        logArea = new JTextArea();
        logArea.setEditable(false);

        JButton startButton = new JButton("Start Server");
        JButton stopButton = new JButton("Stop Server");

        startButton.addActionListener(e -> startServer());
        stopButton.addActionListener(e -> stopServer());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(startButton);
        buttonPanel.add(stopButton);

        add(new JScrollPane(logArea), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void startServer() {

        if (running) {
            log("Server is already running.");
            return;
        }

        running = true;

        new Thread(() -> {

            try {
                serverSocket = new ServerSocket(5000);
                log("Server started on port 5000.");
                log("Waiting for client...");

                while (running) {

                    Socket socket = serverSocket.accept();

                    log("Client connected: " + socket.getInetAddress());

                    handleClient(socket);

                    log("Waiting for next client...");
                }

            } catch (IOException e) {

                if (running) {
                    log("Server error: " + e.getMessage());
                }
            }

        }).start();
    }

    private void handleClient(Socket socket) {

        try (
            Socket client = socket;
            DataInputStream input = new DataInputStream(client.getInputStream());
            DataOutputStream output = new DataOutputStream(client.getOutputStream())
        ) {

            String command = input.readUTF();
            long size = input.readLong();

            byte[] buffer = new byte[8192];
            long transferred = 0;

            if (command.equals("UPLOAD")) {

                while (transferred < size) {

                    int count = input.read(
                        buffer,
                        0,
                        (int) Math.min(buffer.length, size - transferred)
                    );

                    if (count == -1) {
                        throw new IOException("Client disconnected.");
                    }

                    transferred += count;
                }

                output.writeUTF("OK");
                log("Upload received: " + size + " bytes.");

            } else if (command.equals("DOWNLOAD")) {

                while (transferred < size) {

                    int count = (int) Math.min(buffer.length, size - transferred);

                    output.write(buffer, 0, count);

                    transferred += count;
                }

                output.writeUTF("OK");
                output.flush();

                log("Download sent: " + size + " bytes.");
            }

        } catch (IOException e) {

            log("Client transfer error: " + e.getMessage());
        }
    }

    private void stopServer() {

        running = false;

        try {
            if (serverSocket != null) {
                serverSocket.close();
            }

            log("Server stopped.");

        } catch (IOException e) {
            log("Error stopping server.");
        }
    }

    private void log(String message) {

        SwingUtilities.invokeLater(() -> {
            logArea.append(message + "\n");
        });
    }
}
