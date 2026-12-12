package main;

import java.util.ArrayList;

import account.Account;
import exception.AccountNotFoundException;

/**
 * Registry (Module 5: generics, Module 1: ArrayList).
 *
 * A generic container that only accepts Account objects (or subclasses),
 * because of the bound {@code T extends Account}. It keeps every account
 * in memory for the lifetime of the program.
 */
public class Registry<T extends Account> {

    private final ArrayList<T> accounts = new ArrayList<>();   // Module 1: ArrayList

    /**
     * Adds an account, refusing duplicates and nulls.
     *
     * @return true when the account was stored
     */
    public boolean add(T account) {
        if (account == null) {
            return false;
        }
        if (exists(account.getAccountNumber())) {
            return false;   // duplicate account number rejected
        }
        accounts.add(account);
        return true;
    }

    /**
     * Module 1: input validation helper - is this account number already used?
     */
    public boolean exists(int accountNumber) {
        for (T account : accounts) {
            if (account.getAccountNumber() == accountNumber) {
                return true;
            }
        }
        return false;
    }

    /**
     * Finds an account or reports it as missing (Module 4: throws).
     */
    public T find(int accountNumber) throws AccountNotFoundException {
        for (T account : accounts) {
            if (account.getAccountNumber() == accountNumber) {
                return account;
            }
        }
        throw new AccountNotFoundException("Account number " + accountNumber + " was not found.");
    }

    public int size() {
        return accounts.size();
    }

    /**
     * Returns a copy of the stored accounts, so callers cannot modify the
     * registry by adding to or removing from the returned list.
     */
    public ArrayList<T> getAll() {
        return new ArrayList<>(accounts);
    }
}
