package customer;

/**
 * Person (Module 3: abstract class).
 *
 * Holds the details common to every person. It cannot be instantiated
 * directly because display() has no body - subclasses must supply it.
 */
public abstract class Person {

    private String name;
    private String address;
    private String phone;

    /**
     * Constructor reused by subclasses through super(...) (Module 3: inheritance).
     */
    public Person(String name, String address, String phone) {
        this.name = name;
        this.address = address;
        this.phone = phone;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    /**
     * Abstract method (Module 3): every concrete subclass must override it.
     */
    public abstract void display();
}
