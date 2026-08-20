package gui;

import accounts.BankAccount;
import accounts.CheckingAccount;
import accounts.SavingsAccount;
import utilities.SystemData;

import javax.swing.*;
import java.awt.*;

public class RegistrationUI extends JPanel {
    public RegistrationUI(SystemGUI mainFrame, SystemData systemData) {
        setLayout(new GridBagLayout());
        setBackground(new Color(245, 247, 250));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Account Registration Portal", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));

        JTextField txtName = new JTextField(15);
        JPasswordField txtNewPin = new JPasswordField(15);
        JTextField txtDeposit = new JTextField(15);
        JComboBox<String> comboType = new JComboBox<>(new String[]{"Savings Account", "Checking Account"});

        JButton btnSubmit = new JButton("Create Account");
        JButton btnCancel = new JButton("Back to Login");

        btnSubmit.setBackground(new Color(0, 150, 75));
        btnSubmit.setForeground(Color.WHITE);

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; add(title, gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.gridy = 1; add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; add(txtName, gbc);

        gbc.gridx = 0; gbc.gridy = 2; add(new JLabel("Set 4-Digit PIN:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; add(txtNewPin, gbc);

        gbc.gridx = 0; gbc.gridy = 3; add(new JLabel("Account Type:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3; add(comboType, gbc);

        gbc.gridx = 0; gbc.gridy = 4; add(new JLabel("Initial Deposit (BDT ৳):"), gbc);
        gbc.gridx = 1; gbc.gridy = 4; add(txtDeposit, gbc);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2; add(btnSubmit, gbc);
        gbc.gridy = 6; add(btnCancel, gbc);

        btnSubmit.addActionListener(e -> {
            try {
                String name = txtName.getText().trim();
                String pin = new String(txtNewPin.getPassword()).trim();
                double deposit = Double.parseDouble(txtDeposit.getText().trim());

                if (name.isEmpty() || pin.length() < 4) {
                    JOptionPane.showMessageDialog(this, "Please enter a valid Name and 4-digit PIN.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String accNum = (comboType.getSelectedIndex() == 0 ? "SAV-" : "CHK-") + (1000 + systemData.getAccountCount() + 1);
                BankAccount newAcc;

                if (comboType.getSelectedIndex() == 0) {
                    newAcc = new SavingsAccount(accNum, name, pin, deposit, 500.0);
                } else {
                    newAcc = new CheckingAccount(accNum, name, pin, deposit, 1000.0);
                }

                if (systemData.addAccount(newAcc)) {
                    JOptionPane.showMessageDialog(this, "Account created successfully!\nYour Account Number: " + accNum);
                    txtName.setText("");
                    txtNewPin.setText("");
                    txtDeposit.setText("");
                    mainFrame.showCard("LOGIN");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid initial deposit in BDT.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnCancel.addActionListener(e -> mainFrame.showCard("LOGIN"));
    }
}
