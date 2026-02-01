import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class PasswordRecoveryView extends JFrame {

    private JTextField userField, answerField;
    private JButton recoverBtn, backBtn;
    
    private final Color PRIMARY_COLOR = new Color(0, 102, 204);

    public PasswordRecoveryView() {
        setTitle("Password Recovery");
        setSize(400, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(Color.WHITE);
        add(mainPanel);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 5, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

     
        JLabel titleLabel = new JLabel("Forgot Password?", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(PRIMARY_COLOR);
        
        gbc.gridy = 0;
        mainPanel.add(titleLabel, gbc);
        
        JLabel subLabel = new JLabel("Enter your username and security answer.", JLabel.CENTER);
        subLabel.setForeground(Color.GRAY);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 20, 20, 20);
        mainPanel.add(subLabel, gbc);

    
        gbc.insets = new Insets(5, 20, 5, 20);
        
        mainPanel.add(new JLabel("Username:"), gbc);
        gbc.gridy = 2;
        
        userField = new JTextField();
        gbc.gridy = 3;
        mainPanel.add(userField, gbc);

        mainPanel.add(new JLabel("Security Answer:"), gbc);
        gbc.gridy = 4;
        
        answerField = new JTextField();
        gbc.gridy = 5;
        mainPanel.add(answerField, gbc);

        
        recoverBtn = new JButton("Recover Password");
        recoverBtn.setBackground(PRIMARY_COLOR);
        recoverBtn.setForeground(Color.BLACK); 
        
        gbc.gridy = 6;
        gbc.insets = new Insets(20, 20, 5, 20);
        mainPanel.add(recoverBtn, gbc);

        backBtn = new JButton("Cancel");
        backBtn.setContentAreaFilled(false);
        backBtn.setBorderPainted(false);
        backBtn.setForeground(Color.GRAY);
        
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 20, 10, 20);
        mainPanel.add(backBtn, gbc);

        recoverBtn.addActionListener(e -> performRecovery());
        backBtn.addActionListener(e -> this.dispose());
    }

    private void performRecovery() {
        String user = userField.getText();
        String answer = answerField.getText();

        if (user.isEmpty() || answer.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.");
            return;
        }

        String[] payload = {user, answer};
        Request req = new Request("RECOVER_PASSWORD", payload);
        Response res = Client.getInstance().sendRequest(req);

        if (res.getStatus().equals("SUCCESS")) {
            String pass = (String) res.getData();
            JOptionPane.showMessageDialog(this, 
                "Identity Verified!\nYour Password is: " + pass, 
                "Recovery Successful", 
                JOptionPane.INFORMATION_MESSAGE);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Incorrect Username or Answer.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}