public class Product {
    int id, quantity;
    String name;
    double price;

    public Product(int id, String name, int quantity, double price) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.price = price;
    }

    public double value() {
        return quantity * price;
    }

    public boolean lowStock() {
        return quantity < 5;
    }
}
