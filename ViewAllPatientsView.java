import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;
public class ViewAllPatientsView extends JFrame {
    private JTable patientsTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter; 
    private JTextField searchField; 
    private JButton backButton, deleteButton;
    private final Color PRIMARY_COLOR = new Color(0, 102, 204);
    private final Color DANGER_COLOR = new Color(204, 0, 0);
    private final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 22);
    private final Font TABLE_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public ViewAllPatientsView() {
        setTitle("All Registered Patients");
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
        backButton = new JButton("← Back");
        backButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        backButton.setForeground(Color.DARK_GRAY);
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.addActionListener(e -> this.dispose());
        JLabel titleLabel = new JLabel("All Registered Patients", JLabel.CENTER);
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(PRIMARY_COLOR);
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftPanel.setBackground(Color.WHITE);
        leftPanel.add(backButton);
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
        String[] columnNames = {"ID", "Name", "Phone", "Email", "Location"};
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
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.setBorder(new EmptyBorder(10, 0, 20, 0));
        deleteButton = new JButton("Delete Selected Patient");
        styleGlassButton(deleteButton, DANGER_COLOR);
        deleteButton.addActionListener(e -> deleteSelectedPatient());
        bottomPanel.add(deleteButton);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        loadAllPatients();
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
        btn.setPreferredSize(new Dimension(250, 45));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(Color.BLACK); 
        btn.setBackground(color);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(Color.BLACK)); 
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (btn.getModel().isRollover()) {
                    g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 180)); 
                } else {
                    g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 120)); 
                }
                g2.fillRect(0, 0, c.getWidth(), c.getHeight());
                g2.dispose();
                super.paint(g, c);
            }
        });
    }
    private void deleteSelectedPatient() {
        int row = patientsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a patient to delete.");
            return;
        }
        int modelRow = patientsTable.convertRowIndexToModel(row);
        String patientId = (String) tableModel.getValueAt(modelRow, 0);
        String patientName = (String) tableModel.getValueAt(modelRow, 1);
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete " + patientName + "?\nThis action cannot be undone.", 
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            String[] payload = {patientId, "PATIENT"};
            Request req = new Request("DELETE_USER", payload);
            Response res = Client.getInstance().sendRequest(req);
            if (res.getStatus().equals("SUCCESS")) {
                JOptionPane.showMessageDialog(this, "Patient Deleted Successfully.");
                loadAllPatients(); 
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete patient.");
            }
        }
    }
    private void loadAllPatients() {
        Request req = new Request("GET_ALL_PATIENTS", null);
        Response res = Client.getInstance().sendRequest(req);
        if (res.getStatus().equals("SUCCESS")) {
            List<Patient> patients = (List<Patient>) res.getData();
            tableModel.setRowCount(0);
            for (Patient p : patients) {
                Object[] row = {
                    p.getPatientId(),
                    p.getName(),
                    p.getPhone(),
                    p.getEmail(),
                    p.getLocation()
                };
                tableModel.addRow(row);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Failed to load patients.");
        }
    }
}