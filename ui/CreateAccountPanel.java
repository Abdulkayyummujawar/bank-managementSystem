package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import account.Account;
import account.AccountType;
import customer.Customer;
import exception.InvalidAmountException;
import main.Registry;

/**
 * CreateAccountPanel (screen 1).
 *
 * Form for opening an account. It reuses the same Account, Customer and
 * Registry classes as the console version, so the rules (unique account
 * number, positive amounts) are identical.
 */
public class CreateAccountPanel extends JPanel {

    private final Registry<Account> registry;
    private final MainFrame frame;

    private final JTextField accountNumberField = UiTheme.textField(18);
    private final JTextField nameField = UiTheme.textField(18);
    private final JTextField addressField = UiTheme.textField(18);
    private final JTextField phoneField = UiTheme.textField(18);
    private final JComboBox<AccountType> typeBox = new JComboBox<AccountType>(AccountType.values());

    public CreateAccountPanel(Registry<Account> registry, MainFrame frame) {
        this.registry = registry;
        this.frame = frame;

        setLayout(new BorderLayout(0, 12));
        setBackground(UiTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        add(buildForm(), BorderLayout.NORTH);
        add(buildHint(), BorderLayout.CENTER);
    }

    private JPanel buildForm() {
        JPanel card = UiTheme.card();
        card.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        card.add(UiTheme.heading("Open a new account"), gbc);

        gbc.gridwidth = 1;
        addRow(card, gbc, 1, "Account number", accountNumberField);
        addRow(card, gbc, 2, "Customer name", nameField);
        addRow(card, gbc, 3, "Address (optional)", addressField);
        addRow(card, gbc, 4, "Phone (optional)", phoneField);

        gbc.gridx = 0;
        gbc.gridy = 5;
        card.add(UiTheme.fieldLabel("Account type"), gbc);
        gbc.gridx = 1;
        typeBox.setFont(UiTheme.FIELD);
        card.add(typeBox, gbc);

        JButton createButton = UiTheme.button("Create Account", UiTheme.ACCENT);
        JButton clearButton = UiTheme.button("Clear", UiTheme.NEUTRAL);
        createButton.addActionListener(e -> createAccount());
        clearButton.addActionListener(e -> clearForm());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(createButton);
        buttons.add(clearButton);

        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(16, 6, 4, 6);
        card.add(buttons, gbc);

        return card;
    }

    private void addRow(JPanel card, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        card.add(UiTheme.fieldLabel(label), gbc);
        gbc.gridx = 1;
        card.add(field, gbc);
    }

    private JLabel buildHint() {
        JLabel hint = new JLabel("<html>Account numbers must be unique &mdash; a duplicate number is refused."
                + "<br>Address and phone may be left blank; they are stored as &quot;Not provided&quot;."
                + "<br>Every new account opens with a balance of Rs.0.00.</html>");
        hint.setFont(UiTheme.SUBTITLE);
        hint.setForeground(new Color(0x5D6D7E));
        hint.setBorder(BorderFactory.createEmptyBorder(6, 8, 0, 0));
        return hint;
    }

    private void createAccount() {
        String numberText = accountNumberField.getText().trim();
        String name = nameField.getText().trim();

        if (numberText.isEmpty()) {
            showError("Please enter an account number.");
            return;
        }
        if (name.isEmpty()) {
            showError("Please enter the customer name.");
            return;
        }

        int accountNumber;
        try {
            accountNumber = Integer.parseInt(numberText);
        } catch (NumberFormatException ex) {
            showError("Account number must be a whole number, for example 1001.");
            return;
        }

        if (registry.exists(accountNumber)) {
            showError("Account number " + accountNumber + " already exists."
                    + " Please choose a different number.");
            return;
        }

        String address = addressField.getText().trim();
        String phone = phoneField.getText().trim();
        AccountType accountType = (AccountType) typeBox.getSelectedItem();

        try {
            Customer customer = new Customer(
                    name,
                    address.isEmpty() ? "Not provided" : address,
                    phone.isEmpty() ? "Not provided" : phone);
            Account account = new Account(accountNumber, customer, accountType);

            if (!registry.add(account)) {
                showError("The account could not be added to the registry.");
                return;
            }

            clearForm();
            frame.refreshAccountViews();
            frame.showStatus("Account " + accountNumber + " created for " + name
                    + " (" + accountType + ").");

            JOptionPane.showMessageDialog(this,
                    "Account created successfully.\n\n"
                            + "Account number : " + accountNumber + "\n"
                            + "Customer       : " + name + "\n"
                            + "Customer ID    : " + customer.getCustomerId() + "\n"
                            + "Account type   : " + accountType + "\n"
                            + "Balance        : Rs.0.00",
                    "Account Created",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (InvalidAmountException ex) {
            showError(ex.getMessage());
        }
    }

    private void clearForm() {
        accountNumberField.setText("");
        nameField.setText("");
        addressField.setText("");
        phoneField.setText("");
        typeBox.setSelectedIndex(0);
        accountNumberField.requestFocusInWindow();
    }

    private void showError(String message) {
        frame.showStatus("Error: " + message);
        JOptionPane.showMessageDialog(this, message, "Cannot create account",
                JOptionPane.WARNING_MESSAGE);
    }
}
