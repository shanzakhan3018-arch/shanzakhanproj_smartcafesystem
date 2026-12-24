package cafemanagementsystem;

public class Action {
    private ActionType type;
    private String description;
    private FoodItem itemBefore;
    private FoodItem itemAfter;
    private FoodItem[] menuBefore;
    private int itemIndex;
    private Customer customer;
    private Order order;
    private int queuePosition;

    public Action(ActionType type, String description) {
        this.type = type;
        this.description = description;
        this.itemBefore = new FoodItem();
        this.itemAfter = new FoodItem();
        this.menuBefore = new FoodItem[0];
        this.itemIndex = -1;
        this.customer = new Customer();
        this.order = new Order();
        this.queuePosition = 0;
    }

    public ActionType getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public FoodItem getItemBefore() {
        return itemBefore;
    }

    public void setItemBefore(FoodItem itemBefore) {
        this.itemBefore = new FoodItem(itemBefore);
    }

    public FoodItem getItemAfter() {
        return itemAfter;
    }

    public void setItemAfter(FoodItem itemAfter) {
        this.itemAfter = new FoodItem(itemAfter);
    }

    public FoodItem[] getMenuBefore() {
        return menuBefore;
    }

    public void setMenuBefore(FoodItem[] menuBefore) {
        this.menuBefore = menuBefore;
    }

    public int getItemIndex() {
        return itemIndex;
    }

    public void setItemIndex(int itemIndex) {
        this.itemIndex = itemIndex;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = new Customer(customer);
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = new Order(order);
    }

    public int getQueuePosition() {
        return queuePosition;
    }

    public void setQueuePosition(int queuePosition) {
        this.queuePosition = queuePosition;
    }
}
