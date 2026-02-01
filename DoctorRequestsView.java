import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
public class DoctorRequestsView extends JFrame {
    private JTable requestsTable;
    private DefaultTableModel tableModel;
    private Doctor doctor;
    private JButton acceptBtn, backBtn;
    private final Color PRIMARY_COLOR = new Color(0, 102, 204);
    private final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 22);
    private final Font TABLE_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public DoctorRequestsView(Doctor doctor) {
        this.doctor = doctor;
        setTitle("Open Consultation Requests");
        setSize(900, 600);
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
        JLabel titleLabel = new JLabel("Pending Requests (" + doctor.getDepartment() + ")", JLabel.CENTER);
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(PRIMARY_COLOR);
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT)); left.setBackground(Color.WHITE); left.add(backBtn);
        topBar.add(left, BorderLayout.WEST);
        topBar.add(titleLabel, BorderLayout.CENTER);
        JPanel right = new JPanel(); right.setPreferredSize(new Dimension(80,10)); right.setBackground(Color.WHITE);
        topBar.add(right, BorderLayout.EAST);
        mainPanel.add(topBar, BorderLayout.NORTH);
        String[] cols = {"Request ID", "Patient Name", "Symptoms", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        requestsTable = new JTable(tableModel);
        requestsTable.setFont(TABLE_FONT);
        requestsTable.setRowHeight(30);
        JScrollPane scroll = new JScrollPane(requestsTable);
        scroll.setBorder(new EmptyBorder(10,20,10,20));
        scroll.getViewport().setBackground(Color.WHITE);
        mainPanel.add(scroll, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.setBackground(Color.WHITE);
        bottom.setBorder(new EmptyBorder(10,0,20,0));
        acceptBtn = new JButton("Accept Selected Request");
        acceptBtn.setBackground(PRIMARY_COLOR);
        acceptBtn.setForeground(Color.BLACK); 
        acceptBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        acceptBtn.setPreferredSize(new Dimension(250, 45));
        bottom.add(acceptBtn);
        mainPanel.add(bottom, BorderLayout.SOUTH);
        acceptBtn.addActionListener(e -> acceptRequest());
        loadRequests();
    }
    private void acceptRequest() {
        int row = requestsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a request first.");
            return;
        }
        String reqId = (String) tableModel.getValueAt(row, 0);
        String[] payload = {reqId, doctor.getDoctorId()};
        Request req = new Request("ACCEPT_REQUEST", payload);
        Response res = Client.getInstance().sendRequest(req);
        if (res.getStatus().equals("SUCCESS")) {
            JOptionPane.showMessageDialog(this, "Request Accepted! Patient added to your list.");
            loadRequests(); 
        } else {
            JOptionPane.showMessageDialog(this, "Failed to accept.");
        }
    }
    private void loadRequests() {
        Request req = new Request("GET_OPEN_REQUESTS", doctor.getDepartment());
        Response res = Client.getInstance().sendRequest(req);
        if (res.getStatus().equals("SUCCESS")) {
            List<ConsultationRequest> list = (List<ConsultationRequest>) res.getData();
            tableModel.setRowCount(0);
            for(ConsultationRequest r : list) {
                Object[] row = {r.getRequestId(), r.getPatientName(), r.getSymptoms(), r.getStatus()};
                tableModel.addRow(row);
            }
            if(list.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No open requests for " + doctor.getDepartment());
            }
        }
    }
}