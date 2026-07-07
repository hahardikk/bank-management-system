package app;

import java.util.Scanner;

import service.BankService;
import service.impl.BankServiceImpl;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        BankService bankService = new BankServiceImpl();
        System.out.println("Welcome to Console bank");
        boolean running = true;
        while (running) {
            System.out.println("""
                    1.) Open Account
                    2.) Deposit
                    3.) WithDraw
                    4.) Transfer
                    5.) Account Statement
                    6.) List Accounts
                    7.) Search Accounts by Customer Name
                    0.) Exit
                    """);
            System.out.print("CHOOSE: ");
            String choice = scanner.nextLine().trim();
            System.out.println("CHOICE:" + choice);
            // calling method against number with using Scanner object
            switch (choice) {
                // passes bank service here
                case "1":
                    openAccount(scanner, bankService);
                    break;
                case "2":
                    deposit(scanner, bankService);
                    break;
                case "3":
                    withdraw(scanner, bankService);
                    break;
                case "4":
                    transfer(scanner, bankService);
                    break;
                case "5":
                    statement(scanner, bankService);
                    break;
                case "6":
                    listAccounts(scanner, bankService);
                    break;
                case "7":
                    searchAccounts(scanner, bankService);
                    break;
                case "0":
                    running = false;
                    System.out.println("EXIT");
                    break;
            }
        }
    }

    // accepted bank service here
    private static void openAccount(Scanner scanner, BankService bankService) {
        System.out.print("Customer Name: "); // these are qustion asked to user
        String name = scanner.nextLine().trim().toUpperCase(); // answer given by user
        System.out.print("Customer Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Account Type (SAVINGS/CURRENT): ");
        String type = scanner.nextLine().trim().toUpperCase();
        System.out.print("Initial Deposit (optional, blank for 0): ");
        String amountStr = scanner.nextLine().trim();
        if(amountStr.isBlank()) amountStr = "0";
        // amount taken in string and converted in double cuz balance object is in
        // double
        Double intial = Double.valueOf(amountStr);
        String accountNumber = bankService.openAccount(name, email, type);
        if (intial > 0) {
            bankService.deposit(accountNumber, intial, "Initial Deposit");
            System.out.println("Account Opened: " + accountNumber);
        }
    }

    private static void deposit(Scanner scanner, BankService bankService) {
        System.out.print("Account Number: ");
        String accountNumber = scanner.nextLine().trim();
        System.out.print("Amount: ");
        Double amount = Double.valueOf(scanner.nextLine().trim());
        bankService.deposit(accountNumber, amount, "Deposit");
        System.out.println(amount + " inr Deposited");
    }

    private static void withdraw(Scanner scanner, BankService bankService) {
        System.out.print("Account Number: ");
        String accountNumber = scanner.nextLine().trim();
        System.out.print("Amount: ");
        Double amount = Double.valueOf(scanner.nextLine().trim());
        bankService.withdraw(accountNumber, amount, "Withdrawal");
        System.out.println(amount + " inr Withdrawn");
    }

    private static void transfer(Scanner scanner, BankService bankService) {
        System.out.print("From Account: ");
        String from = scanner.nextLine().trim();
        System.out.print("To Account: ");
        String to = scanner.nextLine().trim();
        System.out.print("Amount: ");
        Double amount = Double.valueOf(scanner.nextLine().trim());
        bankService.transfer(from, to, amount, "Transfer");
    }

    private static void statement(Scanner scanner, BankService bankService) {
        System.out.print("Account Number: ");
        String accountNo = scanner.nextLine().trim();
        bankService.getStatement(accountNo).forEach(t -> {
            System.out.println(t.getTimeStamp() + " | " + t.getType() + " | " + t.getAmount() + " | " + t.getNote());
        });
    }

    private static void listAccounts(Scanner scanner, BankService bankService) {
        bankService.listAccounts().forEach(a -> {
            System.out.println(a.getAccountNumber() + " | " + a.getAccountType() + " | " + a.getBalance());
        });
    }

    private static void searchAccounts(Scanner scanner, BankService bankService) {
        System.out.print("Customer Name Contains: ");
        String q = scanner.nextLine().trim();
        bankService.searchAccountsByCustomerName(q).forEach(
            account -> System.out.println(
            account.getAccountNumber() + " | " + account.getAccountType() + " | " + account.getBalance()));
    }
}