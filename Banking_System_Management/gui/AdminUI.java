package gui;

import accounts.BankAccount;
import accounts.InterestBearing;
import accounts.Transaction;
import utilities.SystemData;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AdminUI extends JPanel {
    private SystemData systemData;
    private SystemGUI mainFrame;

    private JLabel lblTotalAccounts, lblTotalLiquidity;
    private DefaultTableModel adminAccountsModel, adminLogsModel;
    private JTable tableAcc;

    public AdminUI(SystemGUI mainFrame, SystemData systemData) {
        this.mainFrame = mainFrame;
        this.systemData = systemData;

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(120, 20, 20));
        header.setBorder(new EmptyBorder(10, 15, 10, 15));

        JLabel title = new JLabel("System Administrator Panel");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(Color.WHITE);

        JButton btnLogout = new JButton("Exit Admin Mode");
        btnLogout.addActionListener(e -> mainFrame.showCard("LOGIN"));

        header.add(title, BorderLayout.WEST);
        header.add(btnLogout, BorderLayout.EAST);

        JPanel stats = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        lblTotalAccounts = new JLabel("Total Accounts: 0");
        lblTotalLiquidity = new JLabel("Total Liquidity: ৳0.00 BDT");
        lblTotalLiquidity.setFont(new Font("SansSerif", Font.BOLD, 14));

        stats.add(lblTotalAccounts);
        stats.add(lblTotalLiquidity);

        JTabbedPane tabs = new JTabbedPane();

        String[] accCols = {"Acc Num", "Holder Name", "Type", "Balance (BDT ৳)", "Status"};
        adminAccountsModel = new DefaultTableModel(accCols, 0);
        tableAcc = new JTable(adminAccountsModel);

        JPanel accPanel = new JPanel(new BorderLayout(5, 5));
        accPanel.add(new JScrollPane(tableAcc), BorderLayout.CENTER);

        JPanel adminActionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton btnFreeze = new JButton("Freeze");
        JButton btnUnfreeze = new JButton("Unfreeze");
        JButton btnDelete = new JButton("Delete");
        JButton btnApplyInterest = new JButton("Apply Interest");

        adminActionPanel.add(btnFreeze);
        adminActionPanel.add(btnUnfreeze);
        adminActionPanel.add(btnDelete);
        adminActionPanel.add(btnApplyInterest);

        accPanel.add(adminActionPanel, BorderLayout.SOUTH);

        btnFreeze.addActionListener(e -> setStatus(false));
        btnUnfreeze.addActionListener(e -> setStatus(true));
        btnDelete.addActionListener(e -> deleteAccount());
        btnApplyInterest.addActionListener(e -> applyInterestToSelected());

        String[] logCols = {"Acc Num", "Timestamp", "Type", "Amount (BDT ৳)", "Memo"};
        adminLogsModel = new DefaultTableModel(logCols, 0);

        tabs.addTab("Manage Accounts", accPanel);
        tabs.addTab("Global Audit Logs", new JScrollPane(new JTable(adminLogsModel)));

        add(header, BorderLayout.NORTH);
        add(stats, BorderLayout.SOUTH);
        add(tabs, BorderLayout.CENTER);
    }

    public void refreshAdminData() {
        lblTotalAccounts.setText("Total Accounts: " + systemData.getAccountCount());
        lblTotalLiquidity.setText(String.format("Total Liquidity: ৳%.2f BDT", systemData.getTotalBankLiquidity()));

        adminAccountsModel.setRowCount(0);
        adminLogsModel.setRowCount(0);

        for (BankAccount acc : systemData.getAllAccounts()) {
            adminAccountsModel.addRow(new Object[]{
                acc.getAccountNumber(), acc.getAccountHolderName(), acc.getAccountType(),
                String.format("৳%.2f", acc.getBalance()), acc.isActive() ? "ACTIVE" : "FROZEN"
            });

            for (Transaction t : acc.getTransactionHistory()) {
                adminLogsModel.addRow(new Object[]{
                    acc.getAccountNumber(), t.getTimestamp(), t.getType(), 
                    String.format("৳%.2f", t.getAmount()), t.getMemo()
                });
            }
        }
    }

    private void setStatus(boolean active) {
        int selectedRow = tableAcc.getSelectedRow();
        if (selectedRow != -1) {
            String accNum = (String) adminAccountsModel.getValueAt(selectedRow, 0);
            BankAccount acc = systemData.findAccount(accNum);
            if (acc != null) {
                acc.setActive(active);
                systemData.saveDataToFileAsync();
                refreshAdminData();
            }
        }
    }

    private void deleteAccount() {
        int selectedRow = tableAcc.getSelectedRow();
        if (selectedRow != -1) {
            String accNum = (String) adminAccountsModel.getValueAt(selectedRow, 0);
            if (systemData.deleteAccount(accNum)) {
                refreshAdminData();
            }
        }
    }

    /**
     * Applies interest to the selected account, but only if it
     * actually implements InterestBearing (e.g. SavingsAccount).
     * Demonstrates interface-based polymorphism via instanceof.
     */
    private void applyInterestToSelected() {
        int selectedRow = tableAcc.getSelectedRow();
        if (selectedRow == -1) return;

        String accNum = (String) adminAccountsModel.getValueAt(selectedRow, 0);
        BankAccount acc = systemData.findAccount(accNum);
        if (acc == null) return;

        if (acc instanceof InterestBearing) {
            InterestBearing bearer = (InterestBearing) acc;
            double credited = bearer.applyInterest();
            systemData.saveDataToFileAsync();
            refreshAdminData();
            JOptionPane.showMessageDialog(this,
                String.format("Credited ৳%.2f interest to Acc %s (rate: %.1f%% APR).",
                    credited, acc.getMaskedAccountNumber(), bearer.getInterestRate() * 100));
        } else {
            JOptionPane.showMessageDialog(this,
                acc.getAccountType() + " accounts do not earn interest.",
                "Not Applicable", JOptionPane.WARNING_MESSAGE);
        }
    }
}
