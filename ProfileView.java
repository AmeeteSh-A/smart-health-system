import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.geom.Ellipse2D;
public class ProfileView extends JFrame {
    private User user;
    private JButton backButton, saveButton;
    private JTextField phoneField, emailField, scheduleField, contactField;
    private final Color PRIMARY_COLOR = new Color(0, 102, 204);
    private final Color BG_COLOR = new Color(245, 247, 250);
    private final Font NAME_FONT = new Font("Segoe UI", Font.BOLD, 28);
    private final Font ROLE_FONT = new Font("Segoe UI", Font.PLAIN, 16);
    private final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 12);
    private final Font VALUE_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public ProfileView(User user) {
        this.user = user;
        setTitle("My Profile");
        setSize(500, 700); 
        setLocationRelativeTo(null);
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BG_COLOR);
        add(mainPanel);
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topBar.setBackground(BG_COLOR);
        topBar.setBorder(new EmptyBorder(10, 10, 0, 0));
        backButton = new JButton("← Back");
        backButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        backButton.setForeground(Color.DARK_GRAY);
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.addActionListener(e -> this.dispose());
        topBar.add(backButton);
        mainPanel.add(topBar, BorderLayout.NORTH);
        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(new LineBorder(new Color(230, 230, 230), 1, true));
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(BG_COLOR);
        centerWrapper.add(cardPanel);
        mainPanel.add(centerWrapper, BorderLayout.CENTER);
        JPanel avatarPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(PRIMARY_COLOR);
                g2.fill(new Ellipse2D.Double(0, 0, 80, 80));
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 36));
                String initial = user.getName().substring(0, 1).toUpperCase();
                FontMetrics fm = g2.getFontMetrics();
                int x = (80 - fm.stringWidth(initial)) / 2;
                int y = (80 - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(initial, x, y);
            }
        };
        avatarPanel.setPreferredSize(new Dimension(80, 80));
        avatarPanel.setMaximumSize(new Dimension(80, 80));
        avatarPanel.setBackground(Color.WHITE);
        JLabel nameLabel = new JLabel(user.getName());
        nameLabel.setFont(NAME_FONT);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        String roleText = "User";
        if(user instanceof Patient) roleText = "Patient";
        if(user instanceof Doctor) roleText = ((Doctor)user).getDepartment() + " Specialist";
        if(user instanceof Admin) roleText = "System Administrator";
        JLabel roleLabel = new JLabel(roleText);
        roleLabel.setFont(ROLE_FONT);
        roleLabel.setForeground(Color.GRAY);
        roleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(Box.createVerticalStrut(30));
        cardPanel.add(avatarPanel);
        cardPanel.add(Box.createVerticalStrut(15));
        cardPanel.add(nameLabel);
        cardPanel.add(roleLabel);
        cardPanel.add(Box.createVerticalStrut(30));
        cardPanel.add(new JSeparator());
        JPanel detailsGrid = new JPanel(new GridBagLayout());
        detailsGrid.setBackground(Color.WHITE);
        detailsGrid.setBorder(new EmptyBorder(20, 40, 10, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; 
        int row = 0;
        addDetailRow(detailsGrid, "Username", user.getUsername(), false, gbc, row++);
        if (user instanceof Patient) {
            phoneField = addDetailRow(detailsGrid, "Phone", user.getPhone(), true, gbc, row++);
            addDetailRow(detailsGrid, "Patient ID", ((Patient)user).getPatientId(), false, gbc, row++);
            emailField = addDetailRow(detailsGrid, "Email", ((Patient)user).getEmail(), true, gbc, row++);
            addDetailRow(detailsGrid, "Location", ((Patient)user).getLocation().toString(), false, gbc, row++);
        } 
        else if (user instanceof Doctor) {
            addDetailRow(detailsGrid, "Doctor ID", ((Doctor)user).getDoctorId(), false, gbc, row++);
            scheduleField = addDetailRow(detailsGrid, "Schedule", ((Doctor)user).getSchedule(), true, gbc, row++);
            contactField = addDetailRow(detailsGrid, "Contact", ((Doctor)user).getContact(), true, gbc, row++);
        }
        cardPanel.add(detailsGrid);
        if (!(user instanceof Admin)) { 
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            buttonPanel.setBackground(Color.WHITE);
            buttonPanel.setBorder(new EmptyBorder(0, 0, 20, 0));
            saveButton = new JButton("Save Changes");
            styleGlassButton(saveButton, PRIMARY_COLOR);
            saveButton.addActionListener(e -> saveChanges());
            buttonPanel.add(saveButton);
            cardPanel.add(buttonPanel);
        }
    }
    private JTextField addDetailRow(JPanel panel, String label, String value, boolean editable, GridBagConstraints gbc, int row) {
        gbc.gridx = 0; 
        gbc.gridy = row;
        gbc.weightx = 0.3;
        JLabel l = new JLabel(label.toUpperCase());
        l.setFont(LABEL_FONT);
        l.setForeground(Color.GRAY);
        panel.add(l, gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        JTextField v = new JTextField(value);
        v.setFont(VALUE_FONT);
        v.setForeground(Color.BLACK);
        v.setEditable(editable); 
        v.setBorder(editable ? new LineBorder(PRIMARY_COLOR, 1) : null); 
        v.setBackground(editable ? new Color(250, 252, 255) : Color.WHITE);
        panel.add(v, gbc);
        return v; 
    }
    private void saveChanges() {
        if (user instanceof Patient) {
            user.setPhone(phoneField.getText());
            ((Patient) user).setEmail(emailField.getText()); 
        } else if (user instanceof Doctor) {
            ((Doctor) user).setSchedule(scheduleField.getText());
            ((Doctor) user).setContact(contactField.getText());
        }
        Request req = new Request("UPDATE_USER", user);
        Response res = Client.getInstance().sendRequest(req);
        if (res.getStatus().equals("SUCCESS")) {
            JOptionPane.showMessageDialog(this, "Profile Updated Successfully!");
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update profile.");
        }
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
}