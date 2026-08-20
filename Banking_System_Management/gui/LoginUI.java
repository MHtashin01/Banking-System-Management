package gui;

import accounts.BankAccount;
import utilities.SystemData;

import javax.swing.*;
import java.awt.*;

public class LoginUI extends JPanel {
    private JTextField txtAccNum;
    private JPasswordField txtPin;

    public LoginUI(SystemGUI mainFrame, SystemData systemData) {
        setLayout(new GridBagLayout());
        setBackground(new Color(24, 43, 73));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("BANKING MANAGEMENT SYSTEM", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(Color.WHITE);

        txtAccNum = new JTextField(15);
        txtPin = new JPasswordField(15);

        JButton btnLogin = new JButton("Login");
        JButton btnRegister = new JButton("Register New Account");

        btnLogin.setBackground(new Color(0, 122, 255));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("SansSerif", Font.BOLD, 13));

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; 
        JLabel lblAcc = new JLabel("Account No / User:"); lblAcc.setForeground(Color.WHITE); add(lblAcc, gbc);
        gbc.gridx = 1; gbc.gridy = 1; add(txtAccNum, gbc);

        gbc.gridx = 0; gbc.gridy = 2; 
        JLabel lblP = new JLabel("4-Digit PIN / Pass:"); lblP.setForeground(Color.WHITE); add(lblP, gbc);
        gbc.gridx = 1; gbc.gridy = 2; add(txtPin, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2; add(btnLogin, gbc);
        gbc.gridy = 4; add(btnRegister, gbc);

        btnLogin.addActionListener(e -> {
            String accNum = txtAccNum.getText().trim();
            String pin = new String(txtPin.getPassword()).trim();

            if (accNum.equals("admin108mht") && pin.equals("13790")) {
                clearFields();
                mainFrame.showAdminUI();
                return;
            }

            BankAccount user = systemData.authenticateUser(accNum, pin);
            if (user != null) {
                clearFields();
                mainFrame.showUserUI(user);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Account Number or PIN.", "Authentication Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnRegister.addActionListener(e -> mainFrame.showCard("REGISTER"));
    }

    private void clearFields() {
        txtAccNum.setText("");
        txtPin.setText("");
    }
}
