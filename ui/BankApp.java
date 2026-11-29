package ui;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

import account.Account;
import main.Registry;

/**
 * BankApp - entry point of the graphical version.
 *
 * Run with:  java ui.BankApp
 *
 * The console version (main.Menu) is still available and unchanged.
 */
public final class BankApp {

    private BankApp() {
        // utility class
    }

    public static void main(String[] args) {
        // The cross-platform look and feel is used so the custom button
        // colours defined in UiTheme are drawn exactly as intended.
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException
                | IllegalAccessException | UnsupportedLookAndFeelException ex) {
            // keep whatever look and feel is already active
        }

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                Registry<Account> registry = new Registry<Account>();
                MainFrame frame = new MainFrame(registry);
                frame.setVisible(true);
            }
        });
    }
}
