package ui;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import account.Account;

/**
 * AccountTableModel (Swing table model).
 *
 * Gives the JTable a read-only, five column view of the accounts stored in
 * the registry. AbstractTableModel is used instead of DefaultTableModel so
 * the cells cannot be edited and the column names stay fixed.
 */
public class AccountTableModel extends AbstractTableModel {

    private static final String[] COLUMNS = {
        "Account No", "Customer Name", "Customer ID", "Type", "Balance (Rs.)"
    };

    private List<Account> rows = new ArrayList<Account>();

    public void setAccounts(List<Account> accounts) {
        this.rows = new ArrayList<Account>(accounts);
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Account account = rows.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return account.getAccountNumber();
            case 1:
                return account.getCustomer().getName();
            case 2:
                return account.getCustomer().getCustomerId();
            case 3:
                return account.getAccountType();
            case 4:
                return account.getBalance();
            default:
                return "";
        }
    }

    /**
     * The account number and the balance are returned as numbers, so those
     * columns sort correctly when the table header is clicked. The balance
     * itself is formatted for display by the cell renderer in AccountsPanel.
     */
    @Override
    public Class<?> getColumnClass(int columnIndex) {
        if (columnIndex == 0) {
            return Integer.class;
        }
        if (columnIndex == 4) {
            return BigDecimal.class;
        }
        return String.class;
    }
}
