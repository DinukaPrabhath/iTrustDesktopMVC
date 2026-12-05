package model;

import java.util.Objects;

/** A phone in the shop catalogue. */
public class Phone {

    private int id;
    private String name;
    private double price;
    private int stock;

    public Phone() { }

    public Phone(int id, String name, double price, int stock) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    public Phone(int id, String name, double price) {
        this(id, name, price, 0);
    }

    public Phone(String name, double price, int stock) {
        this(0, name, price, stock);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    @Override
    public boolean equals(Object o) {
        return o instanceof Phone p && id == p.id && Double.compare(price, p.price) == 0
                && stock == p.stock && Objects.equals(name, p.name);
    }

    @Override
    public int hashCode() { return Objects.hash(id, name, price, stock); }

    @Override
    public String toString() {
        return "Phone{id=" + id + ", name='" + name + "', price=" + price + ", stock=" + stock + "}";
    }
}
