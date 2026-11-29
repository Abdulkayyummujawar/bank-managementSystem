package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import account.Account;
import main.Registry;

/**
 * MainFrame (the window itself).
 *
 * Holds a header, three tabs (create account, transactions, accounts) and a
 * status bar. The panels share one Registry, so an account created on the
 * first tab appears immediately on the others.
 */
public class MainFrame extends JFrame {

    private final AccountsPanel accountsPanel;
    private final JLabel statusBar = new JLabel("Ready. Create an account to get started.");

    public MainFrame(Registry<Account> registry) {
        this.accountsPanel = new AccountsPanel(registry);

        setTitle("Bank Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(820, 580));
        setSize(940, 660);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);

        CreateAccountPanel createAccountPanel = new CreateAccountPanel(registry, this);
        TransactionPanel transactionPanel = new TransactionPanel(registry, this);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabs.addTab("  Create Account  ", createAccountPanel);
        tabs.addTab("  Transactions  ", transactionPanel);
        tabs.addTab("  Accounts  ", accountsPanel);
        tabs.setBorder(BorderFactory.createEmptyBorder(12, 16, 0, 16));
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() == accountsPanel) {
                accountsPanel.refresh();
            }
        });
        add(tabs, BorderLayout.CENTER);

        add(buildStatusBar(), BorderLayout.SOUTH);

        accountsPanel.refresh();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setBackground(UiTheme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));

        JLabel title = new JLabel("Bank Management System");
        title.setFont(UiTheme.TITLE);
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Java OOP Mini Project - accounts, transactions and balances");
        subtitle.setFont(UiTheme.SUBTITLE);
        subtitle.setForeground(new Color(0xC9D6E3));

        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);
        return header;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.BORDER),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)));

        statusBar.setFont(UiTheme.SUBTITLE);
        statusBar.setForeground(new Color(0x2C3E50));
        bar.add(statusBar, BorderLayout.WEST);
        return bar;
    }

    /**
     * Writes a one line message into the bottom status bar.
     */
    public void showStatus(String message) {
        statusBar.setText(message);
    }

    /**
     * Tells the accounts table that the data changed.
     */
    public void refreshAccountViews() {
        accountsPanel.refresh();
    }
}
