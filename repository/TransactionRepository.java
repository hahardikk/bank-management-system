package repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import domain.Transaction;

public class TransactionRepository {
    // String- accountNumber- a key, Transaction- list of transaction

    // so now ye key le rha h getAccountNumber() where if accountNumber is present
    // to vo uske against ki transaction return kr dega
    // jaise hi vo list of transaction return ho rhi h hm usme ek new transaction
    // add kr rhe h .add(transaction)
    private final Map<String, List<Transaction>> txByAccount = new HashMap<>();

    public void add(Transaction transaction) {
        // using ComputeIfAbsent - takes a key where data is added and function
        // else if key is not present then computeIfAbsent makes new arrayList and adds
        // new transaction against that key as a first transaction of that account
        List<Transaction> list = txByAccount.computeIfAbsent(transaction.getAccountNumber(), k -> new ArrayList<>());
        list.add(transaction);
    }

    public List<Transaction> findByAccount(String accountNo) {
        return new ArrayList<>(txByAccount.getOrDefault(accountNo, Collections.emptyList()));
    }
}