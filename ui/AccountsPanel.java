package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

import account.Account;
import main.Registry;

/**
 * AccountsPanel (screen 3).
 *
 * Shows every account in a sortable JTable and a summary of the total money
 * held. refresh() is called whenever another screen changes the data.
 */
public class AccountsPanel extends JPanel {

    private final Registry<Account> registry;
    private final AccountTableModel model = new AccountTableModel();
    private final JTable table = new JTable(model);
    private final JLabel summary = new JLabel();

    public AccountsPanel(Registry<Account> registry) {
        this.registry = registry;

        setLayout(new BorderLayout(0, 12));
        setBackground(UiTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel card = UiTheme.card();
        card.setLayout(new BorderLayout(0, 12));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UiTheme.heading("All accounts"), BorderLayout.WEST);

        JButton refreshButton = UiTheme.button("Refresh", UiTheme.PRIMARY);
        refreshButton.addActionListener(e -> refresh());
        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        headerRight.setOpaque(false);
        headerRight.add(refreshButton);
        header.add(headerRight, BorderLayout.EAST);

        table.setRowHeight(28);
        table.setFont(UiTheme.FIELD);
        table.setShowGrid(true);
        table.setGridColor(new Color(0xE8EDF2));
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(new Color(0xD6E6F5));
        table.setSelectionForeground(new Color(0x1B2631));
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setFont(UiTheme.BOLD_LABEL);
        table.getTableHeader().setBackground(new Color(0xEAF0F6));
        table.getTableHeader().setReorderingAllowed(false);

        // The balance is kept as a number so the column sorts correctly;
        // this renderer is what actually shows it with two decimals.
        table.setDefaultRenderer(BigDecimal.class, new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value == null ? "" : money((BigDecimal) value));
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER, 1, true));

        summary.setFont(UiTheme.LABEL);
        summary.setForeground(new Color(0x2C3E50));

        card.add(header, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        card.add(summary, BorderLayout.SOUTH);

        add(card, BorderLayout.CENTER);
        refresh();
    }

    /**
     * Reloads the table from the registry and recalculates the summary.
     */
    public void refresh() {
        List<Account> accounts = registry.getAll();
        model.setAccounts(accounts);

        BigDecimal total = BigDecimal.ZERO;
        for (Account account : accounts) {
            total = total.add(account.getBalance());
        }
        summary.setText("Accounts: " + accounts.size()
                + "     Total money held: Rs." + money(total));
    }

    private static String money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
