package gui;

import accounts.BankAccount;
import accounts.InsufficientFundsException;
import accounts.Transaction;
import utilities.SystemData;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.datatransfer.StringSelection;

public class UserUI extends JPanel {
    private SystemData systemData;
    private SystemGUI mainFrame;
    private BankAccount currentUser;

    private JLabel lblAccHolder, lblAccNum, lblAccType, lblBalance;
    private JTextField txtAmount, txtMemo;

    public UserUI(SystemGUI mainFrame, SystemData systemData) {
        this.mainFrame = mainFrame;
        this.systemData = systemData;

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(24, 43, 73));
        header.setBorder(new EmptyBorder(10, 15, 10, 15));

        JLabel title = new JLabel("Customer Account Workspace");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(Color.WHITE);

        JPanel topRightBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        topRightBox.setOpaque(false);

        JButton btnTxHistory = new JButton("Transaction History");
        btnTxHistory.setBackground(new Color(230, 240, 255));

        JButton btnLogout = new JButton("Logout");
        btnLogout.setBackground(new Color(220, 80, 80));
        btnLogout.setForeground(Color.WHITE);

        topRightBox.add(btnTxHistory);
        topRightBox.add(btnLogout);

        header.add(title, BorderLayout.WEST);
        header.add(topRightBox, BorderLayout.EAST);

        JPanel infoPanel = new JPanel(new GridLayout(2, 4, 10, 8));
        infoPanel.setBorder(BorderFactory.createTitledBorder(" Account Summary "));

        lblAccHolder = new JLabel("-");
        lblAccNum = new JLabel("-");
        lblAccType = new JLabel("-");
        lblBalance = new JLabel("-");
        lblBalance.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblBalance.setForeground(new Color(0, 120, 50));

        infoPanel.add(new JLabel("Cardholder:")); infoPanel.add(lblAccHolder);
        infoPanel.add(new JLabel("Account No:")); infoPanel.add(lblAccNum);
        infoPanel.add(new JLabel("Account Type:")); infoPanel.add(lblAccType);
        infoPanel.add(new JLabel("Balance (BDT):")); infoPanel.add(lblBalance);

        JPanel transPanel = new JPanel(new GridBagLayout());
        transPanel.setBorder(BorderFactory.createTitledBorder(" Account Transactions "));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtAmount = new JTextField(15);
        txtMemo = new JTextField(15);

        JButton btnDeposit = new JButton("Deposit Cash");
        JButton btnWithdraw = new JButton("Withdraw Cash");
        JButton btnTransfer = new JButton("Transfer Funds");

        gbc.gridx = 0; gbc.gridy = 0; transPanel.add(new JLabel("Amount (BDT ৳):"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; transPanel.add(txtAmount, gbc);

        gbc.gridx = 0; gbc.gridy = 1; transPanel.add(new JLabel("Memo (Optional):"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; transPanel.add(txtMemo, gbc);

        JPanel btnBox = new JPanel(new FlowLayout());
        btnBox.add(btnDeposit); btnBox.add(btnWithdraw); btnBox.add(btnTransfer);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        transPanel.add(btnBox, gbc);

        btnDeposit.addActionListener(e -> handleDeposit());
        btnWithdraw.addActionListener(e -> handleWithdraw());
        btnTransfer.addActionListener(e -> openTransferDialog());
        btnTxHistory.addActionListener(e -> showHistoryDialog());
        btnLogout.addActionListener(e -> mainFrame.showCard("LOGIN"));

        add(header, BorderLayout.NORTH);
        add(infoPanel, BorderLayout.CENTER);
        add(transPanel, BorderLayout.SOUTH);
    }

    public void setUser(BankAccount user) {
        this.currentUser = user;
        refreshUI();
    }

    private void refreshUI() {
        if (currentUser == null) return;
        lblAccHolder.setText(currentUser.getAccountHolderName());
        lblAccNum.setText(currentUser.getMaskedAccountNumber());
        lblAccType.setText(currentUser.getAccountType());
        lblBalance.setText(String.format("৳%.2f BDT", currentUser.getBalance()));
    }

    private void handleDeposit() {
        try {
            double amount = Double.parseDouble(txtAmount.getText().trim());
            currentUser.deposit(amount);
            systemData.saveDataToFileAsync();
            JOptionPane.showMessageDialog(this, String.format("Deposited ৳%.2f BDT successfully.", amount));
            refreshUI();
            txtAmount.setText("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleWithdraw() {
        try {
            double amount = Double.parseDouble(txtAmount.getText().trim());
            currentUser.withdraw(amount);
            systemData.saveDataToFileAsync();
            JOptionPane.showMessageDialog(this, String.format("Withdrew ৳%.2f BDT successfully.", amount));
            refreshUI();
            txtAmount.setText("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openTransferDialog() {
        try {
            double amount = Double.parseDouble(txtAmount.getText().trim());
            String targetAccNum = JOptionPane.showInputDialog(this, "Enter Target Account Number:");
            if (targetAccNum == null || targetAccNum.trim().isEmpty()) return;

            BankAccount targetAcc = systemData.findAccount(targetAccNum.trim());
            if (targetAcc == null) {
                JOptionPane.showMessageDialog(this, "Target Account not found.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            currentUser.transferMoney(amount, targetAcc, txtMemo.getText().trim());
            systemData.saveDataToFileAsync();
            JOptionPane.showMessageDialog(this, "Transfer completed successfully!");
            refreshUI();
            txtAmount.setText("");
            txtMemo.setText("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Transfer Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showHistoryDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Statement History", true);
        dialog.setSize(600, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        String[] cols = {"Timestamp", "Type", "Amount (৳)", "Post Balance (৳)", "Memo"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);

        for (Transaction t : currentUser.getTransactionHistory()) {
            model.addRow(new Object[]{
                t.getTimestamp(), t.getType(), String.format("৳%.2f", t.getAmount()), 
                String.format("৳%.2f", t.getPostBalance()), t.getMemo()
            });
        }

        JButton btnCopyStatement = new JButton("Copy Plain-Text Statement");
        btnCopyStatement.addActionListener(e -> {
            // Uses BankAccount.buildStatementText(), which is built with StringBuilder.
            String statement = currentUser.buildStatementText();
            Toolkit.getDefaultToolkit().getSystemClipboard()
                .setContents(new StringSelection(statement), null);
            JOptionPane.showMessageDialog(dialog, "Statement text copied to clipboard.");
        });

        dialog.add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        dialog.add(btnCopyStatement, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
}
