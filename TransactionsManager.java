import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public class TransactionsManager {
    private final String backingFile;
    public TransactionsManager(String backingFile) {
        this.backingFile = backingFile;
        ensureFile(backingFile);
    }

    private static void ensureFile(String filename) {
        try {
            Path p = Paths.get(filename);
            if (!Files.exists(p)) {
                Files.createFile(p);
            }
        } catch (IOException e) {
            System.err.println("Could not ensure file exists: " + filename);
        }
    }

    public void log(Transaction t) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(backingFile, true))) {
            pw.println(t.toFileLine());
        } catch (IOException e) {
            System.err.println("Error writing transaction: " + e.getMessage());
        }
    }

    public List<Transaction> readAll() {
        List<Transaction> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(backingFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                Transaction t = Transaction.fromFileLine(line);
                if (t != null) list.add(t);
            }
        } catch (IOException e) {
            System.err.println("Error reading transactions: " + e.getMessage());
        }
        return list;
    }

    public void printAll() {
        List<Transaction> all = readAll();
        if (all.isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }
        System.out.println("\n==== TRANSACTIONS ====");
        all.forEach(t -> System.out.println(t));
    }

    public void clearWithBackup() {
        String backupName = "transactions_backup_" + System.currentTimeMillis() + ".txt";
        try {
            Files.copy(Paths.get(backingFile), Paths.get(backupName), StandardCopyOption.REPLACE_EXISTING);
            new PrintWriter(backingFile).close();
            System.out.println("Transactions cleared. Backup saved to: " + backupName);
        } catch (IOException e) {
            System.err.println("Error clearing transactions: " + e.getMessage());
        }
    }

    public Map<String, Double> revenueByItem() {
        return readAll().stream()
                .collect(Collectors.groupingBy(Transaction::getItemName,
                        Collectors.summingDouble(Transaction::getTotal)));
    }

    public Map<String, Long> countByItem() {
        return readAll().stream()
                .collect(Collectors.groupingBy(Transaction::getItemName, Collectors.counting()));
    }

    public double totalRevenue() {
        return readAll().stream().mapToDouble(Transaction::getTotal).sum();
    }
}