package canteen;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static CanteenService service;
    private static final String[] CATEGORIES = {"Snacks", "Meals", "Drinks"};

    public static void main(String[] args) {
        try {
            service = new CanteenService();
        } catch (IOException e) {
            System.out.println("FATAL: Could not load data. " + e.getMessage());
            return;
        }

        boolean exit = false;
        while (!exit) {
            System.out.println("\nMAIN MENU");
            System.out.println("1. Register customer");
            System.out.println("2. Staff menu");
            System.out.println("3. Customer menu");
            System.out.println("0. Exit");
            int choice = readInt("Choose option: ");

            switch (choice) {
                case 1 -> registerCustomer();
                case 2 -> staffMenu();
                case 3 -> customerMenu();
                case 0 -> exit = true;
                default -> System.out.println("Invalid choice.");
            }
        }
        System.out.println("Goodbye!");
    }

    private static void registerCustomer() {
        System.out.print("Enter customer name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be blank."); return;
        }
        try {
            service.registerCustomer(name);
            System.out.println("Customer registered successfully. ID: " + service.nextCustomerId() + 1);
        } catch (IOException e) {
            System.out.println("Error saving: " + e.getMessage());
        }
    }

    private static void staffMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\nSTAFF MENU");
            System.out.println("1. Add menu item");
            System.out.println("2. View menu");
            System.out.println("3. View orders");
            System.out.println("4. Mark order ready");
            System.out.println("5. Mark order collected");
            System.out.println("6. View reports");
            System.out.println("0. Back");
            int choice = readInt("Choose option: ");

            switch (choice) {
                case 1 -> addMenuItem();
                case 2 -> viewMenu();
                case 3 -> viewOrders();
                case 4 -> updateOrderStatus(true);
                case 5 -> updateOrderStatus(false);
                case 6 -> viewReports();
                case 0 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void customerMenu() {
        int id = readInt("Enter customer ID: ");
        Customer c = service.findCustomerById(id);
        if (c == null) {
            System.out.println("No customer found with ID " + id); return;
        }

        boolean back = false;
        while (!back) {
            System.out.println("\nCUSTOMER MENU (Logged in: " + c.getName() + ")");
            System.out.println("1. View menu");
            System.out.println("2. Place order");
            System.out.println("3. View my orders");
            System.out.println("0. Back");
            int choice = readInt("Choose option: ");

            switch (choice) {
                case 1 -> viewMenu();
                case 2 -> placeOrder(c.getId());
                case 3 -> viewMyOrders(c.getId());
                case 0 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void addMenuItem() {
        System.out.print("Enter item name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) { System.out.println("Name cannot be blank."); return; }

        System.out.println("Choose category:");
        for (int i = 0; i < CATEGORIES.length; i++) {
            System.out.println((i + 1) + ". " + CATEGORIES[i]);
        }
        int catChoice = readInt("Category choice: ");
        if (catChoice < 1 || catChoice > CATEGORIES.length) {
            System.out.println("Invalid category."); return;
        }
        String category = CATEGORIES[catChoice - 1];

        int price = readInt("Unit price in rupees (1-100000): ");
        if (price < 1 || price > 100000) {
            System.out.println("Price must be between 1 and 100,000."); return;
        }

        try {
            service.addMenuItem(name, category, price);
            System.out.println("Menu item saved successfully.");
        } catch (IOException e) {
            System.out.println("Error saving: " + e.getMessage());
        }
    }

    private static void viewMenu() {
        List<MenuItem> menu = service.getMenu();
        if (menu.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        System.out.println("--- Menu ---");
        for (MenuItem m : menu) m.showDetails();
    }

    private static void viewOrders() {
        List<FoodOrder> orders = service.getAllOrders();
        if (orders.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        System.out.println("--- All Orders ---");
        for (FoodOrder o : orders) {
            MenuItem m = service.findMenuItemById(o.getItemId());
            o.showDetails(m != null ? m.getName() : "Unknown");
        }
    }

    private static void updateOrderStatus(boolean markReady) {
        int orderId = readInt("Enter Order ID: ");
        FoodOrder o = service.findOrderById(orderId);
        if (o == null) {
            System.out.println("Order not found."); return;
        }

        try {
            if (markReady) {
                if (service.markReady(orderId)) System.out.println("Order status saved: READY");
                else System.out.println("Order cannot be marked READY from its current status.");
            } else {
                if (service.markCollected(orderId)) System.out.println("Order status saved: COLLECTED");
                else System.out.println("Order cannot be marked COLLECTED from its current status.");
            }
        } catch (IOException e) {
            System.out.println("Error saving: " + e.getMessage());
        }
    }

    private static void placeOrder(int customerId) {
        int itemId = readInt("Enter Item ID: ");
        MenuItem m = service.findMenuItemById(itemId);
        if (m == null) {
            System.out.println("Item not found."); return;
        }

        int quantity = readInt("Quantity (1-100): ");
        if (quantity < 1 || quantity > 100) {
            System.out.println("Quantity must be between 1 and 100."); return;
        }

        try {
            service.placeOrder(customerId, itemId, quantity, m.getUnitPriceRupees());
            long total = (long) m.getUnitPriceRupees() * quantity;
            System.out.println("Order saved. Total: Rs " + total + " | Status: PENDING");
        } catch (IOException e) {
            System.out.println("Error saving: " + e.getMessage());
        }
    }

    private static void viewMyOrders(int customerId) {
        List<FoodOrder> myOrders = service.getOrdersForCustomer(customerId);
        if (myOrders.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        System.out.println("--- My Orders ---");
        for (FoodOrder o : myOrders) {
            MenuItem m = service.findMenuItemById(o.getItemId());
            o.showDetails(m != null ? m.getName() : "Unknown");
        }
    }

    private static void viewReports() {
        List<FoodOrder> orders = service.getAllOrders();
        if (orders.isEmpty()) {
            System.out.println("No records found.");
            return;
        }

        int pending = 0, ready = 0, collected = 0;
        long collectedValue = 0;
        java.util.Set<Integer> distinctCustomers = new java.util.HashSet<>();

        for (FoodOrder o : orders) {
            distinctCustomers.add(o.getCustomerId());
            switch (o.getStatus()) {
                case PENDING -> pending++;
                case READY -> ready++;
                case COLLECTED -> { collected++; collectedValue += o.getTotalRupees(); }
            }
        }

        System.out.println("\n=== CANTEEN REPORT ===");
        System.out.println("Total Orders: " + orders.size());
        System.out.println("PENDING: " + pending);
        System.out.println("READY: " + ready);
        System.out.println("COLLECTED: " + collected);
        System.out.println("Collected Order Value: Rs " + collectedValue);
        System.out.println("Distinct Customers Who Ordered: " + distinctCustomers.size());

        System.out.print("\nSave report? (y/n): ");
        String ans = scanner.nextLine().trim();
        if (ans.equalsIgnoreCase("y")) {
            try {
                service.generateReport();
                System.out.println("Report saved successfully.");
            } catch (IOException e) {
                System.out.println("Error saving report: " + e.getMessage());
            }
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}