package cafemanagementsystem;

import java.util.Locale;

public class OrderLinkedList {
    private static class Node {
        Order order;
        Node next;

        Node(Order order) {
            this.order = order;
            this.next = null;
        }
    }

    private Node head;
    private Node tail;
    private int orderCount;

    public OrderLinkedList() {
        head = null;
        tail = null;
        orderCount = 0;
    }

    public int getCount() {
        return orderCount;
    }

    public void addOrder(Order order) {
        Node newNode = new Node(order);
        if (head == null) {
            head = newNode;
            tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
        orderCount++;
    }

    public Order findByID(int orderID) {
        Node current = head;
        while (current != null) {
            if (current.order.getOrderID() == orderID) {
                return current.order;
            }
            current = current.next;
        }
        return null;
    }

    public boolean removeByID(int orderID) {
        Node current = head;
        Node previous = null;

        while (current != null) {
            if (current.order.getOrderID() == orderID) {
                if (previous == null) {
                    head = current.next;
                } else {
                    previous.next = current.next;
                }
                if (current == tail) {
                    tail = previous;
                }
                orderCount--;
                return true;
            }
            previous = current;
            current = current.next;
        }
        return false;
    }

    public boolean updateStatus(int orderID, String status) {
        Order order = findByID(orderID);
        if (order == null) {
            return false;
        }
        order.setOrderStatus(status);
        return true;
    }

    public int countByStatus(String status) {
        int count = 0;
        Node current = head;
        while (current != null) {
            if (current.order.getOrderStatus().equals(status)) {
                count++;
            }
            current = current.next;
        }
        return count;
    }

    public Order[] toArray() {
        Order[] orders = new Order[orderCount];
        Node current = head;
        int index = 0;
        while (current != null) {
            orders[index] = current.order;
            index++;
            current = current.next;
        }
        return orders;
    }

    public void display() {
        display("");
    }

    public void display(String statusFilter) {
        if (head == null) {
            System.out.println("No orders found.");
            return;
        }

        System.out.printf("%n%-10s%-24s%-14s%10s%n",
                "Order ID", "Customer", "Status", "Total (PKR)");
        System.out.println("------------------------------------------------------------");

        int shown = 0;
        Node current = head;
        while (current != null) {
            if (statusFilter.isEmpty()
                    || current.order.getOrderStatus().equals(statusFilter)) {
                current.order.displaySummary();
                shown++;
            }
            current = current.next;
        }

        if (shown == 0) {
            System.out.println("No " + statusFilter.toLowerCase(Locale.ROOT)
                    + " orders found.");
        }
    }

    public void printBestSeller() {
        String[] names = new String[Menu.MAX_MENU_ITEMS];
        int[] quantities = new int[Menu.MAX_MENU_ITEMS];
        int uniqueItems = 0;

        Node current = head;
        while (current != null) {
            if (current.order.getOrderStatus().equals("Completed")) {
                for (int i = 0; i < current.order.getOrderedItemCount(); i++) {
                    OrderedItem orderedItem = current.order.getOrderedItem(i);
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
            current = current.next;
        }

        if (uniqueItems == 0) {
            System.out.println("Best-selling item : Not available yet");
            return;
        }

        int bestIndex = 0;
        for (int i = 1; i < uniqueItems; i++) {
            if (quantities[i] > quantities[bestIndex]) {
                bestIndex = i;
            }
        }
        System.out.println("Best-selling item : " + names[bestIndex]
                + " (" + quantities[bestIndex] + " sold)");
    }
}
