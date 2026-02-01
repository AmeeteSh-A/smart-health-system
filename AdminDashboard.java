import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
public class AdminDashboard extends JFrame {
    private Admin adminUser;
    private final Color PRIMARY_COLOR = new Color(0, 102, 204);
    private final Color DANGER_COLOR = new Color(204, 0, 0);
    private final Color PROFILE_COLOR = new Color(255, 204, 0);   
    private final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 24);
    private final Font SUBHEADER_FONT = new Font("Segoe UI", Font.PLAIN, 16);
    private final Font STAT_FONT = new Font("Segoe UI", Font.BOLD, 20);
    private final Font STAT_LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 12);
    private JLabel docCountLabel, patCountLabel, apptCountLabel;
    public AdminDashboard(User user) {
        this.adminUser = (Admin) user;
        setTitle("Admin Dashboard - " + adminUser.getName());
        setSize(700, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(Color.WHITE);
        add(mainPanel);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 20, 5, 20); 
        JLabel headerLabel = new JLabel("Admin Control Panel", JLabel.CENTER);
        headerLabel.setFont(HEADER_FONT);
        headerLabel.setForeground(PRIMARY_COLOR);
        JLabel welcomeLabel = new JLabel("Welcome, " + adminUser.getName(), JLabel.CENTER);
        welcomeLabel.setFont(SUBHEADER_FONT);
        welcomeLabel.setForeground(Color.GRAY);
        gbc.gridy = 0;
        mainPanel.add(headerLabel, gbc);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 20, 20, 20); 
        mainPanel.add(welcomeLabel, gbc);
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 15, 0)); 
        statsPanel.setBackground(Color.WHITE);
        docCountLabel = createStatCard(statsPanel, "Doctors", PRIMARY_COLOR);
        patCountLabel = createStatCard(statsPanel, "Patients", new Color(0, 153, 76)); 
        apptCountLabel = createStatCard(statsPanel, "Appointments", new Color(255, 102, 0)); 
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 20, 30, 20);
        mainPanel.add(statsPanel, gbc);
        gbc.insets = new Insets(8, 40, 8, 40); 
        JButton profileBtn = new JButton("My Profile");
        styleGlassButton(profileBtn, PROFILE_COLOR);
        gbc.gridy = 3;
        mainPanel.add(profileBtn, gbc);
        JButton addDoctorButton = new JButton("Add New Doctor");
        styleGlassButton(addDoctorButton, PRIMARY_COLOR);
        gbc.gridy = 4;
        mainPanel.add(addDoctorButton, gbc);
        JButton viewPatientsButton = new JButton("View All Patients");
        styleGlassButton(viewPatientsButton, PRIMARY_COLOR);
        gbc.gridy = 5;
        mainPanel.add(viewPatientsButton, gbc);
        JButton viewDoctorsButton = new JButton("View All Doctors");
        styleGlassButton(viewDoctorsButton, PRIMARY_COLOR);
        gbc.gridy = 6;
        mainPanel.add(viewDoctorsButton, gbc);
        JButton logoutButton = new JButton("Logout");
        styleGlassButton(logoutButton, DANGER_COLOR);
        gbc.gridy = 7;
        gbc.insets = new Insets(30, 40, 10, 40); 
        mainPanel.add(logoutButton, gbc);
        profileBtn.addActionListener(e -> new ProfileView(adminUser).setVisible(true));
        addDoctorButton.addActionListener(e -> new AddDoctorView().setVisible(true));
        viewPatientsButton.addActionListener(e -> new ViewAllPatientsView().setVisible(true));
        viewDoctorsButton.addActionListener(e -> new ViewDoctorsView(adminUser).setVisible(true));
        logoutButton.addActionListener(e -> {
            this.dispose(); 
            new LoginView().setVisible(true); 
        });
        fetchStats();
    }
    private JLabel createStatCard(JPanel parent, String title, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(250, 252, 255));
        card.setBorder(new LineBorder(new Color(230, 230, 230), 1, true));
        JLabel countLabel = new JLabel("...", JLabel.CENTER);
        countLabel.setFont(STAT_FONT);
        countLabel.setForeground(color);
        JLabel titleLabel = new JLabel(title, JLabel.CENTER);
        titleLabel.setFont(STAT_LABEL_FONT);
        titleLabel.setForeground(Color.GRAY);
        titleLabel.setBorder(new javax.swing.border.EmptyBorder(5,0,10,0));
        card.add(countLabel, BorderLayout.CENTER);
        card.add(titleLabel, BorderLayout.SOUTH);
        parent.add(card);
        return countLabel;
    }
    private void fetchStats() {
        Request req = new Request("GET_STATS", null);
        Response res = Client.getInstance().sendRequest(req);
        if (res.getStatus().equals("SUCCESS")) {
            int[] stats = (int[]) res.getData(); 
            patCountLabel.setText(String.valueOf(stats[0]));
            docCountLabel.setText(String.valueOf(stats[1]));
            apptCountLabel.setText(String.valueOf(stats[2]));
        } else {
            patCountLabel.setText("-");
            docCountLabel.setText("-");
            apptCountLabel.setText("-");
        }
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