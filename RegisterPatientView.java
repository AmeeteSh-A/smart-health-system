import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
public class RegisterPatientView extends JFrame {
    private JTextField userField, nameField, phoneField, emailField, secQField, secAField;
    private JPasswordField passField;
    private JComboBox<Patient.Location> locationBox;
    private JButton registerButton, loginLinkBtn;
    private final Color PRIMARY_COLOR = new Color(0, 102, 204);
    private final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 22);
    private final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public RegisterPatientView() {
        setTitle("New Patient Registration");
        setSize(500, 800); 
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); 
        setLocationRelativeTo(null);
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(Color.WHITE);
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16); 
        add(scrollPane);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        JLabel titleLabel = new JLabel("Create Account", JLabel.CENTER);
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(PRIMARY_COLOR);
        gbc.gridy = 0;
        gbc.insets = new Insets(20, 40, 20, 40);
        mainPanel.add(titleLabel, gbc);
        int row = 1;
        userField = new JTextField();
        row = addFormField(mainPanel, "Username", userField, gbc, row);
        passField = new JPasswordField();
        row = addFormField(mainPanel, "Password", passField, gbc, row);
        nameField = new JTextField();
        row = addFormField(mainPanel, "Full Name", nameField, gbc, row);
        phoneField = new JTextField();
        row = addFormField(mainPanel, "Phone Number", phoneField, gbc, row);
        emailField = new JTextField();
        row = addFormField(mainPanel, "Email Address", emailField, gbc, row);
        secQField = new JTextField();
        row = addFormField(mainPanel, "Security Question (e.g. Pet's Name?)", secQField, gbc, row);
        secAField = new JTextField();
        row = addFormField(mainPanel, "Security Answer", secAField, gbc, row);
        locationBox = new JComboBox<>(Patient.Location.values());
        locationBox.setBackground(Color.WHITE);
        row = addFormField(mainPanel, "Patient Status / Location", locationBox, gbc, row);
        registerButton = new JButton("Register");
        styleGlassButton(registerButton);
        gbc.gridy = row++;
        gbc.insets = new Insets(25, 40, 5, 40);
        mainPanel.add(registerButton, gbc);
        loginLinkBtn = new JButton("Already registered? Login");
        loginLinkBtn.setContentAreaFilled(false);
        loginLinkBtn.setBorderPainted(false);
        loginLinkBtn.setForeground(PRIMARY_COLOR);
        loginLinkBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginLinkBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 40, 20, 40);
        mainPanel.add(loginLinkBtn, gbc);
        registerButton.addActionListener(this::performRegister);
        loginLinkBtn.addActionListener(e -> this.dispose());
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
    private int addFormField(JPanel panel, String label, JComponent field, GridBagConstraints gbc, int row) {
        JLabel l = new JLabel(label);
        l.setFont(LABEL_FONT);
        gbc.gridy = row;
        gbc.insets = new Insets(10, 40, 5, 40); 
        panel.add(l, gbc);
        field.setPreferredSize(new Dimension(100, 30));
        gbc.gridy = row + 1;
        gbc.insets = new Insets(0, 40, 5, 40); 
        panel.add(field, gbc);
        return row + 2; 
    }
    private void performRegister(ActionEvent e) {
        String user = userField.getText();
        String pass = new String(passField.getPassword()); 
        String name = nameField.getText();
        String phone = phoneField.getText();
        String email = emailField.getText();
        String secQ = secQField.getText(); 
        String secA = secAField.getText(); 
        Patient.Location loc = (Patient.Location) locationBox.getSelectedItem();
        if (user.isEmpty() || pass.isEmpty() || secQ.isEmpty() || secA.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields (including security question) are required.", "Missing Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Patient p = new Patient(user, pass, name, phone, email, loc, secQ, secA);
        Request req = new Request("REGISTER_PATIENT", p);
        Response res = Client.getInstance().sendRequest(req);
        if (res.getStatus().equals("SUCCESS")) {
            Patient registered = (Patient) res.getData();
            JOptionPane.showMessageDialog(this, 
                "Registration Successful!\nYour Patient ID is: " + registered.getPatientId(), 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
            this.dispose(); 
        } else {
            JOptionPane.showMessageDialog(this, "Registration Failed: " + res.getErrorMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}