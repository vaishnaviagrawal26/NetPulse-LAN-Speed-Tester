
package netpulse2;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;
import java.util.ArrayList;

public class SpeedTestClient extends JFrame {

    private JTextField ipField;
    private JComboBox<Integer> sizeBox;
    private JLabel resultLabel;
    private JTextArea historyArea;
    private JButton uploadButton;
    private JButton downloadButton;

    private ArrayList<Double> speeds = new ArrayList<>();
    private ArrayList<String> history = new ArrayList<>();

    private JPanel graphPanel;

    public SpeedTestClient() {

        setTitle("NetPulse - Client");
        setSize(650, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        ipField = new JTextField("127.0.0.1", 12);

        sizeBox = new JComboBox<>(
                new Integer[]{1, 5, 10, 25}
        );

        uploadButton = new JButton("Test Upload");
        downloadButton = new JButton("Test Download");

        resultLabel = new JLabel(
                "Select settings and start a test.",
                SwingConstants.CENTER
        );

        resultLabel.setFont(new Font("Arial", Font.BOLD, 18));

        JPanel settingsPanel = new JPanel();
        settingsPanel.add(new JLabel("Server IP:"));
        settingsPanel.add(ipField);
        settingsPanel.add(new JLabel("Data Size (MB):"));
        settingsPanel.add(sizeBox);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(uploadButton);
        buttonPanel.add(downloadButton);

        historyArea = new JTextArea(7, 35);
        historyArea.setEditable(false);

        JButton exportButton = new JButton("Export CSV");

        JPanel historyPanel = new JPanel(new BorderLayout());
        historyPanel.setBorder(
                BorderFactory.createTitledBorder("Test History")
        );

        historyPanel.add(
                new JScrollPane(historyArea),
                BorderLayout.CENTER
        );

        historyPanel.add(exportButton, BorderLayout.SOUTH);

        graphPanel = new JPanel() {

            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g;

                int width = getWidth();
                int height = getHeight();

                g2.setColor(Color.GRAY);
                g2.drawLine(40, height - 30, width - 10, height - 30);
                g2.drawLine(40, 10, 40, height - 30);

                g2.drawString("Speed (Mbps)", 45, 20);

                if (speeds.isEmpty()) {
                    g2.drawString(
                            "Run a test to see the graph.",
                            100, height / 2
                    );
                    return;
                }

                double maxSpeed = 1;

                for (double speed : speeds) {
                    maxSpeed = Math.max(maxSpeed, speed);
                }

                int graphWidth = width - 60;
                int graphHeight = height - 60;

                int previousX = 40;
                int previousY = height - 30;

                g2.setColor(Color.BLUE);

                for (int i = 0; i < speeds.size(); i++) {

                    int x = 40 + (i + 1) * graphWidth
                            / (speeds.size() + 1);

                    int y = height - 30
                            - (int) (speeds.get(i) / maxSpeed
                            * graphHeight);

                    g2.fillOval(x - 4, y - 4, 8, 8);

                    if (i > 0) {
                        g2.drawLine(previousX, previousY, x, y);
                    }

                    previousX = x;
                    previousY = y;
                }
            }
        };

        graphPanel.setPreferredSize(new Dimension(500, 180));
        graphPanel.setBorder(
                BorderFactory.createTitledBorder("Speed Graph")
        );

        JPanel centerPanel = new JPanel(new BorderLayout());

        centerPanel.add(resultLabel, BorderLayout.NORTH);
        centerPanel.add(graphPanel, BorderLayout.CENTER);
        centerPanel.add(historyPanel, BorderLayout.SOUTH);

        setLayout(new BorderLayout(10, 10));

        add(settingsPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        uploadButton.addActionListener(e -> runTest("UPLOAD"));
        downloadButton.addActionListener(e -> runTest("DOWNLOAD"));

        exportButton.addActionListener(e -> exportCSV());

        loadHistory();
    }

    private void runTest(String command) {

        String serverIP = ipField.getText().trim();
        int sizeMB = (Integer) sizeBox.getSelectedItem();

        if (serverIP.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter server IP.");
            return;
        }

        uploadButton.setEnabled(false);
        downloadButton.setEnabled(false);

        resultLabel.setText("Testing... Please wait.");

        new Thread(() -> {

            try {

                long totalBytes = sizeMB * 1024L * 1024L;

                try (
                    Socket socket = new Socket()
                ) {

                    socket.connect(
                            new InetSocketAddress(serverIP, 5000),
                            5000
                    );

                    socket.setSoTimeout(120000);

                    DataOutputStream output =
                            new DataOutputStream(socket.getOutputStream());

                    DataInputStream input =
                            new DataInputStream(socket.getInputStream());

                    output.writeUTF(command);
                    output.writeLong(totalBytes);

                    byte[] buffer = new byte[8192];

                    long startTime = System.nanoTime();

                    if (command.equals("UPLOAD")) {

                        long sent = 0;

                        while (sent < totalBytes) {

                            int count = (int) Math.min(
                                    buffer.length,
                                    totalBytes - sent
                            );

                            output.write(buffer, 0, count);
                            sent += count;
                        }

                        output.flush();

                        String response = input.readUTF();

                        if (!response.equals("OK")) {
                            throw new IOException("Upload failed.");
                        }

                    } else {

                        long received = 0;

                        while (received < totalBytes) {

                            int count = input.read(
                                    buffer,
                                    0,
                                    (int) Math.min(
                                            buffer.length,
                                            totalBytes - received
                                    )
                            );

                            if (count == -1) {
                                throw new IOException(
                                        "Server disconnected."
                                );
                            }

                            received += count;
                        }

                        String response = input.readUTF();

                        if (!response.equals("OK")) {
                            throw new IOException("Download failed.");
                        }
                    }

                    long endTime = System.nanoTime();

                    double seconds =
                            (endTime - startTime) / 1_000_000_000.0;

                    double speed =
                            (totalBytes * 8.0) / (seconds * 1_000_000.0);

                    String result = String.format(
                            "%.2f Mbps", speed
                    );

                    String historyEntry =
                            command + " | " + sizeMB + " MB | "
                            + result;

                    SwingUtilities.invokeLater(() -> {

                        resultLabel.setText(
                                command + " Speed: " + result
                        );

                        speeds.add(speed);
                        graphPanel.repaint();

                        history.add(historyEntry);
                        historyArea.append(historyEntry + "\n");

                        saveHistory(historyEntry);

                        uploadButton.setEnabled(true);
                        downloadButton.setEnabled(true);
                    });
                }

            } catch (Exception e) {

                SwingUtilities.invokeLater(() -> {

                    resultLabel.setText("Test failed.");

                    JOptionPane.showMessageDialog(
                            this,
                            "Connection or transfer error:\n"
                            + e.getMessage()
                    );

                    uploadButton.setEnabled(true);
                    downloadButton.setEnabled(true);
                });
            }

        }).start();
    }

    private void saveHistory(String entry) {

        try (FileWriter writer =
                     new FileWriter("netpulse-history.txt", true)) {

            writer.write(entry + "\n");

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not save history."
            );
        }
    }

    private void loadHistory() {

        File file = new File("netpulse-history.txt");

        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                history.add(line);
                historyArea.append(line + "\n");
            }

        } catch (IOException e) {

            historyArea.setText("Could not load history.");
        }
    }

    private void exportCSV() {

        JFileChooser chooser = new JFileChooser();

        chooser.setSelectedFile(
                new File("NetPulse-History.csv")
        );

        int choice = chooser.showSaveDialog(this);

        if (choice == JFileChooser.APPROVE_OPTION) {

            File file = chooser.getSelectedFile();

            try (PrintWriter writer = new PrintWriter(file)) {

                writer.println("Test Type,Data Size,Speed");

                for (String entry : history) {

                    String[] parts = entry.split("\\|");

                    if (parts.length == 3) {

                        writer.println(
                                parts[0].trim() + ","
                                + parts[1].trim() + ","
                                + parts[2].trim()
                        );
                    }
                }

                JOptionPane.showMessageDialog(
                        this,
                        "CSV exported successfully."
                );

            } catch (IOException e) {

                JOptionPane.showMessageDialog(
                        this,
                        "Could not export CSV."
                );
            }
        }
    }
}
