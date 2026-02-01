import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
public class AddDoctorView extends JFrame {
    private JTextField nameField, userField, passField, scheduleField, contactField, secQField, secAField;
    private JComboBox<String> deptBox, rankBox;
    private JCheckBox hodCheck, surgeonCheck;
    private JButton saveButton, cancelButton;
    private final Color PRIMARY_COLOR = new Color(0, 102, 204);
    private final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 22);
    private final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public AddDoctorView() {
        setTitle("Add New Doctor");
        setSize(500, 800); 
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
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
        JLabel titleLabel = new JLabel("New Doctor Profile", JLabel.CENTER);
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(PRIMARY_COLOR);
        gbc.gridy = 0;
        gbc.insets = new Insets(20, 40, 20, 40);
        mainPanel.add(titleLabel, gbc);
        int row = 1;
        nameField = new JTextField();
        row = addFormField(mainPanel, "Full Name", nameField, gbc, row);
        userField = new JTextField();
        row = addFormField(mainPanel, "Username", userField, gbc, row);
        passField = new JPasswordField();
        row = addFormField(mainPanel, "Password", passField, gbc, row);
        secQField = new JTextField();
        row = addFormField(mainPanel, "Security Question", secQField, gbc, row);
        secAField = new JTextField();
        row = addFormField(mainPanel, "Security Answer", secAField, gbc, row);
        String[] depts = {"Orthopedic", "General Physician", "Cardiology", "Pediatrics"};
        deptBox = new JComboBox<>(depts);
        deptBox.setBackground(Color.WHITE);
        row = addFormField(mainPanel, "Department", deptBox, gbc, row);
        String[] ranks = {"JUNIOR_RESIDENT", "SENIOR_RESIDENT", "SPECIALIST", "SENIOR_SPECIALIST"};
        rankBox = new JComboBox<>(ranks);
        rankBox.setBackground(Color.WHITE);
        row = addFormField(mainPanel, "Rank / Seniority", rankBox, gbc, row);
        scheduleField = new JTextField();
        row = addFormField(mainPanel, "Schedule (e.g., Mon 9-5)", scheduleField, gbc, row);
        contactField = new JTextField();
        row = addFormField(mainPanel, "Contact Info / Room", contactField, gbc, row);
        JPanel checkPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        checkPanel.setBackground(Color.WHITE);
        hodCheck = new JCheckBox("Head of Dept (HoD)");
        hodCheck.setBackground(Color.WHITE);
        hodCheck.setFont(LABEL_FONT);
        surgeonCheck = new JCheckBox("Surgeon");
        surgeonCheck.setBackground(Color.WHITE);
        surgeonCheck.setFont(LABEL_FONT);
        checkPanel.add(hodCheck);
        checkPanel.add(Box.createHorizontalStrut(20)); 
        checkPanel.add(surgeonCheck);
        gbc.gridy = row++;
        gbc.insets = new Insets(10, 40, 5, 40);
        mainPanel.add(checkPanel, gbc);
        saveButton = new JButton("Save Doctor");
        styleGlassButton(saveButton, PRIMARY_COLOR);
        gbc.gridy = row++;
        gbc.insets = new Insets(25, 40, 5, 40);
        mainPanel.add(saveButton, gbc);
        cancelButton = new JButton("Cancel");
        cancelButton.setContentAreaFilled(false);
        cancelButton.setBorderPainted(false);
        cancelButton.setForeground(Color.GRAY);
        cancelButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 40, 20, 40);
        mainPanel.add(cancelButton, gbc);
        saveButton.addActionListener(this::saveDoctor);
        cancelButton.addActionListener(e -> this.dispose());
    }
    private void styleGlassButton(JButton btn, Color color) {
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
    private void saveDoctor(ActionEvent e) {
        String name = nameField.getText();
        String username = userField.getText();
        String password = passField.getText();
        String dept = (String) deptBox.getSelectedItem();
        String rankStr = (String) rankBox.getSelectedItem();
        String schedule = scheduleField.getText();
        String contact = contactField.getText();
        String secQ = secQField.getText();
        String secA = secAField.getText();
        boolean isHoD = hodCheck.isSelected();
        boolean isSurgeon = surgeonCheck.isSelected();
        if(name.isEmpty() || username.isEmpty() || password.isEmpty() || secQ.isEmpty() || secA.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields (including security info).");
            return;
        }
        Doctor newDoc = new Doctor(username, password, name, dept, rankStr, isHoD, isSurgeon, schedule, contact, secQ, secA);
        Request req = new Request("ADD_DOCTOR", newDoc);
        Response res = Client.getInstance().sendRequest(req);
        if (res.getStatus().equals("SUCCESS")) {
            JOptionPane.showMessageDialog(this, "Doctor Added Successfully!");
            this.dispose(); 
        } else {
            JOptionPane.showMessageDialog(this, "Error: " + res.getErrorMessage());
        }
    }
}