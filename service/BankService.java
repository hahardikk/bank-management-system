package service;
// service is used to define the main logic of application - a template used to define the functionality of bank (preDefined Behviours)

import java.util.List;

import domain.Account;
import domain.Transaction;

public interface BankService {
    String openAccount(String name, String email, String accountType);

    // list milegi account object ki, returns list of account.
    List<Account> listAccounts();

    void deposit(String accountNumber, Double amount, String note);

    void withdraw(String accountNumber, Double amount, String string);

    void transfer(String from, String to, Double amount, String string);

    List<Transaction> getStatement(String account);

    List<Account> searchAccountsByCustomerName(String q);
}
