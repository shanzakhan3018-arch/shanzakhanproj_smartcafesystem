package cafemanagementsystem;

import java.util.Locale;

public class CafeService {
    private Menu menu;
    private CustomerLinkedList customers;
    private OrderQueue orderQueue;
    private OrderLinkedList orderHistory;
    private ActionStack undoStack;
    private double salesTotal;
    private int nextCustomerID;
    private int nextOrderID;

    public CafeService() {
        menu = new Menu();
        customers = new CustomerLinkedList();
        orderQueue = new OrderQueue();
        orderHistory = new OrderLinkedList();
        undoStack = new ActionStack();
        salesTotal = 0.0;
        nextCustomerID = 1;
        nextOrderID = 1001;
        seedData();
    }

    private void seedData() {
        menu.addItem(new FoodItem(101, "Halwa Puri", "Breakfast", 450));
        menu.addItem(new FoodItem(102, "Aloo Paratha", "Breakfast", 350));
        menu.addItem(new FoodItem(103, "Cheese Omelette", "Breakfast", 420));
        menu.addItem(new FoodItem(104, "Lahori Nashta Platter", "Breakfast", 850));
        menu.addItem(new FoodItem(201, "Chicken Karahi (Half)", "Desi Food", 1450));
        menu.addItem(new FoodItem(202, "Mutton Karahi (Half)", "Desi Food", 2200));
        menu.addItem(new FoodItem(203, "Chicken Biryani", "Desi Food", 550));
        menu.addItem(new FoodItem(204, "Beef Pulao", "Desi Food", 650));
        menu.addItem(new FoodItem(205, "Daal Mash Fry", "Desi Food", 450));
        menu.addItem(new FoodItem(206, "Palak Paneer", "Desi Food", 650));
        menu.addItem(new FoodItem(301, "Chicken Tikka Leg", "BBQ", 450));
        menu.addItem(new FoodItem(302, "Chicken Malai Boti", "BBQ", 850));
        menu.addItem(new FoodItem(303, "Chicken Seekh Kebab", "BBQ", 750));
        menu.addItem(new FoodItem(304, "BBQ Platter", "BBQ", 2450));
        menu.addItem(new FoodItem(401, "Zinger Burger", "Fast Food", 650));
        menu.addItem(new FoodItem(402, "Beef Smash Burger", "Fast Food", 850));
        menu.addItem(new FoodItem(403, "Club Sandwich", "Fast Food", 650));
        menu.addItem(new FoodItem(404, "Loaded Fries", "Fast Food", 650));
        menu.addItem(new FoodItem(405, "Chicken Shawarma", "Fast Food", 450));
        menu.addItem(new FoodItem(501, "Chicken Tikka Pizza (Medium)", "Pizza and Pasta", 1450));
        menu.addItem(new FoodItem(502, "Fajita Pizza (Medium)", "Pizza and Pasta", 1550));
        menu.addItem(new FoodItem(503, "Alfredo Pasta", "Pizza and Pasta", 950));
        menu.addItem(new FoodItem(504, "Arrabbiata Pasta", "Pizza and Pasta", 850));
        menu.addItem(new FoodItem(601, "Samosa Chaat", "Snacks", 350));
        menu.addItem(new FoodItem(602, "Dahi Bhallay", "Snacks", 400));
        menu.addItem(new FoodItem(603, "Gol Gappay", "Snacks", 300));
        menu.addItem(new FoodItem(604, "Chicken Wings", "Snacks", 650));
        menu.addItem(new FoodItem(701, "Doodh Patti Chai", "Tea and Coffee", 200));
        menu.addItem(new FoodItem(702, "Kashmiri Chai", "Tea and Coffee", 350));
        menu.addItem(new FoodItem(703, "Cappuccino", "Tea and Coffee", 450));
        menu.addItem(new FoodItem(704, "Cafe Latte", "Tea and Coffee", 500));
        menu.addItem(new FoodItem(705, "Cold Coffee", "Tea and Coffee", 550));
        menu.addItem(new FoodItem(801, "Mint Margarita", "Cold Drinks", 350));
        menu.addItem(new FoodItem(802, "Fresh Lime Soda", "Cold Drinks", 250));
        menu.addItem(new FoodItem(803, "Mango Shake", "Cold Drinks", 550));
        menu.addItem(new FoodItem(804, "Cold Drink", "Cold Drinks", 150));
        menu.addItem(new FoodItem(901, "Gulab Jamun", "Desserts", 350));
        menu.addItem(new FoodItem(902, "Kulfa Falooda", "Desserts", 550));
        menu.addItem(new FoodItem(903, "Chocolate Cake Slice", "Desserts", 450));
        menu.addItem(new FoodItem(904, "Brownie with Ice Cream", "Desserts", 650));

        customers.addCustomer(new Customer(1, "Ahmed Khan", "0300-1234567"));
        customers.addCustomer(new Customer(2, "Fatima Noor", "0311-2345678"));
        customers.addCustomer(new Customer(3, "Ali Raza", "0322-3456789"));
        nextCustomerID = 4;
    }

