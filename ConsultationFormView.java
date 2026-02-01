import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
public class ConsultationFormView extends JFrame {
    private Patient patient;
    private JComboBox<String> specialtyBox;
    private JTextArea symptomsArea;
    private JButton submitBtn, backBtn;
    private final Color PRIMARY_COLOR = new Color(0, 102, 204);
    private final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 22);
    private final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 14);
    public ConsultationFormView(Patient patient) {
        this.patient = patient;
        setTitle("Request Consultation");
        setSize(500, 600);
        setLocationRelativeTo(null);
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        add(mainPanel);
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(new EmptyBorder(15, 20, 15, 20));
        backBtn = new JButton("← Back");
        backBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        backBtn.setForeground(Color.DARK_GRAY);
        backBtn.setContentAreaFilled(false);
        backBtn.setBorderPainted(false);
        backBtn.addActionListener(e -> this.dispose());
        JLabel titleLabel = new JLabel("New Request", JLabel.CENTER);
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(PRIMARY_COLOR);
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftPanel.setBackground(Color.WHITE);
        leftPanel.add(backBtn);
        topBar.add(leftPanel, BorderLayout.WEST);
        topBar.add(titleLabel, BorderLayout.CENTER);
        JPanel dummy = new JPanel(); dummy.setPreferredSize(new Dimension(80, 10)); dummy.setBackground(Color.WHITE);
        topBar.add(dummy, BorderLayout.EAST);
        mainPanel.add(topBar, BorderLayout.NORTH);
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 5, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; 
        int row = 0;
        JLabel l1 = new JLabel("Select Required Specialty:");
        l1.setFont(LABEL_FONT);
        gbc.gridy = row++;
        formPanel.add(l1, gbc);
        String[] specialties = {"Cardiology", "Orthopedic", "General Physician", "Neurology", "Pediatrics"};
        specialtyBox = new JComboBox<>(specialties);
        specialtyBox.setBackground(Color.WHITE);
        specialtyBox.setPreferredSize(new Dimension(300, 35));
        gbc.gridy = row++;
        formPanel.add(specialtyBox, gbc);
        JLabel l2 = new JLabel("Describe Symptoms:");
        l2.setFont(LABEL_FONT);
        gbc.gridy = row++;
        gbc.insets = new Insets(20, 20, 5, 20);
        formPanel.add(l2, gbc);
        symptomsArea = new JTextArea(8, 20);
        symptomsArea.setLineWrap(true);
        symptomsArea.setBorder(new LineBorder(Color.LIGHT_GRAY));
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 20, 20, 20);
        formPanel.add(new JScrollPane(symptomsArea), gbc);
        submitBtn = new JButton("Submit Request");
        submitBtn.setBackground(Color.BLACK); 
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        submitBtn.setPreferredSize(new Dimension(200, 45));
        gbc.gridy = row++;
        formPanel.add(submitBtn, gbc);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        submitBtn.addActionListener(e -> submitRequest());
    }
    private void submitRequest() {
        String specialty = (String) specialtyBox.getSelectedItem();
        String symptoms = symptomsArea.getText();
        if (symptoms.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please describe your symptoms.");
            return;
        }
        ConsultationRequest req = new ConsultationRequest(patient.getPatientId(), patient.getName(), specialty, symptoms);
        Request netReq = new Request("CREATE_REQUEST", req);
        Response res = Client.getInstance().sendRequest(netReq);
        if (res.getStatus().equals("SUCCESS")) {
            JOptionPane.showMessageDialog(this, "Request Submitted!\nDoctors in " + specialty + " will be notified.");
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to submit.");
        }
    }
}