// implementing defination of bank service - preDefined behaviour 
package service.impl;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import domain.Account;
import domain.Customer;
import domain.Transaction;
import domain.Type;
import exception.AccountNotfound;
import exception.InsufficientFund;
import exception.ValidationException;
import repository.AccountRepository;
import repository.CustomerRepository;
import repository.TransactionRepository;
import service.BankService;
import util.Validation;

public class BankServiceImpl implements BankService {
    private final AccountRepository accountRepository = new AccountRepository();
    private final TransactionRepository transactionRepository = new TransactionRepository();
    private final CustomerRepository customerRepository = new CustomerRepository();

    private final Validation<String> validateName = name -> {
        if (name == null || name.isBlank() || !name.matches("[a-zA-Z]+")) {
            throw new ValidationException("Please Enter a Valid Name!");
        }
    };
    // Validation<String>- ye ek interface h and new Validation<String>()- ye
    // object h and this whole is the implementation used to define the logic of
    // email
     private final Validation<String> validateEmail = email -> {
         if (email == null || !email.matches("^[A-Za-z0-9+.]+@[A-Za-z.-]+\\.[A-Za-z]{2,6}$"))
             throw new ValidationException("Please Enter a Valid Email!");
     };

    private final Validation<String> validateType = type -> {
        if (type == null || !type.equalsIgnoreCase("SAVINGS") || type.equalsIgnoreCase("CURRENT"))
            throw new ValidationException("Type Must be SAVINGS/CURRENT.");
    };

    private final Validation<Double> validateAmount = amount -> {
        if (amount == null || amount < 0)
            throw new ValidationException("Amount must be Positive.");
    };

    @Override
    public String openAccount(String name, String email, String accountType) {
        validateName.validate(name);
        validateEmail.validate(email);
        validateType.validate(accountType);
        // create customer
        String customerId = UUID.randomUUID().toString();
        Customer c = new Customer(customerId, name, email);
        customerRepository.save(c);

        // String accountNumber = UUID.randomUUID().toString();
        String accountNumber = getAccountNumber();
        Account account = new Account(accountNumber, customerId, (double) 0, accountType);
        // SAVE
        accountRepository.save(account);

        // accountNumber string form m return ho jayega
        return accountNumber;
    }

    private String getAccountNumber() {
        int size = accountRepository.findAll().size() + 1;
        return String.format("AC%06d", size);
    }

    @Override
    public List<Account> listAccounts() {
        return accountRepository.findAll().stream()
                .sorted(Comparator.comparing(Account::getAccountNumber))
                .collect(Collectors.toList());
    }

    @Override
    public void deposit(String accountNumber, Double amount, String note) {
        validateAmount.validate(amount);
        Account account = accountRepository.findByNumber(accountNumber)
                .orElseThrow(() -> new AccountNotfound("Account Not Found: " + accountNumber));
        account.setBalance(account.getBalance() + amount);
        Transaction transaction = new Transaction(UUID.randomUUID().toString(), account.getAccountNumber(), amount,
                Type.DEPOSIT, LocalDateTime.now(), note);
        transactionRepository.add(transaction);

    }

    @Override
    public void withdraw(String accountNumber, Double amount, String note) {
        validateAmount.validate(amount);
        Account account = accountRepository.findByNumber(accountNumber)
                .orElseThrow(() -> new AccountNotfound("Account Not Found: " + accountNumber));
        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFund("Insufficient Balance");
        }
        account.setBalance(account.getBalance() - amount);
        Transaction transaction = new Transaction(UUID.randomUUID().toString(), account.getAccountNumber(), amount,
                Type.WITHDRAW, LocalDateTime.now(), note);
        transactionRepository.add(transaction);
    }

    @Override
    public void transfer(String from, String to, Double amount, String note) {
        validateAmount.validate(amount);
        if (from.equals(to)) {
            throw new ValidationException("Cannot transfer to your own account!");
        }
        Account fromAcc = accountRepository.findByNumber(from)
                .orElseThrow(() -> new AccountNotfound("Account Not Found: " + from));

        Account toAcc = accountRepository.findByNumber(to)
                .orElseThrow(() -> new AccountNotfound("Account Not Found: " + to));

        if (fromAcc.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFund("Insufficient Balance");
        }

        fromAcc.setBalance(fromAcc.getBalance() - amount);
        toAcc.setBalance(toAcc.getBalance() + amount);
        transactionRepository.add(new Transaction(UUID.randomUUID().toString(), fromAcc.getAccountNumber(), amount,
                Type.TRANSFER_OUT, LocalDateTime.now(), note));

        transactionRepository.add(new Transaction(UUID.randomUUID().toString(), toAcc.getAccountNumber(), amount,
                Type.TRANSFER_IN, LocalDateTime.now(), note));

    }

    @Override
    public List<Transaction> getStatement(String accountNo) {
        return transactionRepository.findByAccount(accountNo).stream()
                .sorted(Comparator.comparing(Transaction::getTimeStamp)).collect(Collectors.toList());
    }

    @Override
    public List<Account> searchAccountsByCustomerName(String q) {
        String query = (q == null) ? "" : q.toLowerCase();

        // same Operation with the help of stream
        return customerRepository.findAll().stream()
                .filter(c -> c.getName().toLowerCase().contains(query))
                .flatMap(c -> accountRepository.findByCustomerId(c.getId()).stream())
                .sorted(Comparator.comparing(Account::getAccountNumber))
                .collect(Collectors.toList());

        // result- account ki list h
        // List<Account> result = new ArrayList<>();
        // for (Customer c : customerRepository.findAll()) {
        // if (c.getName().toLowerCase().contains(query))
        // // yha customer object ko add nhi kr skte cuz hme account ka data chahiye
        // result.addAll(accountRepository.findByCustomerId(c.getId()));
        // }
        // result.sort(Comparator.comparing(Account::getAccountNumber));
        // return result;
    }
}