import javax.swing.*;
import java.awt.*;
public class SplashView extends JWindow {
    private JProgressBar progressBar;
    private JLabel statusLabel;
    public SplashView() {
        setSize(500, 300);
        setLocationRelativeTo(null); 
        setLayout(new BorderLayout());
        JPanel mainPanel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setPaint(new GradientPaint(0, 0, new Color(0, 102, 204), 0, getHeight(), new Color(0, 51, 102)));
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        add(mainPanel, BorderLayout.CENTER);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(10, 10, 10, 10);
        JLabel titleLabel = new JLabel("Smart Health System", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        gbc.gridy = 0;
        mainPanel.add(titleLabel, gbc);
        JLabel subtitleLabel = new JLabel("v1.0.0", JLabel.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(200, 200, 255)); 
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 10, 40, 10);
        mainPanel.add(subtitleLabel, gbc);
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false); 
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));
        statusLabel = new JLabel("Initializing...", JLabel.LEFT);
        statusLabel.setForeground(new Color(0, 0, 51)); 
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12)); 
        statusLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));
        progressBar = new JProgressBar();
        progressBar.setBorderPainted(false);
        progressBar.setForeground(new Color(100, 200, 255)); 
        progressBar.setBackground(new Color(0, 51, 102));   
        progressBar.setPreferredSize(new Dimension(500, 8));
        bottomPanel.add(statusLabel, BorderLayout.NORTH);
        bottomPanel.add(progressBar, BorderLayout.SOUTH);
        add(bottomPanel, BorderLayout.SOUTH);
        startLoading();
    }
    private void startLoading() {
        Timer timer = new Timer(30, null);
        timer.addActionListener(e -> {
            int value = progressBar.getValue();
            if (value < 100) {
                progressBar.setValue(value + 1);
                if (value == 10) statusLabel.setText("Connecting to Server...");
                if (value == 30) statusLabel.setText("Loading Doctor Modules...");
                if (value == 60) statusLabel.setText("Verifying Patient Records...");
                if (value == 90) statusLabel.setText("Launching Application...");
            } else {
                ((Timer)e.getSource()).stop();
                openLogin();
            }
        });
        timer.start();
    }
    private void openLogin() {
        this.dispose(); 
        new LoginView().setVisible(true); 
    }
}