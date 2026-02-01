import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;
public class ViewDoctorsView extends JFrame {
    private JTable doctorTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter; 
    private JTextField searchField; 
    private User currentUser; 
    private JButton actionButton, backButton;
    private final Color PRIMARY_COLOR = new Color(0, 102, 204);
    private final Color DANGER_COLOR = new Color(204, 0, 0);
    private final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 22);
    private final Font TABLE_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public ViewDoctorsView(User user) {
        this.currentUser = user;
        setTitle("Available Doctors");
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
        JLabel titleLabel = new JLabel("Available Doctors", JLabel.CENTER);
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
        searchField.putClientProperty("JTextField.placeholderText", "Type name, department, or rank..."); 
        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        headerContainer.add(searchPanel);
        mainPanel.add(headerContainer, BorderLayout.NORTH);
        String[] columnNames = {"ID", "Name", "Department", "Rank", "Schedule", "Contact"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        doctorTable = new JTable(tableModel);
        doctorTable.setFont(TABLE_FONT);
        doctorTable.setRowHeight(30);
        doctorTable.setShowVerticalLines(false);
        doctorTable.setSelectionBackground(new Color(232, 242, 254)); 
        doctorTable.setSelectionForeground(Color.BLACK);
        sorter = new TableRowSorter<>(tableModel);
        doctorTable.setRowSorter(sorter);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
        });
        JScrollPane scrollPane = new JScrollPane(doctorTable);
        scrollPane.setBorder(new EmptyBorder(0, 20, 10, 20));
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBackground(Color.WHITE);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.setBorder(new EmptyBorder(10, 0, 20, 0));
        if (currentUser instanceof Patient) {
            actionButton = new JButton("Book Appointment");
            styleGlassButton(actionButton, PRIMARY_COLOR);
            actionButton.addActionListener(e -> bookAppointment());
            bottomPanel.add(actionButton);
        } 
        else if (currentUser instanceof Admin) { 
            actionButton = new JButton("Delete Selected Doctor");
            styleGlassButton(actionButton, DANGER_COLOR);
            actionButton.addActionListener(e -> deleteDoctor());
            bottomPanel.add(actionButton);
        }
        if (currentUser != null) {
            mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        }
        loadDoctors();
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
        btn.setPreferredSize(new Dimension(350, 45));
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
    private void bookAppointment() {
        int row = doctorTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a doctor from the table first.");
            return;
        }
        int modelRow = doctorTable.convertRowIndexToModel(row);
        String doctorId = (String) tableModel.getValueAt(modelRow, 0);
        String date = "2025-11-21"; 
        Appointment appt = new Appointment(((Patient)currentUser).getPatientId(), doctorId, date);
        Request req = new Request("BOOK_APPOINTMENT", appt);
        Response res = Client.getInstance().sendRequest(req);
        if (res.getStatus().equals("SUCCESS")) {
            JOptionPane.showMessageDialog(this, "Appointment Booked Successfully!");
        } else {
            JOptionPane.showMessageDialog(this, "Booking Failed: " + res.getErrorMessage());
        }
    }
    private void deleteDoctor() {
        int row = doctorTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a doctor to delete.");
            return;
        }
        int modelRow = doctorTable.convertRowIndexToModel(row);
        String doctorId = (String) tableModel.getValueAt(modelRow, 0);
        String name = (String) tableModel.getValueAt(modelRow, 1);
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete " + name + "?\nThis action cannot be undone.", 
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            String[] payload = {doctorId, "DOCTOR"};
            Request req = new Request("DELETE_USER", payload);
            Response res = Client.getInstance().sendRequest(req);
            if (res.getStatus().equals("SUCCESS")) {
                JOptionPane.showMessageDialog(this, "Doctor Deleted Successfully.");
                loadDoctors(); 
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete doctor.");
            }
        }
    }
    private void loadDoctors() {
        Request req = new Request("GET_DOCTORS", null);
        Response res = Client.getInstance().sendRequest(req);
        if (res.getStatus().equals("SUCCESS")) {
            List<Doctor> doctors = (List<Doctor>) res.getData();
            tableModel.setRowCount(0); 
            for (Doctor d : doctors) {
                Object[] row = {
                    d.getDoctorId(),
                    d.getName(),
                    d.getDepartment(),
                    d.getRank(),
                    d.getSchedule(),
                    d.getContact()
                };
                tableModel.addRow(row);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Failed to load doctors.");
        }
    }
}