import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
public class DoctorPatientsView extends JFrame {
    private JTable patientsTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField searchField;
    private Doctor doctor;
    private JButton checkSensorBtn, addVitalsBtn, backBtn, exportBtn;
    private final Color PRIMARY_COLOR = new Color(0, 102, 204);
    private final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 22);
    private final Font TABLE_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public DoctorPatientsView(Doctor doctor) {
        this.doctor = doctor;
        setTitle("My Assigned Patients");
        setSize(900, 650);
        setLocationRelativeTo(null);
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        add(mainPanel);
        JPanel headerContainer = new JPanel();
        headerContainer.setLayout(new BoxLayout(headerContainer, BoxLayout.Y_AXIS));
        headerContainer.setBackground(Color.WHITE);
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(new EmptyBorder(15, 20, 5, 20));
        backBtn = new JButton("← Back");
        backBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        backBtn.setForeground(Color.DARK_GRAY);
        backBtn.setBorderPainted(false);
        backBtn.setContentAreaFilled(false);
        backBtn.setFocusPainted(false);
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> this.dispose());
        JLabel titleLabel = new JLabel("My Assigned Patients", JLabel.CENTER);
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(PRIMARY_COLOR);
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftPanel.setBackground(Color.WHITE);
        leftPanel.add(backBtn);
        topBar.add(leftPanel, BorderLayout.WEST);
        topBar.add(titleLabel, BorderLayout.CENTER);
        JPanel dummyRight = new JPanel(); dummyRight.setPreferredSize(new Dimension(80, 10)); dummyRight.setBackground(Color.WHITE);
        topBar.add(dummyRight, BorderLayout.EAST);
        headerContainer.add(topBar);
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(new EmptyBorder(5, 0, 10, 0));
        JLabel searchLabel = new JLabel("Search / Filter: ");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        searchField = new JTextField(30);
        searchField.setPreferredSize(new Dimension(300, 35));
        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        headerContainer.add(searchPanel);
        mainPanel.add(headerContainer, BorderLayout.NORTH);
        String[] columnNames = {"Patient ID", "Name", "Age/Phone", "Location", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        patientsTable = new JTable(tableModel);
        patientsTable.setFont(TABLE_FONT);
        patientsTable.setRowHeight(30);
        patientsTable.setShowVerticalLines(false);
        patientsTable.setSelectionBackground(new Color(232, 242, 254));
        patientsTable.setSelectionForeground(Color.BLACK);
        sorter = new TableRowSorter<>(tableModel);
        patientsTable.setRowSorter(sorter);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
        });
        JScrollPane scrollPane = new JScrollPane(patientsTable);
        scrollPane.setBorder(new EmptyBorder(0, 20, 10, 20));
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBackground(Color.WHITE);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        bottomPanel.setBackground(Color.WHITE);
        checkSensorBtn = new JButton("View History & Vitals");
        styleGlassButton(checkSensorBtn, PRIMARY_COLOR);
        addVitalsBtn = new JButton("Add Diagnosis & Vitals");
        styleGlassButton(addVitalsBtn, PRIMARY_COLOR);
        exportBtn = new JButton("Download List (CSV)");
        styleGlassButton(exportBtn, new Color(0, 153, 76)); 
        exportBtn.addActionListener(e -> exportPatientList());
        bottomPanel.add(checkSensorBtn);
        bottomPanel.add(addVitalsBtn);
        bottomPanel.add(exportBtn);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        checkSensorBtn.addActionListener(e -> checkSensorData());
        addVitalsBtn.addActionListener(e -> inputVitals());
        loadPatients();
    }
    private void exportPatientList() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No patients to export.");
            return;
        }
        String fileName = "My_Patients_List.csv";
        try (PrintWriter pw = new PrintWriter(new FileWriter(fileName))) {
            pw.println("PatientID,Name,Phone,Location,Status");
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                String line = tableModel.getValueAt(i, 0) + "," + 
                              tableModel.getValueAt(i, 1) + "," + 
                              tableModel.getValueAt(i, 2) + "," + 
                              tableModel.getValueAt(i, 3) + "," + 
                              tableModel.getValueAt(i, 4);
                pw.println(line);
            }
            JOptionPane.showMessageDialog(this, "Patient List exported to:\n" + fileName);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error exporting file.");
        }
    }
    private void filter() {
        String text = searchField.getText();
        if (text.trim().length() == 0) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
        }
    }
    private void styleGlassButton(JButton btn, Color color) {
        btn.setPreferredSize(new Dimension(200, 45)); 
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12)); 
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
    private void inputVitals() {
        int row = patientsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a patient first.");
            return;
        }
        int modelRow = patientsTable.convertRowIndexToModel(row);
        String patientId = (String) tableModel.getValueAt(modelRow, 0);
        JTextField diagnosisField = new JTextField();
        JTextField medicineField = new JTextField();
        JTextField hrField = new JTextField();
        JTextField bpField = new JTextField();
        Object[] message = {
            "Diagnosis:", diagnosisField,
            "Prescribed Medicine:", medicineField,
            "Heart Rate (bpm):", hrField,
            "Blood Pressure:", bpField
        };
        int option = JOptionPane.showConfirmDialog(null, message, "Add Medical Record", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String dataString = "Diagnosis: " + diagnosisField.getText() + 
                                " | Rx: " + medicineField.getText() + 
                                " | HR: " + hrField.getText() + 
                                " | BP: " + bpField.getText();
            String[] payload = {patientId, doctor.getDoctorId(), dataString};
            Request req = new Request("ADD_SENSOR_DATA", payload);
            Response res = Client.getInstance().sendRequest(req);
            if (res.getStatus().equals("SUCCESS")) {
                JOptionPane.showMessageDialog(this, "Medical Record Updated Successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update record.");
            }
        }
    }
    private void checkSensorData() {
        int row = patientsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a patient first.");
            return;
        }
        int modelRow = patientsTable.convertRowIndexToModel(row);
        String patientId = (String) tableModel.getValueAt(modelRow, 0);
        String[] payload = {patientId, doctor.getDoctorId()};
        Request req = new Request("GET_SENSOR_DATA", payload);
        Response res = Client.getInstance().sendRequest(req);
        if (res.getStatus().equals("SUCCESS")) {
            JOptionPane.showMessageDialog(this, "Latest Record:\n" + res.getData());
        } else {
            JOptionPane.showMessageDialog(this, "Could not fetch data.");
        }
    }
    private void loadPatients() {
        Request req = new Request("GET_MY_PATIENTS", doctor.getDoctorId());
        Response res = Client.getInstance().sendRequest(req);
        if (res.getStatus().equals("SUCCESS")) {
            List<Patient> patients = (List<Patient>) res.getData();
            tableModel.setRowCount(0);
            for (Patient p : patients) {
                Object[] row = {
                    p.getPatientId(),
                    p.getName(),
                    p.getPhone(),
                    p.getLocation(),
                    "Assigned"
                };
                tableModel.addRow(row);
            }
        }
    }
}