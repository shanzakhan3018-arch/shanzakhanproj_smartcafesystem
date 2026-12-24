package cafemanagementsystem;

import java.util.Locale;

public class Order {
    public static final int MAX_ORDER_ITEMS = 50;

    private int orderID;
    private Customer customer;
    private OrderedItem[] orderedItems;
    private int orderedItemCount;
    private double totalAmount;
    private String orderStatus;

    public Order() {
        this(0, new Customer());
    }

    public Order(int orderID, Customer customer) {
        this.orderID = orderID;
        this.customer = new Customer(customer);
        this.orderedItems = new OrderedItem[MAX_ORDER_ITEMS];
        this.orderedItemCount = 0;
        this.totalAmount = 0.0;
        this.orderStatus = "Pending";
    }

    public Order(Order other) {
        this.orderID = other.orderID;
        this.customer = new Customer(other.customer);
        this.orderedItems = new OrderedItem[MAX_ORDER_ITEMS];
        this.orderedItemCount = other.orderedItemCount;
        for (int i = 0; i < orderedItemCount; i++) {
            this.orderedItems[i] = new OrderedItem(other.orderedItems[i]);
        }
        this.totalAmount = other.totalAmount;
        this.orderStatus = other.orderStatus;
    }

    public int getOrderID() {
        return orderID;
    }

    public Customer getCustomer() {
        return customer;
    }

    public int getOrderedItemCount() {
        return orderedItemCount;
    }

    public OrderedItem getOrderedItem(int index) {
        return orderedItems[index];
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public boolean addItem(FoodItem item, int quantity) {
        for (int i = 0; i < orderedItemCount; i++) {
            if (orderedItems[i].getItem().getItemID() == item.getItemID()) {
                orderedItems[i].increaseQuantity(quantity);
                totalAmount = calculateTotal();
                return true;
            }
        }

        if (orderedItemCount >= MAX_ORDER_ITEMS) {
            return false;
        }

        orderedItems[orderedItemCount] = new OrderedItem(item, quantity);
        orderedItemCount++;
        totalAmount = calculateTotal();
        return true;
    }

    public double calculateTotal() {
        double total = 0.0;
        for (int i = 0; i < orderedItemCount; i++) {
            total += orderedItems[i].subtotal();
        }
        return total;
    }

    public void refreshTotal() {
        totalAmount = calculateTotal();
    }

    public void displaySummary() {
        System.out.printf(Locale.US, "%-10d%-24s%-14s%10.2f%n",
                orderID, customer.getCustomerName(), orderStatus, totalAmount);
    }

    public void displayBill() {
        System.out.println("\n--------------------------------------------------");
        System.out.println("                 CAFE BILL");
        System.out.println("--------------------------------------------------");
        System.out.println("Order ID : " + orderID);
        System.out.println("Customer : " + customer.getCustomerName());
        System.out.println("Contact  : " + customer.getContactNumber());
        System.out.println("Status   : " + orderStatus);
        System.out.println("--------------------------------------------------");
        System.out.printf("%-24s%8s%12s%14s%n", "Item", "Qty", "Price", "Subtotal");
        System.out.println("--------------------------------------------------");

        for (int i = 0; i < orderedItemCount; i++) {
            OrderedItem orderedItem = orderedItems[i];
            System.out.printf(Locale.US, "%-24s%8d%12.2f%14.2f%n",
                    orderedItem.getItem().getItemName(),
                    orderedItem.getQuantity(),
                    orderedItem.getItem().getPrice(),
                    orderedItem.subtotal());
        }

        System.out.println("--------------------------------------------------");
        System.out.printf(Locale.US, "%-44s%14.2f%n", "Total Amount", totalAmount);
        System.out.println("--------------------------------------------------");
    }
}
