package cafemanagementsystem;

public class OrderedItem {
    private FoodItem item;
    private int quantity;

    public OrderedItem() {
        this.item = new FoodItem();
        this.quantity = 0;
    }

    public OrderedItem(FoodItem item, int quantity) {
        this.item = new FoodItem(item);
        this.quantity = quantity;
    }

    public OrderedItem(OrderedItem other) {
        this.item = new FoodItem(other.item);
        this.quantity = other.quantity;
    }

    public FoodItem getItem() {
        return item;
    }

    public int getQuantity() {
        return quantity;
    }

    public void increaseQuantity(int quantity) {
        this.quantity += quantity;
    }

    public double subtotal() {
        return item.getPrice() * quantity;
    }
}
