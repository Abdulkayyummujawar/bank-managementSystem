package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.math.RoundingMode;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import account.Account;
import customer.Customer;
import exception.AccountNotFoundException;
import exception.InsufficientBalanceException;
import exception.InvalidAmountException;
import main.Registry;

/**
 * TransactionPanel (screen 2).
 *
 * Loads one account and then deposits or withdraws money. The two custom
 * exceptions are caught here and shown as dialogs, which is the GUI
 * equivalent of the console "Error: ..." lines.
 */
public class TransactionPanel extends JPanel {

    private final Registry<Account> registry;
    private final MainFrame frame;

    private final JTextField accountNumberField = UiTheme.textField(12);
    private final JTextField amountField = UiTheme.textField(12);
    private final JTextArea detailsArea = new JTextArea(5, 34);
    private final JButton depositButton = UiTheme.button("Deposit", UiTheme.SUCCESS);
    private final JButton withdrawButton = UiTheme.button("Withdraw", UiTheme.DANGER);

    private Account currentAccount;

    public TransactionPanel(Registry<Account> registry, MainFrame frame) {
        this.registry = registry;
        this.frame = frame;

        setLayout(new BorderLayout(0, 12));
        setBackground(UiTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        add(buildContent(), BorderLayout.NORTH);
    }

    private JPanel buildContent() {
        JPanel card = UiTheme.card();
        card.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 3;
        card.add(UiTheme.heading("Deposit / Withdraw"), gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 1;
        card.add(UiTheme.fieldLabel("Account number"), gbc);

        gbc.gridx = 1;
        card.add(accountNumberField, gbc);

        gbc.gridx = 2;
        JButton findButton = UiTheme.button("Find Account", UiTheme.PRIMARY);
        findButton.addActionListener(e -> loadAccount());
        card.add(findButton, gbc);

        detailsArea.setEditable(false);
        detailsArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        detailsArea.setBackground(new Color(0xF7F9FB));
        detailsArea.setForeground(new Color(0x1B2631));
        detailsArea.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JScrollPane scroll = new JScrollPane(detailsArea);
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER, 1, true));

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 3;
        gbc.insets = new Insets(12, 6, 6, 6);
        card.add(scroll, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.gridx = 0;
        gbc.gridy = 3;
        card.add(UiTheme.fieldLabel("Amount (Rs.)"), gbc);

        gbc.gridx = 1;
        card.add(amountField, gbc);

        depositButton.addActionListener(e -> doDeposit());
        withdrawButton.addActionListener(e -> doWithdraw());
        depositButton.setEnabled(false);
        withdrawButton.setEnabled(false);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(depositButton);
        buttons.add(withdrawButton);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 3;
        gbc.insets = new Insets(16, 6, 4, 6);
        card.add(buttons, gbc);

        showDetails(null);
        return card;
    }

    private void loadAccount() {
        String text = accountNumberField.getText().trim();
        int number;
        try {
            number = Integer.parseInt(text);
        } catch (NumberFormatException ex) {
            showError("Account number must be a whole number, for example 1001.");
            return;
        }

        try {
            currentAccount = registry.find(number);
            showDetails(currentAccount);
            depositButton.setEnabled(true);
            withdrawButton.setEnabled(true);
            frame.showStatus("Loaded account " + number + " for "
                    + currentAccount.getCustomer().getName() + ".");
        } catch (AccountNotFoundException ex) {
            currentAccount = null;
            showDetails(null);
            depositButton.setEnabled(false);
            withdrawButton.setEnabled(false);
            showError(ex.getMessage());
        }
    }

    private void doDeposit() {
        if (currentAccount == null) {
            showError("Find an account before making a transaction.");
            return;
        }
        BigDecimal amount = readAmount();
        if (amount == null) {
            return;
        }

        try {
            currentAccount.deposit(amount);
            amountField.setText("");
            showDetails(currentAccount);
            frame.refreshAccountViews();
            frame.showStatus("Deposited Rs." + money(amount)
                    + " into account " + currentAccount.getAccountNumber()
                    + ". Balance: Rs." + money(currentAccount.getBalance()));
        } catch (InvalidAmountException ex) {
            showError(ex.getMessage());
        }
    }

    private void doWithdraw() {
        if (currentAccount == null) {
            showError("Find an account before making a transaction.");
            return;
        }
        BigDecimal amount = readAmount();
        if (amount == null) {
            return;
        }

        try {
            currentAccount.withdraw(amount);
            amountField.setText("");
            showDetails(currentAccount);
            frame.refreshAccountViews();
            frame.showStatus("Withdrew Rs." + money(amount)
                    + " from account " + currentAccount.getAccountNumber()
                    + ". Balance: Rs." + money(currentAccount.getBalance()));
        } catch (InvalidAmountException | InsufficientBalanceException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Reads the amount as a BigDecimal, so text such as "NaN" or "Infinity"
     * is rejected before it can corrupt the balance.
     */
    private BigDecimal readAmount() {
        String text = amountField.getText().trim();
        if (text.isEmpty()) {
            showError("Please enter an amount.");
            return null;
        }
        try {
            return new BigDecimal(text);
        } catch (NumberFormatException ex) {
            showError("Amount must be a number, for example 5000 or 1200.50.");
            return null;
        }
    }

    private void showDetails(Account account) {
        if (account == null) {
            detailsArea.setText("No account loaded." + System.lineSeparator()
                    + System.lineSeparator()
                    + "Enter an account number and press \"Find Account\".");
            return;
        }
        Customer customer = account.getCustomer();
        detailsArea.setText(
                "Account number : " + account.getAccountNumber() + System.lineSeparator()
                        + "Customer       : " + customer.getName()
                        + "  (" + customer.getCustomerId() + ")" + System.lineSeparator()
                        + "Address        : " + customer.getAddress() + System.lineSeparator()
                        + "Phone          : " + customer.getPhone() + System.lineSeparator()
                        + "Account type   : " + account.getAccountType() + System.lineSeparator()
                        + "Balance        : Rs." + money(account.getBalance()));
    }

    private String money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private void showError(String message) {
        frame.showStatus("Error: " + message);
        JOptionPane.showMessageDialog(this, message, "Transaction failed",
                JOptionPane.WARNING_MESSAGE);
    }
}
