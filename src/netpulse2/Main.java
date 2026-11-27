
package netpulse2;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class Main extends JFrame {

    public Main() {

        setTitle("NetPulse - LAN Speed Tester");

        // Application icon
        setIconImage(createAppIcon());

        setSize(500, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Main title
        JLabel title = new JLabel(
                "NetPulse",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 36));
        title.setForeground(new Color(30, 100, 200));

        // Subtitle
        JLabel subtitle = new JLabel(
                "LAN Network Speed Tester",
                SwingConstants.CENTER
        );

        subtitle.setFont(new Font("Arial", Font.BOLD, 14));

        // Buttons
        JButton serverButton = new JButton("Start Server");
        JButton clientButton = new JButton("Start Client");

        serverButton.setFont(
                new Font("Arial", Font.BOLD, 16)
        );

        clientButton.setFont(
                new Font("Arial", Font.BOLD, 16)
        );

        // Server button action
        serverButton.addActionListener(e -> {
            new SpeedTestServer().setVisible(true);
        });

        // Client button action
        clientButton.addActionListener(e -> {
            new SpeedTestClient().setVisible(true);
        });

        // Button panel
        JPanel panel = new JPanel(
                new GridLayout(2, 1, 10, 10)
        );

        panel.setBorder(
                BorderFactory.createEmptyBorder(20, 70, 20, 70)
        );

        panel.add(serverButton);
        panel.add(clientButton);

        // Main layout
        setLayout(new BorderLayout(10, 10));

        add(title, BorderLayout.NORTH);
        add(subtitle, BorderLayout.CENTER);
        add(panel, BorderLayout.SOUTH);
    }

    // Create application icon
    private Image createAppIcon() {

        BufferedImage image = new BufferedImage(
                64,
                64,
                BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g = image.createGraphics();

        g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        g.setColor(new Color(20, 75, 160));
        g.fillRoundRect(0, 0, 64, 64, 16, 16);

        g.setColor(Color.WHITE);

        g.setFont(
                new Font("Arial", Font.BOLD, 38)
        );

        g.drawString("N", 14, 47);

        g.dispose();

        return image;
    }

    // Main method
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new Main().setVisible(true);
        });
    }
}
