import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class ReportGenerator {
    private final TransactionsManager tm;

    public ReportGenerator(TransactionsManager tm) {
        this.tm = tm;
    }

    // === Daily Report ===
    public void printDailyReport() {
        System.out.println("\n==== DAILY REPORT ====");
        var byDay = tm.readAll().stream()
                      .collect(Collectors.groupingBy(t -> t.getTimestamp().toLocalDate()));

        if (byDay.isEmpty()) {
            System.out.println("No data.");
            return;
        }

        List<LocalDate> days = new ArrayList<>(byDay.keySet());
        Collections.sort(days);

        for (LocalDate d : days) {
            double revenue = byDay.get(d).stream()
                                  .mapToDouble(Transaction::getTotal)
                                  .sum();
            long count = byDay.get(d).stream()
                               .mapToInt(Transaction::getQuantity)
                               .sum();
            System.out.printf("%s -> Items sold: %d | Revenue: €%.2f%n", d, count, revenue);
        }
    }

    // === Top Selling Items ===
    public void printTopItems(int topN) {
        System.out.println("\n==== MOST POPULAR ITEMS ====");
        var counts = tm.countByItem();

        if (counts.isEmpty()) {
            System.out.println("No sales data available.");
            return;
        }

        counts.entrySet().stream()
              .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
              .limit(topN)
              .forEach(e -> System.out.printf("%-20s : %d sold%n", e.getKey(), e.getValue()));
    }

    // === Revenue by Item ===
    public void printRevenueByItem() {
        System.out.println("\n==== REVENUE BY ITEM ====");
        var revenues = tm.revenueByItem();

        if (revenues.isEmpty()) {
            System.out.println("No sales data available.");
            return;
        }

        revenues.entrySet().stream()
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .forEach(e -> System.out.printf("%-20s : €%.2f%n", e.getKey(), e.getValue()));
    }
}
