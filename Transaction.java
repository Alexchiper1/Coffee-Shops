import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {
    private final LocalDateTime timestamp;
    private final int itemId;
    private final String itemName;
    private final double unitPrice;
    private final int quantity;
    private final PaymentMethod paymentMethod;
    private final double amountGiven;
    private final double change;

    public Transaction(LocalDateTime timestamp, int itemId, String itemName, double unitPrice, int quantity,
                       PaymentMethod paymentMethod, double amountGiven, double change) {
        this.timestamp = timestamp;
        this.itemId = itemId;
        this.itemName = itemName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.paymentMethod = paymentMethod;
        this.amountGiven = amountGiven;
        this.change = change;
    }

    public LocalDateTime getTimestamp() { return timestamp; }
    public int getItemId() { return itemId; }
    public String getItemName() { return itemName; }
    public double getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
    public double getTotal() { return unitPrice * quantity; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public double getAmountGiven() { return amountGiven; }
    public double getChange() { return change; }

    public String toFileLine() {
        DateTimeFormatter f = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        return String.format("%s | %d | %s | %.2f | %d | %s | %.2f | %.2f",
                timestamp.format(f), itemId, itemName, unitPrice, quantity, paymentMethod.name(), amountGiven, change);
    }

    public static Transaction fromFileLine(String line) {
        // Preferred pipe-delimited format
        if (line.contains("|")) {
            try {
                String[] parts = line.split("\\|");
                String tsRaw = parts[0].trim();
                int itemId = Integer.parseInt(parts[1].trim());
                String itemName = parts[2].trim();
                double unitPrice = Double.parseDouble(parts[3].trim());
                int quantity = Integer.parseInt(parts[4].trim());
                PaymentMethod pm = PaymentMethod.fromString(parts[5].trim());
                double amountGiven = Double.parseDouble(parts[6].trim());
                double change = Double.parseDouble(parts[7].trim());
                LocalDateTime ts = LocalDateTime.parse(tsRaw);
                return new Transaction(ts, itemId, itemName, unitPrice, quantity, pm, amountGiven, change);
            } catch (Exception e) {
                return null;
            }
        }
        // Legacy CSV-like format: "1. Americano, 3.0, CASH, 20.0, 17.0"
        try {
            String[] parts = line.split(",");
            if (parts.length < 5) return null;
            String first = parts[0].trim(); // "1. Americano"
            int dot = first.indexOf('.');
            int itemId = 0;
            String itemName = first;
            if (dot > 0) {
                itemId = Integer.parseInt(first.substring(0, dot).trim());
                itemName = first.substring(dot + 1).trim();
            }
            double unitPrice = Double.parseDouble(parts[1].trim());
            PaymentMethod pm = PaymentMethod.fromString(parts[2].trim());
            double amountGiven = Double.parseDouble(parts[3].trim());
            double change = Double.parseDouble(parts[4].trim());
            LocalDateTime ts = LocalDateTime.now(); // no timestamp in legacy; use now
            return new Transaction(ts, itemId, itemName, unitPrice, 1, pm, amountGiven, change);
        } catch (Exception e) {
            return null;
        }
    }

    @Override public String toString() {
        return String.format("%s | %-12s x%d | €%.2f (total €%.2f) | %-10s | paid: €%.2f | change: €%.2f",
                timestamp, itemName, quantity, unitPrice, getTotal(), paymentMethod, amountGiven, change);
    }
}