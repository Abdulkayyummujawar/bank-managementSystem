package customer;

/**
 * Customer (Module 3: inheritance + method overriding).
 *
 * Extends the abstract Person class and adds a customer id.
 */
public class Customer extends Person {

    private static int customerCount = 0;   // Module 2: static member

    private final String customerId;        // Module 2: final field

    /**
     * Full constructor - passes the shared fields up to Person with super(...).
     */
    public Customer(String name, String address, String phone) {
        super(name, address, phone);
        this.customerId = String.format("C%03d", ++customerCount);
    }

    /**
     * Convenience constructor used by the console menu: only the name is
     * collected, so address and phone get a placeholder value.
     */
    public Customer(String name) {
        this(name, "Not provided", "Not provided");
    }

    public String getCustomerId() {
        return customerId;
    }

    /**
     * Module 3: method overriding of Person.display().
     */
    @Override
    public void display() {
        System.out.println("Customer ID    : " + customerId);
        System.out.println("Customer Name  : " + getName());
        System.out.println("Address        : " + getAddress());
        System.out.println("Phone          : " + getPhone());
    }
}
