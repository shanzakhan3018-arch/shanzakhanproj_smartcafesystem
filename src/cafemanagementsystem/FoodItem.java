package cafemanagementsystem;

import java.util.Locale;

public class FoodItem {
    private int itemID;
    private String itemName;
    private String category;
    private double price;
    private boolean available;

    public FoodItem() {
        this(0, "", "", 0.0, false);
    }

    public FoodItem(int itemID, String itemName, String category,
                    double price, boolean available) {
        this.itemID = itemID;
        this.itemName = itemName;
        this.category = category;
        this.price = price;
        this.available = available;
    }

    public FoodItem(int itemID, String itemName, String category, double price) {
        this(itemID, itemName, category, price, true);
    }

    public FoodItem(FoodItem other) {
        this(other.itemID, other.itemName, other.category,
                other.price, other.available);
    }

    public int getItemID() {
        return itemID;
    }

    public String getItemName() {
        return itemName;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public void copyFrom(FoodItem other) {
        this.itemID = other.itemID;
        this.itemName = other.itemName;
        this.category = other.category;
        this.price = other.price;
        this.available = other.available;
    }

    public void display() {
        System.out.printf(Locale.US, "%-8d%-24s%-16s%10.2f   %s%n",
                itemID, itemName, category, price,
                available ? "Available" : "Unavailable");
    }
}
