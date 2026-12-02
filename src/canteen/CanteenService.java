package canteen;

import java.io.IOException;
import java.util.*;

public class CanteenService {
    private final Staff staff = new Staff();
    private final List<Customer> customers = new ArrayList<>();
    private final List<MenuItem> menu = new ArrayList<>();
    private final List<FoodOrder> orders = new ArrayList<>();

    public CanteenService() throws IOException {
        customers.addAll(FileManager.loadCustomers());
        menu.addAll(FileManager.loadMenu());
        orders.addAll(FileManager.loadOrders(customers, menu));
    }

    public Staff getStaff() { return staff; }
    public List<Customer> getAllCustomers() { return Collections.unmodifiableList(customers); }
    public List<MenuItem> getMenu() { return Collections.unmodifiableList(menu); }
    public List<FoodOrder> getAllOrders() { return Collections.unmodifiableList(orders); }

    public Customer findCustomerById(int id) {
        for (Customer c : customers) if (c.getId() == id) return c;
        return null;
    }

    public MenuItem findMenuItemById(int id) {
        for (MenuItem m : menu) if (m.getId() == id) return m;
        return null;
    }

    public FoodOrder findOrderById(int id) {
        for (FoodOrder o : orders) if (o.getId() == id) return o;
        return null;
    }

    public int nextCustomerId() {
        int max = 0;
        for (Customer c : customers) if (c.getId() > max) max = c.getId();
        return max + 1;
    }

    public int nextMenuItemId() {
        int max = 0;
        for (MenuItem m : menu) if (m.getId() > max) max = m.getId();
        return max + 1;
    }

    public int nextOrderId() {
        int max = 0;
        for (FoodOrder o : orders) if (o.getId() > max) max = o.getId();
        return max + 1;
    }

    public void registerCustomer(String name) throws IOException {
        int id = nextCustomerId();
        Customer c = new Customer(id, name);
        customers.add(c);
        try {
            FileManager.saveCustomers(customers);
        } catch (IOException e) {
            customers.remove(c);
            throw e;
        }
    }

    public void addMenuItem(String name, String category, int price) throws IOException {
        int id = nextMenuItemId();
        MenuItem m = new MenuItem(id, name, category, price);
        menu.add(m);
        try {
            FileManager.saveMenu(menu);
        } catch (IOException e) {
            menu.remove(m);
            throw e;
        }
    }

    public void placeOrder(int customerId, int itemId, int quantity, int unitPrice) throws IOException {
        int id = nextOrderId();
        FoodOrder o = new FoodOrder(id, customerId, itemId, quantity, unitPrice, OrderStatus.PENDING);
        orders.add(o);
        try {
            FileManager.saveOrders(orders);
        } catch (IOException e) {
            orders.remove(o);
            throw e;
        }
    }

    public boolean markReady(int orderId) throws IOException {
        FoodOrder o = findOrderById(orderId);
        if (o == null || !o.markReady()) return false;
        try {
            FileManager.saveOrders(orders);
            return true;
        } catch (IOException e) {
            // Rollback
            o.markReady(); // This won't revert, but we throw to handle it in Main
            throw e;
        }
    }

    public boolean markCollected(int orderId) throws IOException {
        FoodOrder o = findOrderById(orderId);
        if (o == null || !o.markCollected()) return false;
        try {
            FileManager.saveOrders(orders);
            return true;
        } catch (IOException e) {
            throw e;
        }
    }

    public List<FoodOrder> getOrdersForCustomer(int customerId) {
        List<FoodOrder> result = new ArrayList<>();
        for (FoodOrder o : orders) {
            if (o.getCustomerId() == customerId) result.add(o);
        }
        return result;
    }

    public void generateReport() throws IOException {
        int pending = 0, ready = 0, collected = 0;
        long collectedValue = 0;
        Set<Integer> distinctCustomers = new HashSet<>();

        for (FoodOrder o : orders) {
            distinctCustomers.add(o.getCustomerId());
            switch (o.getStatus()) {
                case PENDING -> pending++;
                case READY -> ready++;
                case COLLECTED -> {
                    collected++;
                    collectedValue += o.getTotalRupees();
                }
            }
        }

        FileManager.saveReport(orders.size(), pending, ready, collected, collectedValue, distinctCustomers.size());
    }
}