import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public class Menu {
    private final List<MenuItem> items = new ArrayList<>();
    private final String backingFile;

    public Menu(String backingFile) {
        this.backingFile = backingFile;
        ensureFile(backingFile);
        load();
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

    public List<MenuItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public Optional<MenuItem> findById(int id) {
        return items.stream().filter(i -> i.getId() == id).findFirst();
    }

    public List<MenuItem> searchByName(String query) {
        String q = query.toLowerCase();
        return items.stream().filter(i -> i.getName().toLowerCase().contains(q)).collect(Collectors.toList());
    }

    public List<MenuItem> filterByPrice(double min, double max) {
        return items.stream().filter(i -> i.getPrice() >= min && i.getPrice() <= max).collect(Collectors.toList());
    }

    public void addItem(String name, double price) {
        int newId = items.isEmpty() ? 1 : (items.stream().mapToInt(MenuItem::getId).max().getAsInt() + 1);
        items.add(new MenuItem(newId, name, price, true));
        save();
    }

    public boolean editItem(int id, String newName, Double newPrice, Boolean available) {
        Optional<MenuItem> opt = findById(id);
        if (!opt.isPresent()) return false;
        MenuItem item = opt.get();
        if (newName != null && !newName.isEmpty()) item.setName(newName);
        if (newPrice != null) item.setPrice(newPrice);
        if (available != null) item.setAvailable(available);
        save();
        return true;
    }

    public boolean removeItem(int id) {
        boolean removed = items.removeIf(i -> i.getId() == id);
        if (removed) save();
        return removed;
    }

    public void load() {
        items.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(backingFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                // Expect format: "1. Americano, 3.00"
                String[] parts = line.split("\\.", 2);
                if (parts.length < 2) continue;
                int id;
                try { id = Integer.parseInt(parts[0].trim()); }
                catch (NumberFormatException e) { continue; }
                String rest = parts[1].trim();
                String[] np = rest.split(",", 2);
                if (np.length < 2) continue;
                String name = np[0].trim();
                double price;
                try { price = Double.parseDouble(np[1].trim()); }
                catch (NumberFormatException e) { continue; }
                items.add(new MenuItem(id, name, price, true));
            }
            // sort by id
            items.sort(Comparator.comparingInt(MenuItem::getId));
        } catch (IOException e) {
            System.err.println("Error reading menu: " + e.getMessage());
        }
    }

    public void save() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(backingFile))) {
            items.stream()
                .sorted(Comparator.comparingInt(MenuItem::getId))
                .forEach(i -> pw.println(String.format("%d. %s, %.2f", i.getId(), i.getName(), i.getPrice())));
        } catch (IOException e) {
            System.err.println("Error writing menu: " + e.getMessage());
        }
    }

    public void print() {
        System.out.println("\n==== MENU ====");
        for (MenuItem item : items) {
            System.out.println(item);
        }
        System.out.println("0. Exit");
    }
}