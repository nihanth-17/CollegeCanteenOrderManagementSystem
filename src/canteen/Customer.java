package canteen;

public class Customer extends User {
    public Customer(int id, String name) {
        super(id, name);
    }

    @Override
    public void showProfile() {
        System.out.println("ID: " + getId() + " | Name: " + getName());
    }
}