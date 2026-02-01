import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
public class PatientDashboard extends JFrame {
    private Patient patient;
    private final Color PRIMARY_COLOR = new Color(0, 102, 204);
    private final Color DANGER_COLOR = new Color(204, 0, 0);
    private final Color PROFILE_COLOR = new Color(255, 204, 0);
    private final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 24);
    private final Font SUBHEADER_FONT = new Font("Segoe UI", Font.PLAIN, 16);
    public PatientDashboard(User user) {
        this.patient = (Patient) user;
        setTitle("Patient Portal - " + patient.getName());
        setSize(600, 650); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(Color.WHITE);
        add(mainPanel);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 20, 8, 20); 
        JLabel portalLabel = new JLabel("Patient Portal", JLabel.CENTER);
        portalLabel.setFont(HEADER_FONT);
        portalLabel.setForeground(PRIMARY_COLOR);
        JLabel welcomeLabel = new JLabel("Welcome, " + patient.getName(), JLabel.CENTER);
        welcomeLabel.setFont(SUBHEADER_FONT);
        welcomeLabel.setForeground(Color.GRAY);
        gbc.gridy = 0;
        mainPanel.add(portalLabel, gbc);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 20, 30, 20); 
        mainPanel.add(welcomeLabel, gbc);
        gbc.insets = new Insets(8, 20, 8, 20); 
        JButton profileBtn = new JButton("My Profile");
        styleGlassButton(profileBtn, PROFILE_COLOR);
        gbc.gridy = 2;
        mainPanel.add(profileBtn, gbc);
        JButton viewDoctorsBtn = new JButton("Book Appointment");
        styleGlassButton(viewDoctorsBtn, PRIMARY_COLOR);
        gbc.gridy = 3;
        mainPanel.add(viewDoctorsBtn, gbc);
        JButton consultBtn = new JButton("Request Consultation");
        styleGlassButton(consultBtn, PRIMARY_COLOR);
        gbc.gridy = 4;
        mainPanel.add(consultBtn, gbc);
        JButton viewHistoryBtn = new JButton("Medical History");
        styleGlassButton(viewHistoryBtn, PRIMARY_COLOR);
        gbc.gridy = 5;
        mainPanel.add(viewHistoryBtn, gbc);
        JButton logoutBtn = new JButton("Logout");
        styleGlassButton(logoutBtn, DANGER_COLOR);
        gbc.gridy = 6;
        gbc.insets = new Insets(30, 20, 10, 20); 
        mainPanel.add(logoutBtn, gbc);
        logoutBtn.addActionListener(e -> {
            this.dispose();
            new LoginView().setVisible(true);
        });
        profileBtn.addActionListener(e -> new ProfileView(patient).setVisible(true));
        viewDoctorsBtn.addActionListener(e -> new ViewDoctorsView(patient).setVisible(true));
        consultBtn.addActionListener(e -> new ConsultationFormView(patient).setVisible(true));
        viewHistoryBtn.addActionListener(e -> new PatientHistoryView(patient).setVisible(true));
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