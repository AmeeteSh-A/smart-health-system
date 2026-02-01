import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
public class DoctorDashboard extends JFrame {
    private Doctor doctor;
    private final Color PRIMARY_COLOR = new Color(0, 102, 204);
    private final Color DANGER_COLOR = new Color(204, 0, 0);
    private final Color PROFILE_COLOR = new Color(255, 204, 0); 
    private final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 24);
    private final Font SUBHEADER_FONT = new Font("Segoe UI", Font.PLAIN, 16);
    private final Font INFO_FONT = new Font("Segoe UI", Font.ITALIC, 14);
    private JLabel statusLabel;
    private JLabel timeLabel;
    public DoctorDashboard(User user) {
        this.doctor = (Doctor) user;
        setTitle("Doctor Portal - Dr. " + doctor.getName());
        setSize(600, 700); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        add(mainPanel);
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(Color.WHITE);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 20, 8, 20);
        JLabel portalLabel = new JLabel("Doctor Portal", JLabel.CENTER);
        portalLabel.setFont(HEADER_FONT);
        portalLabel.setForeground(PRIMARY_COLOR);
        JLabel welcomeLabel = new JLabel("Welcome, Dr. " + doctor.getName(), JLabel.CENTER);
        welcomeLabel.setFont(SUBHEADER_FONT);
        welcomeLabel.setForeground(Color.DARK_GRAY);
        JLabel infoLabel = new JLabel(doctor.getDepartment() + " | " + doctor.getRank(), JLabel.CENTER);
        infoLabel.setFont(INFO_FONT);
        infoLabel.setForeground(Color.GRAY);
        gbc.gridy = 0;
        centerPanel.add(portalLabel, gbc);
        gbc.gridy = 1;
        centerPanel.add(welcomeLabel, gbc);
        gbc.gridy = 2;
        gbc.insets = new Insets(5, 20, 30, 20); 
        centerPanel.add(infoLabel, gbc);
        gbc.insets = new Insets(8, 20, 8, 20); 
        JButton profileBtn = new JButton("My Profile");
        styleGlassButton(profileBtn, PROFILE_COLOR);
        gbc.gridy = 3;
        centerPanel.add(profileBtn, gbc);
        JButton viewPatientsBtn = new JButton("View Assigned Patients");
        styleGlassButton(viewPatientsBtn, PRIMARY_COLOR);
        gbc.gridy = 4;
        centerPanel.add(viewPatientsBtn, gbc);
        JButton requestsBtn = new JButton("View Open Requests");
        styleGlassButton(requestsBtn, PRIMARY_COLOR);
        gbc.gridy = 5;
        centerPanel.add(requestsBtn, gbc);
        JButton checkVitalsBtn = new JButton("Check & Add Vitals"); 
        styleGlassButton(checkVitalsBtn, PRIMARY_COLOR);
        gbc.gridy = 6;
        centerPanel.add(checkVitalsBtn, gbc);
        JButton logoutBtn = new JButton("Logout");
        styleGlassButton(logoutBtn, DANGER_COLOR);
        gbc.gridy = 7;
        gbc.insets = new Insets(30, 20, 10, 20); 
        centerPanel.add(logoutBtn, gbc);
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(new Color(245, 245, 245));
        footerPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        statusLabel = new JLabel("● Connected: localhost:6789");
        statusLabel.setForeground(new Color(0, 153, 0)); 
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        timeLabel = new JLabel();
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        timeLabel.setForeground(Color.DARK_GRAY);
        footerPanel.add(statusLabel, BorderLayout.WEST);
        footerPanel.add(timeLabel, BorderLayout.EAST);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);
        startClock();
        logoutBtn.addActionListener(e -> {
            this.dispose();
            new LoginView().setVisible(true);
        });
        profileBtn.addActionListener(e -> new ProfileView(doctor).setVisible(true));
        viewPatientsBtn.addActionListener(e -> new DoctorPatientsView(doctor).setVisible(true));
        checkVitalsBtn.addActionListener(e -> new DoctorPatientsView(doctor).setVisible(true));
        requestsBtn.addActionListener(e -> new DoctorRequestsView(doctor).setVisible(true));
    }
    private void startClock() {
        Timer timer = new Timer(1000, e -> {
            SimpleDateFormat sdf = new SimpleDateFormat("EEE, MMM d | HH:mm:ss");
            timeLabel.setText(sdf.format(new Date()));
        });
        timer.start();
    }
    private void styleGlassButton(JButton btn, Color color) {
        btn.setPreferredSize(new Dimension(300, 45));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(Color.BLACK);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new LineBorder(Color.BLACK, 1));
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (btn.getModel().isRollover()) {
                    g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 80)); 
                } else {
                    g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 30)); 
                }
                g2.fillRect(0, 0, c.getWidth(), c.getHeight());
                g2.dispose();
                super.paint(g, c);
            }
        });
    }
}