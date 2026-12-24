package cafemanagementsystem;

public class OrderQueue {
    public static class RemovalResult {
        private Order order;
        private int position;

        public RemovalResult(Order order, int position) {
            this.order = order;
            this.position = position;
        }

        public Order getOrder() {
            return order;
        }

        public int getPosition() {
            return position;
        }
    }

    private static class Node {
        Order order;
        Node next;

        Node(Order order) {
            this.order = order;
            this.next = null;
        }
    }

    private Node front;
    private Node rear;
    private int queueSize;

    public OrderQueue() {
        front = null;
        rear = null;
        queueSize = 0;
    }

    public boolean isEmpty() {
        return front == null;
    }

    public int getSize() {
        return queueSize;
    }

    public void enqueue(Order order) {
        Node newNode = new Node(order);
        if (rear == null) {
            front = newNode;
            rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }
        queueSize++;
    }

    public Order dequeue() {
        if (front == null) {
            return null;
        }
        Order removedOrder = front.order;
        front = front.next;
        if (front == null) {
            rear = null;
        }
        queueSize--;
        return removedOrder;
    }

    public RemovalResult removeByID(int orderID) {
        Node current = front;
        Node previous = null;
        int position = 0;

        while (current != null) {
            if (current.order.getOrderID() == orderID) {
                Order removedOrder = current.order;
                if (previous == null) {
                    front = current.next;
                } else {
                    previous.next = current.next;
                }
                if (current == rear) {
                    rear = previous;
                }
                queueSize--;
                return new RemovalResult(removedOrder, position);
            }
            previous = current;
            current = current.next;
            position++;
        }
        return null;
    }

    public void insertAt(int position, Order order) {
        if (position <= 0 || front == null) {
            Node newNode = new Node(order);
            newNode.next = front;
            front = newNode;
            if (rear == null) {
                rear = newNode;
            }
            queueSize++;
            return;
        }

        Node current = front;
        int currentPosition = 0;
        while (current.next != null && currentPosition < position - 1) {
            current = current.next;
            currentPosition++;
        }

        Node newNode = new Node(order);
        newNode.next = current.next;
        current.next = newNode;
        if (newNode.next == null) {
            rear = newNode;
        }
        queueSize++;
    }

    public Order[] toArray() {
        Order[] orders = new Order[queueSize];
        Node current = front;
        int index = 0;
        while (current != null) {
            orders[index] = current.order;
            index++;
            current = current.next;
        }
        return orders;
    }

    public double totalValue() {
        double total = 0.0;
        Node current = front;
        while (current != null) {
            total += current.order.getTotalAmount();
            current = current.next;
        }
        return total;
    }

    public void display() {
        if (front == null) {
            System.out.println("No pending orders.");
            return;
        }

        System.out.println("\nPending orders (first order will be processed first):");
        System.out.printf("%-10s%-24s%-14s%10s%n",
                "Order ID", "Customer", "Status", "Total (PKR)");
        System.out.println("------------------------------------------------------------");

        Node current = front;
        while (current != null) {
            current.order.displaySummary();
            current = current.next;
        }
    }
}
