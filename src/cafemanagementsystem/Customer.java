package cafemanagementsystem;

public class Customer {
    private int customerID;
    private String customerName;
    private String contactNumber;

    public Customer() {
        this(0, "", "");
    }

    public Customer(int customerID, String customerName, String contactNumber) {
        this.customerID = customerID;
        this.customerName = customerName;
        this.contactNumber = contactNumber;
    }

    public Customer(Customer other) {
        this(other.customerID, other.customerName, other.contactNumber);
    }

    public int getCustomerID() {
        return customerID;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void display() {
        System.out.printf("%-8d%-26s%s%n",
                customerID, customerName, contactNumber);
    }
}