    public FoodItem[] getMenuItems() {
        return menu.copyItems();
    }

    public Customer[] getCustomers() {
        return customers.toArray();
    }

    public Order[] getPendingOrders() {
        return orderQueue.toArray();
    }

    public Order[] getAllOrders() {
        return orderHistory.toArray();
    }

    public Action[] getRecentActions() {
        return undoStack.toArray();
    }

    public FoodItem findFoodItem(int itemID) {
        FoodItem item = menu.findByID(itemID);
        return item == null ? null : new FoodItem(item);
    }

    public Customer findCustomer(int customerID) {
        Customer customer = customers.findByID(customerID);
        return customer == null ? null : new Customer(customer);
    }

    public Order findOrder(int orderID) {
        return orderHistory.findByID(orderID);
    }

    public void addFoodItem(FoodItem item) {
        validateFoodItem(item, -1);
        if (menu.getItemCount() >= Menu.MAX_MENU_ITEMS) {
            throw new IllegalArgumentException("The menu is full.");
        }
        if (!menu.addItem(item)) {
            throw new IllegalArgumentException("Item could not be added.");
        }
        Action action = new Action(ActionType.ADD_ITEM,
                "Added menu item " + item.getItemName() + " (ID " + item.getItemID() + ")");
        action.setItemAfter(item);
        undoStack.push(action);
    }

    public void updateFoodItem(int itemID, String name, String category,
                               double price, boolean available) {
        FoodItem item = menu.findByID(itemID);
        if (item == null) {
            throw new IllegalArgumentException("Item not found.");
        }
        FoodItem updated = new FoodItem(itemID, name, category, price, available);
        validateFoodItem(updated, itemID);

        FoodItem oldItem = new FoodItem(item);
        item.copyFrom(updated);

        Action action = new Action(ActionType.UPDATE_ITEM,
                "Updated menu item " + oldItem.getItemName() + " (ID " + itemID + ")");
        action.setItemBefore(oldItem);
        action.setItemAfter(updated);
        undoStack.push(action);
    }

    private void validateFoodItem(FoodItem item, int exceptItemID) {
        if (item.getItemID() <= 0) {
            throw new IllegalArgumentException("Item ID must be greater than zero.");
        }
        if (exceptItemID == -1 && menu.findByID(item.getItemID()) != null) {
            throw new IllegalArgumentException("An item with this ID already exists.");
        }
        if (item.getItemName() == null || item.getItemName().trim().isEmpty()) {
            throw new IllegalArgumentException("Item name is required.");
        }
        if (menu.nameExists(item.getItemName().trim(), exceptItemID)) {
            throw new IllegalArgumentException("An item with this name already exists.");
        }
        if (item.getCategory() == null || item.getCategory().trim().isEmpty()) {
            throw new IllegalArgumentException("Category is required.");
        }
        if (!Double.isFinite(item.getPrice()) || item.getPrice() <= 0
                || item.getPrice() > 100000) {
            throw new IllegalArgumentException("Price must be between PKR 1 and PKR 100,000.");
        }
    }

    public FoodItem deleteFoodItem(int itemID) {
        int index = menu.findIndexByID(itemID);
        if (index == -1) {
            throw new IllegalArgumentException("Item not found.");
        }
        FoodItem removed = menu.removeByID(itemID);
        Action action = new Action(ActionType.DELETE_ITEM,
                "Deleted menu item " + removed.getItemName() + " (ID " + itemID + ")");
        action.setItemBefore(removed);
        action.setItemIndex(index);
        undoStack.push(action);
        return removed;
    }

    public void sortMenu(boolean ascending) {
        Action action = new Action(ActionType.SORT_MENU,
                ascending ? "Sorted menu by price (low to high)"
                        : "Sorted menu by price (high to low)");
        action.setMenuBefore(menu.copyItems());
        menu.sortByPrice(ascending);
        undoStack.push(action);
    }

