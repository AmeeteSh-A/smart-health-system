import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
public class LoginView extends JFrame {
    private JTextField userField;
    private JPasswordField passField;
    private JButton loginButton, registerButton, forgotPassBtn; 
    private JCheckBox showPassCheck; 
    private final Color PRIMARY_COLOR = new Color(0, 102, 204); 
    private final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 24);
    private final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public LoginView() {
        setTitle("Smart Health System");
        setSize(450, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e) {}
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(Color.WHITE);
        add(mainPanel);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 30, 10, 30);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        JLabel titleLabel = new JLabel("Welcome Back", JLabel.CENTER);
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(PRIMARY_COLOR);
        JLabel subtitleLabel = new JLabel("Smart Health System Login", JLabel.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitleLabel.setForeground(Color.GRAY);
        gbc.gridy = 0;
        mainPanel.add(titleLabel, gbc);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 30, 30, 30);
        mainPanel.add(subtitleLabel, gbc);
        gbc.insets = new Insets(5, 30, 5, 30);
        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(LABEL_FONT);
        gbc.gridy = 2;
        mainPanel.add(userLabel, gbc);
        userField = new JTextField(20);
        userField.setPreferredSize(new Dimension(200, 35));
        gbc.gridy = 3;
        mainPanel.add(userField, gbc);
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(LABEL_FONT);
        gbc.gridy = 4;
        gbc.insets = new Insets(15, 30, 5, 30);
        mainPanel.add(passLabel, gbc);
        passField = new JPasswordField(20);
        passField.setPreferredSize(new Dimension(200, 35));
        gbc.insets = new Insets(5, 30, 2, 30);
        gbc.gridy = 5;
        mainPanel.add(passField, gbc);
        JPanel helperPanel = new JPanel(new BorderLayout());
        helperPanel.setBackground(Color.WHITE);
        showPassCheck = new JCheckBox("Show Password");
        showPassCheck.setBackground(Color.WHITE);
        showPassCheck.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        showPassCheck.setFocusPainted(false);
        forgotPassBtn = new JButton("Forgot Password?");
        forgotPassBtn.setContentAreaFilled(false);
        forgotPassBtn.setBorderPainted(false);
        forgotPassBtn.setForeground(PRIMARY_COLOR);
        forgotPassBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        forgotPassBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        helperPanel.add(showPassCheck, BorderLayout.WEST);
        helperPanel.add(forgotPassBtn, BorderLayout.EAST);
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 30, 5, 30);
        mainPanel.add(helperPanel, gbc);
        showPassCheck.addActionListener(e -> {
            if (showPassCheck.isSelected()) {
                passField.setEchoChar((char) 0);
            } else {
                passField.setEchoChar('•');
            }
        });
        forgotPassBtn.addActionListener(e -> new PasswordRecoveryView().setVisible(true));
        loginButton = new JButton("Login");
        styleGlassButton(loginButton); 
        gbc.gridy = 7;
        gbc.insets = new Insets(20, 30, 10, 30);
        mainPanel.add(loginButton, gbc);
        registerButton = new JButton("Create Account");
        styleGlassButton(registerButton); 
        gbc.gridy = 8;
        gbc.insets = new Insets(0, 30, 20, 30);
        mainPanel.add(registerButton, gbc);
        loginButton.addActionListener(this::performLogin);
        registerButton.addActionListener(e -> new RegisterPatientView().setVisible(true));
    }
    private void styleGlassButton(JButton btn) {
        btn.setPreferredSize(new Dimension(200, 40));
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
                    g2.setColor(new Color(0, 102, 204, 80)); 
                } else {
                    g2.setColor(new Color(0, 102, 204, 30)); 
                }
                g2.fillRect(0, 0, c.getWidth(), c.getHeight());
                g2.dispose();
                super.paint(g, c); 
            }
        });
    }
    private void performLogin(ActionEvent e) {
        String username = userField.getText();
        String password = new String(passField.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Request loginRequest = new Request("LOGIN", new String[]{username, password});
        Response response = Client.getInstance().sendRequest(loginRequest);
        if (response.getStatus().equals("SUCCESS")) {
            User loggedInUser = (User) response.getData();
            UIManager.put("OptionPane.messageFont", new Font("Segoe UI", Font.PLAIN, 14));
            JOptionPane.showMessageDialog(this, "Login Successful! Welcome " + loggedInUser.getName());
            this.dispose(); 
            if (loggedInUser instanceof Patient) {
                new PatientDashboard(loggedInUser).setVisible(true);
            } else if (loggedInUser instanceof Doctor) {
                new DoctorDashboard(loggedInUser).setVisible(true);
            } else if (loggedInUser instanceof Admin) {
                new AdminDashboard(loggedInUser).setVisible(true);
            }
        } else {
            JOptionPane.showMessageDialog(this, response.getErrorMessage(), "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
    public static void main(String[] args) {
        boolean connected = Client.getInstance().connect("localhost", 6789);
        if (!connected) {
            JOptionPane.showMessageDialog(null, "Could not connect to server.\nMake sure Server.java is running.", "Connection Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        SwingUtilities.invokeLater(() -> new SplashView().setVisible(true));
    }
}