package cafemanagementsystem;

public class CustomerLinkedList {
    private static class Node {
        Customer customer;
        Node next;

        Node(Customer customer) {
            this.customer = customer;
            this.next = null;
        }
    }

    private Node head;
    private Node tail;
    private int customerCount;

    public CustomerLinkedList() {
        head = null;
        tail = null;
        customerCount = 0;
    }

    public int getCount() {
        return customerCount;
    }

    public void addCustomer(Customer customer) {
        Node newNode = new Node(new Customer(customer));
        if (head == null) {
            head = newNode;
            tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
        customerCount++;
    }

    public Customer findByID(int customerID) {
        Node current = head;
        while (current != null) {
            if (current.customer.getCustomerID() == customerID) {
                return current.customer;
            }
            current = current.next;
        }
        return null;
    }

    public boolean removeByID(int customerID) {
        Node current = head;
        Node previous = null;

        while (current != null) {
            if (current.customer.getCustomerID() == customerID) {
                if (previous == null) {
                    head = current.next;
                } else {
                    previous.next = current.next;
                }
                if (current == tail) {
                    tail = previous;
                }
                customerCount--;
                return true;
            }
            previous = current;
            current = current.next;
        }
        return false;
    }

    public Customer[] toArray() {
        Customer[] customers = new Customer[customerCount];
        Node current = head;
        int index = 0;
        while (current != null) {
            customers[index] = new Customer(current.customer);
            index++;
            current = current.next;
        }
        return customers;
    }

    private void printHeader() {
        System.out.printf("%n%-8s%-26s%s%n", "ID", "Customer Name", "Contact Number");
        System.out.println("------------------------------------------------------------");
    }

    public void display() {
        if (head == null) {
            System.out.println("No customers found.");
            return;
        }
        printHeader();
        Node current = head;
        while (current != null) {
            current.customer.display();
            current = current.next;
        }
    }

    public int search(String keyword) {
        int matches = 0;
        System.out.println("\nCustomer search results for \"" + keyword + "\":");
        printHeader();

        Node current = head;
        while (current != null) {
            Customer customer = current.customer;
            if (String.valueOf(customer.getCustomerID()).equals(keyword)
                    || InputHelper.containsIgnoreCase(customer.getCustomerName(), keyword)
                    || InputHelper.containsIgnoreCase(customer.getContactNumber(), keyword)) {
                customer.display();
                matches++;
            }
            current = current.next;
        }

        if (matches == 0) {
            System.out.println("Customer not found.");
        }
        return matches;
    }
}