    public Customer addCustomer(String name, String contact) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name is required.");
        }
        if (contact == null || contact.trim().isEmpty()) {
            throw new IllegalArgumentException("Contact number is required.");
        }
        Customer customer = new Customer(nextCustomerID, name.trim(), contact.trim());
        nextCustomerID++;
        customers.addCustomer(customer);

        Action action = new Action(ActionType.ADD_CUSTOMER,
                "Added customer " + customer.getCustomerName()
                + " (ID " + customer.getCustomerID() + ")");
        action.setCustomer(customer);
        undoStack.push(action);
        return new Customer(customer);
    }

    public Order placeOrder(Customer customer, OrderedItem[] orderedItems) {
        if (customer == null) {
            throw new IllegalArgumentException("Please select a customer.");
        }
        if (orderedItems == null || orderedItems.length == 0) {
            throw new IllegalArgumentException("Please add at least one item to the order.");
        }

        Order order = new Order(nextOrderID, customer);
        for (OrderedItem orderedItem : orderedItems) {
            FoodItem currentItem = menu.findByID(orderedItem.getItem().getItemID());
            if (currentItem == null) {
                throw new IllegalArgumentException(
                        orderedItem.getItem().getItemName() + " is no longer on the menu.");
            }
            if (!currentItem.isAvailable()) {
                throw new IllegalArgumentException(
                        currentItem.getItemName() + " is currently unavailable.");
            }
            if (orderedItem.getQuantity() <= 0 || orderedItem.getQuantity() > 100) {
                throw new IllegalArgumentException("Quantity must be between 1 and 100.");
            }
            if (!order.addItem(currentItem, orderedItem.getQuantity())) {
                throw new IllegalArgumentException("This order has too many different items.");
            }
        }

        order.refreshTotal();
        nextOrderID++;
        orderQueue.enqueue(order);
        orderHistory.addOrder(order);

        Action action = new Action(ActionType.PLACE_ORDER,
                "Placed order " + order.getOrderID() + " for "
                + customer.getCustomerName());
        action.setOrder(order);
        undoStack.push(action);
        return order;
    }

    public Order cancelOrder(int orderID) {
        OrderQueue.RemovalResult result = orderQueue.removeByID(orderID);
        if (result == null) {
            throw new IllegalArgumentException(
                    "Only a pending order can be cancelled.");
        }
        Order cancelledOrder = result.getOrder();
        cancelledOrder.setOrderStatus("Cancelled");
        orderHistory.updateStatus(orderID, "Cancelled");

        Action action = new Action(ActionType.CANCEL_ORDER,
                "Cancelled order " + orderID);
        action.setOrder(cancelledOrder);
        action.setQueuePosition(result.getPosition());
        undoStack.push(action);
        return cancelledOrder;
    }

    public Order processNextOrder() {
        Order order = orderQueue.dequeue();
        if (order == null) {
            return null;
        }
        order.setOrderStatus("Completed");
        orderHistory.updateStatus(order.getOrderID(), "Completed");
        salesTotal += order.getTotalAmount();

        Action action = new Action(ActionType.PROCESS_ORDER,
                "Processed order " + order.getOrderID());
        action.setOrder(order);
        undoStack.push(action);
        return order;
    }

    public String undoLastAction() {
        Action action = undoStack.pop();
        if (action == null) {
            return null;
        }

        boolean success = false;
        switch (action.getType()) {
            case ADD_ITEM:
                success = menu.removeByID(action.getItemAfter().getItemID()) != null;
                break;
            case DELETE_ITEM:
                success = menu.insertAt(action.getItemIndex(), action.getItemBefore());
                break;
            case UPDATE_ITEM:
                success = menu.replaceItem(action.getItemBefore());
                break;
            case SORT_MENU:
                menu.restoreItems(action.getMenuBefore());
                success = true;
                break;
            case ADD_CUSTOMER:
                success = customers.removeByID(action.getCustomer().getCustomerID());
                break;
            case PLACE_ORDER:
                boolean removedFromQueue =
                        orderQueue.removeByID(action.getOrder().getOrderID()) != null;
                boolean removedFromHistory =
                        orderHistory.removeByID(action.getOrder().getOrderID());
                success = removedFromQueue && removedFromHistory;
                break;
            case CANCEL_ORDER:
                Order restoredCancelled = new Order(action.getOrder());
                restoredCancelled.setOrderStatus("Pending");
                orderQueue.insertAt(action.getQueuePosition(), restoredCancelled);
                success = orderHistory.updateStatus(
                        restoredCancelled.getOrderID(), "Pending");
                break;
            case PROCESS_ORDER:
                Order restoredProcessed = new Order(action.getOrder());
                restoredProcessed.setOrderStatus("Pending");
                orderQueue.insertAt(0, restoredProcessed);
                success = orderHistory.updateStatus(
                        restoredProcessed.getOrderID(), "Pending");
                if (success) {
                    salesTotal -= restoredProcessed.getTotalAmount();
                    if (salesTotal < 0 && salesTotal > -0.001) {
                        salesTotal = 0.0;
                    }
                }
                break;
            default:
                success = false;
                break;
        }

        if (!success) {
            throw new IllegalStateException(
                    "Undo could not be completed because the related data is unavailable.");
        }
        return action.getDescription();
    }

    public int getMenuItemCount() {
        return menu.getItemCount();
    }

    public int getCustomerCount() {
        return customers.getCount();
    }

    public int getTotalOrderCount() {
        return orderHistory.getCount();
    }

    public int getPendingOrderCount() {
        return orderQueue.getSize();
    }

    public int getCompletedOrderCount() {
        return orderHistory.countByStatus("Completed");
    }

    public int getCancelledOrderCount() {
        return orderHistory.countByStatus("Cancelled");
    }

    public double getSalesTotal() {
        return salesTotal;
    }

    public double getPendingOrderValue() {
        return orderQueue.totalValue();
    }

    public double getAverageCompletedOrder() {
        int completed = getCompletedOrderCount();
        return completed == 0 ? 0.0 : salesTotal / completed;
    }

    public String getBestSellerText() {
        String[] names = new String[Menu.MAX_MENU_ITEMS];
        int[] quantities = new int[Menu.MAX_MENU_ITEMS];
        int uniqueItems = 0;

        for (Order order : orderHistory.toArray()) {
            if (!"Completed".equals(order.getOrderStatus())) {
                continue;
            }
            for (int i = 0; i < order.getOrderedItemCount(); i++) {
                OrderedItem orderedItem = order.getOrderedItem(i);
                int foundIndex = -1;
                for (int j = 0; j < uniqueItems; j++) {
                    if (names[j].equals(orderedItem.getItem().getItemName())) {
                        foundIndex = j;
                        break;
                    }
                }
                if (foundIndex == -1 && uniqueItems < Menu.MAX_MENU_ITEMS) {
                    foundIndex = uniqueItems;
                    uniqueItems++;
                    names[foundIndex] = orderedItem.getItem().getItemName();
                }
                if (foundIndex != -1) {
                    quantities[foundIndex] += orderedItem.getQuantity();
                }
            }
        }

        if (uniqueItems == 0) {
            return "Not available yet";
        }
        int bestIndex = 0;
        for (int i = 1; i < uniqueItems; i++) {
            if (quantities[i] > quantities[bestIndex]) {
                bestIndex = i;
            }
        }
        return names[bestIndex] + " (" + quantities[bestIndex] + " sold)";
    }

    public String billText(Order order) {
        StringBuilder bill = new StringBuilder();
        bill.append("CAFE BILL\n");
        bill.append("--------------------------------------------\n");
        bill.append("Order ID : ").append(order.getOrderID()).append("\n");
        bill.append("Customer : ").append(order.getCustomer().getCustomerName()).append("\n");
        bill.append("Contact  : ").append(order.getCustomer().getContactNumber()).append("\n");
        bill.append("Status   : ").append(order.getOrderStatus()).append("\n");
        bill.append("--------------------------------------------\n");
        bill.append(String.format(Locale.US, "%-20s%5s%9s%10s%n",
                "Item", "Qty", "Price", "Subtotal"));
        bill.append("--------------------------------------------\n");
        for (int i = 0; i < order.getOrderedItemCount(); i++) {
            OrderedItem item = order.getOrderedItem(i);
            bill.append(String.format(Locale.US, "%-20s%5d%9.0f%10.0f%n",
                    item.getItem().getItemName(), item.getQuantity(),
                    item.getItem().getPrice(), item.subtotal()));
        }
        bill.append("--------------------------------------------\n");
        bill.append(String.format(Locale.US, "%-30s%14s%n",
                "Total Amount (PKR)", String.format(Locale.US, "%,.0f",
                        order.getTotalAmount())));
        bill.append("--------------------------------------------\n");
        return bill.toString();
    }
}
