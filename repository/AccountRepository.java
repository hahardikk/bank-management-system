package repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import domain.Account;

public class AccountRepository {
    // String- accountNumber- a key, Account- object- value of key
    private final Map<String, Account> accountsBynumber = new HashMap<>();

    public void save(Account account){
        accountsBynumber.put(account.getAccountNumber(), account);
    }

    public List<Account> findAll() {
        return new ArrayList<>(accountsBynumber.values());
    }

    public Optional<Account> findByNumber(String accountNumber) {
        // ofNullable used taki erroe na aye agr null value bhi hoti h, in .get(), key is accountNumber
        return Optional.ofNullable(accountsBynumber.get(accountNumber));
    }

    public List<Account> findByCustomerId(String customerId) {
        List<Account> result = new ArrayList<>();
        for(Account a: accountsBynumber.values()){
            if(a.getCustomerId().equals(customerId))
                result.add(a);
        }
        return result;
    }
}
