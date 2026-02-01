import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
public class PatientHistoryView extends JFrame {
    private JTable historyTable;
    private DefaultTableModel tableModel;
    private Patient patient;
    private JButton backButton, exportButton, printReceiptButton; 
    private final Color PRIMARY_COLOR = new Color(0, 102, 204);
    private final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 22);
    private final Font TABLE_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public PatientHistoryView(Patient patient) {
        this.patient = patient;
        setTitle("My Medical History - " + patient.getName());
        setSize(900, 650);
        setLocationRelativeTo(null);
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        add(mainPanel);
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(new EmptyBorder(15, 20, 15, 20));
        backButton = new JButton("← Back");
        backButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        backButton.setForeground(Color.DARK_GRAY);
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.addActionListener(e -> this.dispose());
        JLabel titleLabel = new JLabel("Medical History", JLabel.CENTER);
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(PRIMARY_COLOR);
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftPanel.setBackground(Color.WHITE);
        leftPanel.add(backButton);
        topBar.add(leftPanel, BorderLayout.WEST);
        topBar.add(titleLabel, BorderLayout.CENTER);
        JPanel dummyRight = new JPanel(); dummyRight.setPreferredSize(new Dimension(80, 10)); dummyRight.setBackground(Color.WHITE);
        topBar.add(dummyRight, BorderLayout.EAST);
        mainPanel.add(topBar, BorderLayout.NORTH);
        String[] columnNames = {"Appointment Date", "Doctor Name", "Department", "Latest Vitals"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        historyTable = new JTable(tableModel);
        historyTable.setFont(TABLE_FONT);
        historyTable.setRowHeight(30);
        historyTable.setShowVerticalLines(false);
        historyTable.setSelectionBackground(new Color(232, 242, 254));
        historyTable.setSelectionForeground(Color.BLACK);
        JScrollPane scrollPane = new JScrollPane(historyTable);
        scrollPane.setBorder(new EmptyBorder(10, 20, 10, 20));
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBackground(Color.WHITE);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.setBorder(new EmptyBorder(10, 0, 20, 0));
        exportButton = new JButton("Download Full CSV");
        styleGlassButton(exportButton, PRIMARY_COLOR);
        exportButton.addActionListener(e -> exportHistory());
        printReceiptButton = new JButton("Print Selected Receipt");
        styleGlassButton(printReceiptButton, new Color(0, 153, 76)); 
        printReceiptButton.addActionListener(e -> printReceipt());
        bottomPanel.add(exportButton);
        bottomPanel.add(printReceiptButton);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        loadHistory();
    }
    private void printReceipt() {
        int row = historyTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an appointment to print.");
            return;
        }
        String date = (String) tableModel.getValueAt(row, 0);
        String docName = (String) tableModel.getValueAt(row, 1);
        String dept = (String) tableModel.getValueAt(row, 2);
        String vitals = (String) tableModel.getValueAt(row, 3);
        String fileName = "Receipt_" + patient.getName().replace(" ", "") + "_" + System.currentTimeMillis() % 1000 + ".txt";
        try (PrintWriter pw = new PrintWriter(new FileWriter(fileName))) {
            pw.println("=========================================");
            pw.println("       SMART HEALTH SYSTEM HOSPITAL      ");
            pw.println("       ----------------------------      ");
            pw.println("Date:       " + new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date()));
            pw.println("Receipt ID: #" + System.currentTimeMillis() % 100000);
            pw.println("=========================================");
            pw.println("");
            pw.println("PATIENT DETAILS:");
            pw.println("Name:  " + patient.getName());
            pw.println("ID:    " + patient.getPatientId());
            pw.println("");
            pw.println("APPOINTMENT DETAILS:");
            pw.println("Date:       " + date);
            pw.println("Doctor:     " + docName);
            pw.println("Department: " + dept);
            pw.println("");
            pw.println("MEDICAL NOTES:");
            String[] notes = vitals.split("\\|"); 
            for(String note : notes) {
                pw.println("- " + note.trim());
            }
            pw.println("");
            pw.println("=========================================");
            pw.println("       Thank you for choosing SHS!       ");
            pw.println("=========================================");
            JOptionPane.showMessageDialog(this, "Receipt Generated Successfully!\nFile: " + fileName);
            try {
                Desktop.getDesktop().open(new java.io.File(fileName));
            } catch (Exception ignored) {}
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error generating receipt.");
        }
    }
    private void exportHistory() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No data to export.");
            return;
        }
        String fileName = "Medical_History_" + patient.getName().replace(" ", "_") + ".csv";
        try (PrintWriter pw = new PrintWriter(new FileWriter(fileName))) {
            pw.println("Date,Doctor,Department,Vitals/Notes");
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                String line = tableModel.getValueAt(i, 0) + "," + 
                              tableModel.getValueAt(i, 1) + "," + 
                              tableModel.getValueAt(i, 2) + "," + 
                              tableModel.getValueAt(i, 3);
                pw.println(line);
            }
            JOptionPane.showMessageDialog(this, "Report saved successfully to:\n" + fileName);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving file: " + e.getMessage());
        }
    }
    private void styleGlassButton(JButton btn, Color color) {
        btn.setPreferredSize(new Dimension(250, 45));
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
    private void loadHistory() {
        Request req = new Request("GET_PATIENT_HISTORY", patient.getPatientId());
        Response res = Client.getInstance().sendRequest(req);
        if (res.getStatus().equals("SUCCESS")) {
            List<String[]> historyList = (List<String[]>) res.getData();
            tableModel.setRowCount(0);
            for (String[] row : historyList) {
                tableModel.addRow(row);
            }
            if (historyList.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No history found. Book an appointment first!");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Failed to load history.");
        }
    }
}