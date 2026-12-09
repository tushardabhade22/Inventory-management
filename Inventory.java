import java.util.ArrayList;

public class Inventory {
    final ArrayList<Product> products = new ArrayList<>();

    public Product find(int id) {
        for (Product p : products) {
            if (p.id == id) return p;
        }
        return null;
    }

    public void add(Product p) {
        if (find(p.id) != null) throw new IllegalArgumentException("Product ID already exists.");
        products.add(p);
    }

    public void update(int id, String name, int quantity, double price) {
        Product p = find(id);
        if (p == null) throw new IllegalArgumentException("Product not found.");
        p.name = name;
        p.quantity = quantity;
        p.price = price;
    }

    public void delete(int id) {
        Product p = find(id);
        if (p == null) throw new IllegalArgumentException("Product not found.");
        products.remove(p);
    }

    public double totalValue() {
        double total = 0;
        for (Product p : products) total += p.value();
        return total;
    }

    public int lowStockCount() {
        int count = 0;
        for (Product p : products) if (p.lowStock()) count++;
        return count;
    }
}
