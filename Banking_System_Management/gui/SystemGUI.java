package gui;

import accounts.BankAccount;
import utilities.SystemData;

import javax.swing.*;
import java.awt.*;

public class SystemGUI extends JFrame {
    private CardLayout cardLayout;
    private JPanel cardsPanel;

    private UserUI userUI;
    private AdminUI adminUI;

    public SystemGUI(SystemData systemData) {
        setTitle("Banking Management System");
        setSize(880, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        cardsPanel = new JPanel(cardLayout);

        LoginUI loginUI = new LoginUI(this, systemData);
        RegistrationUI registrationUI = new RegistrationUI(this, systemData);
        userUI = new UserUI(this, systemData);
        adminUI = new AdminUI(this, systemData);

        cardsPanel.add(loginUI, "LOGIN");
        cardsPanel.add(registrationUI, "REGISTER");
        cardsPanel.add(userUI, "USER_ATM");
        cardsPanel.add(adminUI, "ADMIN_PANEL");

        add(cardsPanel);
        showCard("LOGIN");
    }

    public void showCard(String cardName) {
        cardLayout.show(cardsPanel, cardName);
    }

    public void showUserUI(BankAccount user) {
        userUI.setUser(user);
        showCard("USER_ATM");
    }

    public void showAdminUI() {
        adminUI.refreshAdminData();
        showCard("ADMIN_PANEL");
    }
}
