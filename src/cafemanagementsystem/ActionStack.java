package cafemanagementsystem;

public class ActionStack {
    private static class Node {
        Action action;
        Node next;

        Node(Action action) {
            this.action = action;
            this.next = null;
        }
    }

    private Node top;
    private int stackSize;

    public ActionStack() {
        top = null;
        stackSize = 0;
    }

    public boolean isEmpty() {
        return top == null;
    }

    public int getSize() {
        return stackSize;
    }

    public void push(Action action) {
        Node newNode = new Node(action);
        newNode.next = top;
        top = newNode;
        stackSize++;
    }

    public Action pop() {
        if (top == null) {
            return null;
        }
        Action removedAction = top.action;
        top = top.next;
        stackSize--;
        return removedAction;
    }

    public Action[] toArray() {
        Action[] actions = new Action[stackSize];
        Node current = top;
        int index = 0;
        while (current != null) {
            actions[index] = current.action;
            index++;
            current = current.next;
        }
        return actions;
    }

    public void display() {
        if (top == null) {
            System.out.println("No recent actions.");
            return;
        }

        System.out.println("\nRecent actions (latest first):");
        Node current = top;
        int number = 1;
        while (current != null) {
            System.out.println(number + ". " + current.action.getDescription());
            current = current.next;
            number++;
        }
    }
}
