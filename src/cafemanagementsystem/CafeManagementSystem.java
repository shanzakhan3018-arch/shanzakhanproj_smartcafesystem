package cafemanagementsystem;

import java.util.Locale;

public class CafeManagementSystem {
    private Menu menu;
    private CustomerLinkedList customers;
    private OrderQueue orderQueue;
    private OrderLinkedList orderHistory;
    private ActionStack undoStack;
    private double salesTotal;
    private int nextCustomerID;
    private int nextOrderID;

    public CafeManagementSystem() {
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

    private Customer createCustomerFromInput() {
        String name = InputHelper.readLine("Enter customer name: ");
        String contact = InputHelper.readLine("Enter contact number: ");
        Customer customer = new Customer(nextCustomerID, name, contact);
        nextCustomerID++;
        customers.addCustomer(customer);

        Action action = new Action(ActionType.ADD_CUSTOMER,
                "Added customer " + name + " (ID " + customer.getCustomerID() + ")");
        action.setCustomer(customer);
        undoStack.push(action);
        return customer;
    }

    private Customer chooseCustomer() {
        System.out.println("\nCustomer options:");
        System.out.println("1. Existing customer");
        System.out.println("2. New customer");
        System.out.println("0. Cancel order");
        int choice = InputHelper.readInt("Enter choice: ", 0, 2);

        if (choice == 0) {
            return null;
        }
        if (choice == 2) {
            Customer customer = createCustomerFromInput();
            System.out.println("Customer added successfully. Customer ID: "
                    + customer.getCustomerID());
            return customer;
        }

        customers.display();
        int customerID = InputHelper.readInt(
                "Enter customer ID (0 to cancel): ", 0, 1000000);
        if (customerID == 0) {
            return null;
        }
        Customer customer = customers.findByID(customerID);
        if (customer == null) {
            System.out.println("Customer not found.");
            return null;
        }
        return new Customer(customer);
    }

    public void displayMenu() {
        menu.display();
    }

    public void addFoodItem() {
        if (menu.getItemCount() >= Menu.MAX_MENU_ITEMS) {
            System.out.println("Menu is full. Cannot add more items.");
            return;
        }

        int itemID = InputHelper.readInt("Enter item ID: ", 1, 1000000);
        if (menu.findByID(itemID) != null) {
            System.out.println("An item with this ID already exists.");
            return;
        }

        String name = InputHelper.readLine("Enter item name: ");
        if (menu.nameExists(name)) {
            System.out.println("An item with this name already exists.");
            return;
        }
        String category = InputHelper.readLine("Enter category: ");
        double price = InputHelper.readDouble("Enter price (PKR): ", 1, 100000);
        boolean available = InputHelper.readYesNo("Is this item available? (y/n): ");

        FoodItem item = new FoodItem(itemID, name, category, price, available);
        if (!menu.addItem(item)) {
            System.out.println("Item could not be added.");
            return;
        }

        Action action = new Action(ActionType.ADD_ITEM,
                "Added menu item " + name + " (ID " + itemID + ")");
        action.setItemAfter(item);
        undoStack.push(action);
        System.out.println("Item added successfully.");
    }

    public void updateFoodItem() {
        displayMenu();
        int itemID = InputHelper.readInt(
                "\nEnter item ID to update (0 to cancel): ", 0, 1000000);
        if (itemID == 0) {
            return;
        }

        FoodItem item = menu.findByID(itemID);
        if (item == null) {
            System.out.println("Item not found.");
            return;
        }

        FoodItem oldItem = new FoodItem(item);
        System.out.println("\nCurrent item:");
        oldItem.display();
        System.out.println("Leave a field blank to keep its current value.");

        String newName = InputHelper.readLine("New name: ", true);
        if (!newName.isEmpty()) {
            if (menu.nameExists(newName, itemID)) {
                System.out.println("Another item already has this name. Update cancelled.");
                return;
            }
            item.setItemName(newName);
        }

        String newCategory = InputHelper.readLine("New category: ", true);
        if (!newCategory.isEmpty()) {
            item.setCategory(newCategory);
        }

        String priceInput = InputHelper.readLine("New price (PKR): ", true);
        if (!priceInput.isEmpty()) {
            try {
                double newPrice = Double.parseDouble(priceInput);
                if (!Double.isFinite(newPrice) || newPrice <= 0 || newPrice > 100000) {
                    item.copyFrom(oldItem);
                    System.out.println("Invalid price. Update cancelled.");
                    return;
                }
                item.setPrice(newPrice);
            } catch (NumberFormatException exception) {
                item.copyFrom(oldItem);
                System.out.println("Invalid price. Update cancelled.");
                return;
            }
        }

        String availabilityInput = InputHelper.readLine(
                "Available? (y/n, blank to keep): ", true).toLowerCase(Locale.ROOT);
        if (availabilityInput.equals("y") || availabilityInput.equals("yes")) {
            item.setAvailable(true);
        } else if (availabilityInput.equals("n") || availabilityInput.equals("no")) {
            item.setAvailable(false);
        } else if (!availabilityInput.isEmpty()) {
            item.copyFrom(oldItem);
            System.out.println("Invalid availability value. Update cancelled.");
            return;
        }

        Action action = new Action(ActionType.UPDATE_ITEM,
                "Updated menu item " + oldItem.getItemName() + " (ID " + itemID + ")");
        action.setItemBefore(oldItem);
        action.setItemAfter(item);
        undoStack.push(action);
        System.out.println("Item updated successfully.");
        item.display();
    }

    public void deleteFoodItem() {
        displayMenu();
        int itemID = InputHelper.readInt(
                "\nEnter item ID to delete (0 to cancel): ", 0, 1000000);
        if (itemID == 0) {
            return;
        }

        FoodItem item = menu.findByID(itemID);
        if (item == null) {
            System.out.println("Item not found.");
            return;
        }

        int removedIndex = menu.findIndexByID(itemID);
        System.out.println("\nSelected item:");
        item.display();
        if (!InputHelper.readYesNo("Are you sure you want to delete this item? (y/n): ")) {
            System.out.println("Delete cancelled.");
            return;
        }

        FoodItem removedItem = menu.removeByID(itemID);
        if (removedItem == null) {
            System.out.println("Item could not be deleted.");
            return;
        }

        Action action = new Action(ActionType.DELETE_ITEM,
                "Deleted menu item " + removedItem.getItemName() + " (ID " + itemID + ")");
        action.setItemBefore(removedItem);
        action.setItemIndex(removedIndex);
        undoStack.push(action);
        System.out.println("Item deleted successfully.");
    }

    public void searchFoodItem() {
        String keyword = InputHelper.readLine(
                "Enter item ID, name, or category to search: ");
        menu.search(keyword);
    }

    public void sortFoodItems() {
        System.out.println("\nSort menu by price:");
        System.out.println("1. Low to high");
        System.out.println("2. High to low");
        System.out.println("0. Cancel");
        int choice = InputHelper.readInt("Enter choice: ", 0, 2);
        if (choice == 0) {
            return;
        }

        Action action = new Action(ActionType.SORT_MENU,
                choice == 1 ? "Sorted menu by price (low to high)"
                        : "Sorted menu by price (high to low)");
        action.setMenuBefore(menu.copyItems());

        menu.sortByPrice(choice == 1);
        undoStack.push(action);
        System.out.println("Menu sorted successfully.");
        displayMenu();
    }

    public void addCustomer() {
        Customer customer = createCustomerFromInput();
        System.out.println("Customer added successfully. Customer ID: "
                + customer.getCustomerID());
    }

    public void displayCustomers() {
        customers.display();
    }

    public void searchCustomer() {
        String keyword = InputHelper.readLine(
                "Enter customer ID, name, or contact number: ");
        customers.search(keyword);
    }

    public double calculateTotal(Order order) {
        return order.calculateTotal();
    }

    public void generateBill(Order order) {
        order.displayBill();
    }

    public void generateBill() {
        if (orderHistory.getCount() == 0) {
            System.out.println("No orders found.");
            return;
        }
        orderHistory.display();
        int orderID = InputHelper.readInt(
                "\nEnter order ID for bill (0 to cancel): ", 0, 1000000);
        if (orderID == 0) {
            return;
        }
        Order order = orderHistory.findByID(orderID);
        if (order == null) {
            System.out.println("Order not found.");
            return;
        }
        generateBill(order);
    }

    public void placeOrder() {
        Customer customer = chooseCustomer();
        if (customer == null) {
            System.out.println("Order cancelled.");
            return;
        }

        Order order = new Order(nextOrderID, customer);
        menu.display(true);
        System.out.println("\nAdd items to the order. Enter 0 when finished.");

        while (true) {
            int itemID = InputHelper.readInt(
                    "Enter item ID (0 to finish): ", 0, 1000000);
            if (itemID == 0) {
                break;
            }

            FoodItem item = menu.findByID(itemID);
            if (item == null) {
                System.out.println("Item not found. Please try again.");
                continue;
            }
            if (!item.isAvailable()) {
                System.out.println(item.getItemName() + " is currently unavailable.");
                continue;
            }

            int quantity = InputHelper.readInt("Enter quantity: ", 1, 100);
            if (!order.addItem(item, quantity)) {
                System.out.println("This order cannot contain more different items.");
                break;
            }

            System.out.println("Added " + quantity + " x " + item.getItemName()
                    + ". Current total: " + InputHelper.money(calculateTotal(order)));
        }

        if (order.getOrderedItemCount() == 0) {
            System.out.println("Order cancelled because no items were selected.");
            return;
        }

        order.refreshTotal();
        generateBill(order);
        if (!InputHelper.readYesNo("Confirm this order? (y/n): ")) {
            System.out.println("Order cancelled.");
            return;
        }

        nextOrderID++;
        orderQueue.enqueue(order);
        orderHistory.addOrder(order);

        Action action = new Action(ActionType.PLACE_ORDER,
                "Placed order " + order.getOrderID() + " for "
                + customer.getCustomerName());
        action.setOrder(order);
        undoStack.push(action);

        System.out.println("Order placed successfully. Order ID: " + order.getOrderID());
        System.out.println("Your order has been added to pending orders.");
    }

    public void viewOrders() {
        System.out.println("\nView orders:");
        System.out.println("1. Pending orders");
        System.out.println("2. Completed orders");
        System.out.println("3. Cancelled orders");
        System.out.println("4. All orders");
        System.out.println("0. Back");
        int choice = InputHelper.readInt("Enter choice: ", 0, 4);

        if (choice == 1) {
            orderQueue.display();
        } else if (choice == 2) {
            orderHistory.display("Completed");
        } else if (choice == 3) {
            orderHistory.display("Cancelled");
        } else if (choice == 4) {
            orderHistory.display();
        }
    }

    public void cancelOrder() {
        if (orderQueue.isEmpty()) {
            System.out.println("No pending orders to cancel.");
            return;
        }

        orderQueue.display();
        int orderID = InputHelper.readInt(
                "\nEnter pending order ID to cancel (0 to go back): ", 0, 1000000);
        if (orderID == 0) {
            return;
        }

        OrderQueue.RemovalResult result = orderQueue.removeByID(orderID);
        if (result == null) {
            System.out.println("Pending order not found. Completed or cancelled orders "
                    + "cannot be cancelled.");
            return;
        }

        Order cancelledOrder = result.getOrder();
        cancelledOrder.setOrderStatus("Cancelled");
        orderHistory.updateStatus(orderID, "Cancelled");

        Action action = new Action(ActionType.CANCEL_ORDER,
                "Cancelled order " + orderID);
        action.setOrder(cancelledOrder);
        action.setQueuePosition(result.getPosition());
        undoStack.push(action);

        System.out.println("Order " + orderID + " cancelled successfully.");
    }

    public void processNextOrder() {
        Order order = orderQueue.dequeue();
        if (order == null) {
            System.out.println("No pending orders.");
            return;
        }

        order.setOrderStatus("Completed");
        orderHistory.updateStatus(order.getOrderID(), "Completed");
        salesTotal += order.getTotalAmount();

        Action action = new Action(ActionType.PROCESS_ORDER,
                "Processed order " + order.getOrderID());
        action.setOrder(order);
        undoStack.push(action);

        System.out.println("Order processed successfully.");
        generateBill(order);
        System.out.println("Updated total sales: " + InputHelper.money(salesTotal));
    }

    public void viewSalesReport() {
        int completed = orderHistory.countByStatus("Completed");
        int cancelled = orderHistory.countByStatus("Cancelled");
        int pending = orderQueue.getSize();
        double average = completed == 0 ? 0.0 : salesTotal / completed;

        System.out.println("\n============================================================");
        System.out.println("                       SALES REPORT");
        System.out.println("============================================================");
        System.out.println("Total orders placed : " + orderHistory.getCount());
        System.out.println("Completed orders    : " + completed);
        System.out.println("Pending orders      : " + pending);
        System.out.println("Cancelled orders    : " + cancelled);
        System.out.println("Total sales         : " + InputHelper.money(salesTotal));
        System.out.println("Average completed order: " + InputHelper.money(average));
        System.out.println("Pending order value : "
                + InputHelper.money(orderQueue.totalValue()));
        orderHistory.printBestSeller();
        System.out.println("============================================================");
    }

    public void viewRecentActions() {
        undoStack.display();
    }

    public void undoLastAction() {
        Action action = undoStack.pop();
        if (action == null) {
            System.out.println("There is no action to undo.");
            return;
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
                Order restoredCancelledOrder = new Order(action.getOrder());
                restoredCancelledOrder.setOrderStatus("Pending");
                orderQueue.insertAt(action.getQueuePosition(), restoredCancelledOrder);
                success = orderHistory.updateStatus(
                        restoredCancelledOrder.getOrderID(), "Pending");
                break;
            case PROCESS_ORDER:
                Order restoredProcessedOrder = new Order(action.getOrder());
                restoredProcessedOrder.setOrderStatus("Pending");
                orderQueue.insertAt(0, restoredProcessedOrder);
                success = orderHistory.updateStatus(
                        restoredProcessedOrder.getOrderID(), "Pending");
                if (success) {
                    salesTotal -= restoredProcessedOrder.getTotalAmount();
                    if (salesTotal < 0 && salesTotal > -0.001) {
                        salesTotal = 0.0;
                    }
                }
                break;
            default:
                success = false;
                break;
        }

        if (success) {
            System.out.println("Undo successful: " + action.getDescription());
        } else {
            System.out.println("Undo could not be completed because the related data "
                    + "is no longer available.");
        }
    }

    private void printMainMenu() {
        System.out.println("\n============================================================");
        System.out.println("                 CAFE MANAGEMENT SYSTEM");
        System.out.println("============================================================");
        System.out.println(" MENU MANAGEMENT");
        System.out.println("  1. Display Menu");
        System.out.println("  2. Add Food Item");
        System.out.println("  3. Update Food Item");
        System.out.println("  4. Delete Food Item");
        System.out.println("  5. Search Food Item");
        System.out.println("  6. Sort Food Items by Price");
        System.out.println("\n CUSTOMER MANAGEMENT");
        System.out.println("  7. Add Customer");
        System.out.println("  8. Display Customers");
        System.out.println("  9. Search Customer");
        System.out.println("\n ORDER MANAGEMENT");
        System.out.println(" 10. Place Order");
        System.out.println(" 11. View Orders");
        System.out.println(" 12. Cancel Pending Order");
        System.out.println(" 13. Process Next Order");
        System.out.println(" 14. Generate Bill");
        System.out.println(" 15. View Sales Report");
        System.out.println("\n ACTIVITY / UNDO");
        System.out.println(" 16. Undo Last Action");
        System.out.println(" 17. View Recent Actions");
        System.out.println("\n  0. Exit");
        System.out.println("============================================================");
    }

    public void run() {
        while (true) {
            printMainMenu();
            int choice = InputHelper.readInt("Enter your choice: ", 0, 17);

            switch (choice) {
                case 1:
                    displayMenu();
                    break;
                case 2:
                    addFoodItem();
                    break;
                case 3:
                    updateFoodItem();
                    break;
                case 4:
                    deleteFoodItem();
                    break;
                case 5:
                    searchFoodItem();
                    break;
                case 6:
                    sortFoodItems();
                    break;
                case 7:
                    addCustomer();
                    break;
                case 8:
                    displayCustomers();
                    break;
                case 9:
                    searchCustomer();
                    break;
                case 10:
                    placeOrder();
                    break;
                case 11:
                    viewOrders();
                    break;
                case 12:
                    cancelOrder();
                    break;
                case 13:
                    processNextOrder();
                    break;
                case 14:
                    generateBill();
                    break;
                case 15:
                    viewSalesReport();
                    break;
                case 16:
                    undoLastAction();
                    break;
                case 17:
                    viewRecentActions();
                    break;
                case 0:
                    System.out.println("\nThank you for using the Cafe Management System.");
                    return;
                default:
                    break;
            }
        }
    }

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    javax.swing.UIManager.setLookAndFeel(
                            javax.swing.UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ignored) {
                }
                CafeGUI gui = new CafeGUI();
                gui.setVisible(true);
            }
        });
    }
}
