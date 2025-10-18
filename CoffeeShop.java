import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class CoffeeShop {
    private static Menu menu;
    private static TransactionsManager tm;
    private static ReportGenerator reports;

    public static void main(String[] args) {
        menu = new Menu("menu.txt");
        tm = new TransactionsManager("transactions.txt");
        reports = new ReportGenerator(tm);

        while (true) {
            System.out.println("\n==== COFFEE SHOP ====");
            System.out.println("1) Buy a drink");
            System.out.println("2) View menu");
            System.out.println("3) Search menu");
            System.out.println("4) View transactions");
            System.out.println("5) Reports");
            System.out.println("6) Admin");
            System.out.println("0) Exit");
            int choice = Keyboard.readInt("Choose: ", 0, 6);
            switch (choice) {
                case 1: buyFlow(); break;
                case 2: menu.print(); break;
                case 3: searchFlow(); break;
                case 4: tm.printAll(); break;
                case 5: reportsFlow(); break;
                case 6: adminFlow(); break;
                case 0: System.out.println("Bye!"); return;
            }
        }
    }

    private static void buyFlow() {
        if (menu.getItems().isEmpty()) {
            System.out.println("Menu is empty. Add items in Admin first.");
            return;
        }
        menu.print();
        int id = Keyboard.readInt("Enter drink ID (0 to cancel): ", 0, Integer.MAX_VALUE);
        if (id == 0) return;
        Optional<MenuItem> opt = menu.findById(id);
        if (!opt.isPresent()) { System.out.println("No such item."); return; }
        MenuItem item = opt.get();
        if (!item.isAvailable()) { System.out.println("Item is currently unavailable."); return; }
        int qty = Keyboard.readInt("Quantity: ", 1, 100);
        double total = item.getPrice() * qty;
        System.out.printf("Total to pay: €%.2f%n", total);
        String pms = Keyboard.readNonEmpty("Payment method (cash/visa/mastercard/revolut): ");
        PaymentMethod pm = PaymentMethod.fromString(pms);

        double paid = total;
        if (pm == PaymentMethod.CASH) {
            paid = Keyboard.readDouble("Cash given: €", 0.0);
            if (paid < total) {
                System.out.println("Not enough cash. Transaction cancelled.");
                return;
            }
        }
        double change = Math.max(0.0, paid - total);
        Transaction t = new Transaction(LocalDateTime.now(), item.getId(), item.getName(),
                                        item.getPrice(), qty, pm, paid, change);
        tm.log(t);
        System.out.printf("Success! Change: €%.2f%n", change);
    }

    private static void searchFlow() {
        System.out.println("\n1) Search by name");
        System.out.println("2) Filter by price range");
        System.out.println("0) Back");
        int c = Keyboard.readInt("Choose: ", 0, 2);
        switch (c) {
            case 1:
                String q = Keyboard.readNonEmpty("Enter part of name: ");
                List<MenuItem> byName = menu.searchByName(q);
                if (byName.isEmpty()) System.out.println("No matches.");
                else byName.forEach(System.out::println);
                break;
            case 2:
                double min = Keyboard.readDouble("Min price: €", 0);
                double max = Keyboard.readDouble("Max price: €", min);
                List<MenuItem> byPrice = menu.filterByPrice(min, max);
                if (byPrice.isEmpty()) System.out.println("No matches.");
                else byPrice.forEach(System.out::println);
                break;
            default:
                return;
        }
    }

    private static void reportsFlow() {
        System.out.println("\n==== REPORTS ====");
        System.out.println("1) Daily sales summary");
        System.out.println("2) Top 5 items");
        System.out.println("3) Total revenue");
        System.out.println("0) Back");
        int c = Keyboard.readInt("Choose: ", 0, 3);
        switch (c) {
            case 1: reports.printDailyReport(); break;
            case 2: reports.printTopItems(5); break;
            case 3:
                double total = tm.totalRevenue();
                System.out.printf("Total revenue: €%.2f%n", total);
                break;
            default: return;
        }
    }

    private static void adminFlow() {
        while (true) {
            System.out.println("\n==== ADMIN ====");
            System.out.println("1) Add menu item");
            System.out.println("2) Edit menu item");
            System.out.println("3) Remove menu item");
            System.out.println("4) Show menu");
            System.out.println("5) Clear transactions (with backup)");
            System.out.println("0) Back");
            int c = Keyboard.readInt("Choose: ", 0, 5);
            switch (c) {
                case 1:
                    String name = Keyboard.readNonEmpty("Name: ");
                    double price = Keyboard.readDouble("Price: €", 0.0);
                    menu.addItem(name, price);
                    System.out.println("Added.");
                    break;
                case 2:
                    menu.print();
                    int id = Keyboard.readInt("Item ID to edit: ", 1, Integer.MAX_VALUE);
                    String newName = Keyboard.readString("New name (leave blank to keep): ");
                    String p = Keyboard.readString("New price (leave blank to keep): ");
                    Double newPrice = null;
                    if (!p.trim().isEmpty()) {
                        try { newPrice = Double.parseDouble(p.trim()); }
                        catch (NumberFormatException e) { System.out.println("Invalid price ignored."); }
                    }
                    String availStr = Keyboard.readString("Available? (y/n, blank to keep): ");
                    Boolean avail = null;
                    if (availStr.equalsIgnoreCase("y")) avail = true;
                    else if (availStr.equalsIgnoreCase("n")) avail = false;
                    boolean ok = menu.editItem(id, newName.trim().isEmpty() ? null : newName, newPrice, avail);
                    System.out.println(ok ? "Updated." : "Item not found.");
                    break;
                case 3:
                    menu.print();
                    int rid = Keyboard.readInt("Item ID to remove: ", 1, Integer.MAX_VALUE);
                    boolean removed = menu.removeItem(rid);
                    System.out.println(removed ? "Removed." : "Item not found.");
                    break;
                case 4:
                    menu.print(); break;
                case 5:
                    String conf = Keyboard.readNonEmpty("Type 'CLEAR' to confirm: ");
                    if ("CLEAR".equalsIgnoreCase(conf)) tm.clearWithBackup();
                    else System.out.println("Cancelled.");
                    break;
                case 0: return;
            }
        }
    }
}