package utilities;

import accounts.BankAccount;
import java.io.*;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SystemData {
    private static final String DATA_FILE = "bank_data.ser";

    // Generic repository in real use (instead of a raw List<BankAccount> field).
    private Repository<BankAccount> accountRepo;

    // Background thread pool used so file I/O never blocks the Swing UI thread.
    private final ExecutorService ioExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "SystemData-IO-Thread");
        t.setDaemon(true);
        return t;
    });

    public SystemData() {
        this.accountRepo = new Repository<>();
        loadDataFromFile();
    }

    /**
     * Saves data synchronously on the calling thread. Kept for cases
     * where the caller needs a guarantee the save has finished.
     */
    public synchronized void saveDataToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(accountRepo.getAll());
        } catch (IOException e) {
            System.err.println("Failed to persist data: " + e.getMessage());
        }
    }

    /**
     * Saves data on a background thread so the GUI never freezes
     * while writing to disk. This is the version normal account
     * actions (deposit/withdraw/transfer) should use.
     */
    public void saveDataToFileAsync() {
        ioExecutor.submit(this::saveDataToFile);
    }

    @SuppressWarnings("unchecked")
    public synchronized void loadDataFromFile() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return;

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            List<BankAccount> loaded = (List<BankAccount>) ois.readObject();
            this.accountRepo = new Repository<>();
            for (BankAccount acc : loaded) {
                accountRepo.add(acc);
            }
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Failed to load saved data: " + e.getMessage());
        }
    }

    public synchronized boolean addAccount(BankAccount account) {
        accountRepo.add(account);
        saveDataToFileAsync();
        return true;
    }

    public synchronized boolean deleteAccount(String accountNumber) {
        BankAccount target = findAccount(accountNumber);
        if (target == null) return false;
        boolean result = accountRepo.remove(target);
        if (result) saveDataToFileAsync();
        return result;
    }

    public BankAccount[] getAllAccounts() {
        return accountRepo.getAll().toArray(new BankAccount[0]);
    }

    // Generic findFirst() in action, matched via String comparison.
    public BankAccount findAccount(String accountNumber) {
        return accountRepo.findFirst(acc -> acc.getAccountNumber().equalsIgnoreCase(accountNumber));
    }

    public BankAccount authenticateUser(String accountNumber, String pin) {
        return accountRepo.findFirst(acc ->
            acc.getAccountNumber().equalsIgnoreCase(accountNumber) && acc.getPin().equals(pin));
    }

    public double getTotalBankLiquidity() {
        double sum = 0;
        for (BankAccount acc : accountRepo.getAll()) {
            sum += acc.getBalance();
        }
        return sum;
    }

    public int getAccountCount() {
        return accountRepo.size();
    }

    /** Shuts down the background I/O thread cleanly on app exit. */
    public void shutdown() {
        ioExecutor.shutdown();
    }
}
