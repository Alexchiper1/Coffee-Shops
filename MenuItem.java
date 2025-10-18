import java.util.Objects;

public class MenuItem {
    private int id;
    private String name;
    private double price;
    private boolean available;

    public MenuItem(int id, String name, double price) {
        this(id, name, price, true);
    }
    public MenuItem(int id, String name, double price, boolean available) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.available = available;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override public String toString() {
        return String.format("%d. %s, %.2f%s", id, name, price, available ? "" : " (UNAVAILABLE)");
    }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MenuItem)) return false;
        MenuItem item = (MenuItem) o;
        return id == item.id;
    }
    @Override public int hashCode() {
        return Objects.hash(id);
    }
}