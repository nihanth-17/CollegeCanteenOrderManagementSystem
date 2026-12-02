package canteen;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class FileManager {
    public static final String DATA_DIR = "data";
    public static final String CUSTOMERS_FILE = DATA_DIR + "/customers.txt";
    public static final String MENU_FILE = DATA_DIR + "/menu.txt";
    public static final String ORDERS_FILE = DATA_DIR + "/orders.txt";
    public static final String REPORT_FILE = DATA_DIR + "/report.txt";

    public static void ensureDataDir() throws IOException {
        Path dir = Paths.get(DATA_DIR);
        if (!Files.exists(dir)) Files.createDirectories(dir);
    }

    public static List<Customer> loadCustomers() throws IOException {
        ensureDataDir();
        List<Customer> customers = new ArrayList<>();
        Path path = Paths.get(CUSTOMERS_FILE);
        if (!Files.exists(path)) return customers;

        Set<Integer> seenIds = new HashSet<>();

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            int lineNo = 0;
            while ((line = reader.readLine()) != null) {
                lineNo++;
                if (line.isBlank()) continue;
                String[] f = line.split("\\|", -1);
                if (f.length != 2) throw new IOException("Invalid field count at line " + lineNo);

                try {
                    int id = Integer.parseInt(f[0]);
                    if (id <= 0 || !seenIds.add(id)) throw new IOException("Invalid/Duplicate ID at line " + lineNo);
                    String name = f[1];
                    if (name.isBlank()) throw new IOException("Blank name at line " + lineNo);
                    customers.add(new Customer(id, name));
                } catch (NumberFormatException e) {
                    throw new IOException("Invalid ID format at line " + lineNo);
                }
            }
        }
        return customers;
    }

    public static List<MenuItem> loadMenu() throws IOException {
        ensureDataDir();
        List<MenuItem> menu = new ArrayList<>();
        Path path = Paths.get(MENU_FILE);
        if (!Files.exists(path)) return menu;

        Set<Integer> seenIds = new HashSet<>();
        Set<String> validCategories = Set.of("Snacks", "Meals", "Drinks");

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            int lineNo = 0;
            while ((line = reader.readLine()) != null) {
                lineNo++;
                if (line.isBlank()) continue;
                String[] f = line.split("\\|", -1);
                if (f.length != 4) throw new IOException("Invalid field count at line " + lineNo);

                try {
                    int id = Integer.parseInt(f[0]);
                    if (id <= 0 || !seenIds.add(id)) throw new IOException("Invalid/Duplicate ID at line " + lineNo);
                    String name = f[1];
                    String category = f[2];
                    int price = Integer.parseInt(f[3]);

                    if (name.isBlank()) throw new IOException("Blank name at line " + lineNo);
                    if (!validCategories.contains(category)) throw new IOException("Invalid category at line " + lineNo);
                    if (price < 1 || price > 100000) throw new IOException("Price out of bounds at line " + lineNo);

                    menu.add(new MenuItem(id, name, category, price));
                } catch (NumberFormatException e) {
                    throw new IOException("Invalid number format at line " + lineNo);
                }
            }
        }
        return menu;
    }

    public static List<FoodOrder> loadOrders(List<Customer> customers, List<MenuItem> menu) throws IOException {
        ensureDataDir();
        List<FoodOrder> orders = new ArrayList<>();
        Path path = Paths.get(ORDERS_FILE);
        if (!Files.exists(path)) return orders;

        Set<Integer> seenIds = new HashSet<>();
        Set<Integer> validCustomerIds = new HashSet<>();
        Map<Integer, Integer> menuPrices = new HashMap<>();
        for (Customer c : customers) validCustomerIds.add(c.getId());
        for (MenuItem m : menu) menuPrices.put(m.getId(), m.getUnitPriceRupees());

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            int lineNo = 0;
            while ((line = reader.readLine()) != null) {
                lineNo++;
                if (line.isBlank()) continue;
                String[] f = line.split("\\|", -1);
                if (f.length != 6) throw new IOException("Invalid field count at line " + lineNo);

                try {
                    int id = Integer.parseInt(f[0]);
                    int customerId = Integer.parseInt(f[1]);
                    int itemId = Integer.parseInt(f[2]);
                    int quantity = Integer.parseInt(f[3]);
                    int unitPrice = Integer.parseInt(f[4]);
                    OrderStatus status = OrderStatus.valueOf(f[5]);

                    if (id <= 0 || !seenIds.add(id)) throw new IOException("Invalid/Duplicate Order ID at line " + lineNo);
                    if (!validCustomerIds.contains(customerId)) throw new IOException("Unknown Customer ID at line " + lineNo);
                    if (!menuPrices.containsKey(itemId)) throw new IOException("Unknown Item ID at line " + lineNo);
                    if (quantity < 1 || quantity > 100) throw new IOException("Quantity out of bounds at line " + lineNo);
                    if (unitPrice != menuPrices.get(itemId)) throw new IOException("Captured price mismatch at line " + lineNo);

                    orders.add(new FoodOrder(id, customerId, itemId, quantity, unitPrice, status));
                } catch (IllegalArgumentException e) {
                    throw new IOException("Invalid data format at line " + lineNo);
                }
            }
        }
        return orders;
    }

    public static void saveCustomers(List<Customer> customers) throws IOException {
        ensureDataDir();
        Path target = Paths.get(CUSTOMERS_FILE);
        Path temp = Paths.get(CUSTOMERS_FILE + ".tmp");
        try (BufferedWriter writer = Files.newBufferedWriter(temp)) {
            for (Customer c : customers) {
                writer.write(c.getId() + "|" + c.getName());
                writer.newLine();
            }
        }
        Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
    }

    public static void saveMenu(List<MenuItem> menu) throws IOException {
        ensureDataDir();
        Path target = Paths.get(MENU_FILE);
        Path temp = Paths.get(MENU_FILE + ".tmp");
        try (BufferedWriter writer = Files.newBufferedWriter(temp)) {
            for (MenuItem m : menu) {
                writer.write(String.join("|",
                        String.valueOf(m.getId()), m.getName(), m.getCategory(), String.valueOf(m.getUnitPriceRupees())));
                writer.newLine();
            }
        }
        Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
    }

    public static void saveOrders(List<FoodOrder> orders) throws IOException {
        ensureDataDir();
        Path target = Paths.get(ORDERS_FILE);
        Path temp = Paths.get(ORDERS_FILE + ".tmp");
        try (BufferedWriter writer = Files.newBufferedWriter(temp)) {
            for (FoodOrder o : orders) {
                writer.write(String.join("|",
                        String.valueOf(o.getId()),
                        String.valueOf(o.getCustomerId()),
                        String.valueOf(o.getItemId()),
                        String.valueOf(o.getQuantity()),
                        String.valueOf(o.getUnitPriceRupees()),
                        o.getStatus().name()));
                writer.newLine();
            }
        }
        Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
    }

    public static void saveReport(int totalOrders, int pending, int ready, int collected, long collectedValue, int distinctCustomers) throws IOException {
        ensureDataDir();
        Path target = Paths.get(REPORT_FILE);
        Path temp = Paths.get(REPORT_FILE + ".tmp");
        try (BufferedWriter writer = Files.newBufferedWriter(temp)) {
            writer.write("=== CANTEEN REPORT ===");
            writer.newLine();
            writer.write("Total Orders: " + totalOrders);
            writer.newLine();
            writer.write("PENDING: " + pending);
            writer.newLine();
            writer.write("READY: " + ready);
            writer.newLine();
            writer.write("COLLECTED: " + collected);
            writer.newLine();
            writer.write("Collected Order Value: Rs " + collectedValue);
            writer.newLine();
            writer.write("Distinct Customers Who Ordered: " + distinctCustomers);
            writer.newLine();
        }
        Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
    }
}