package canteen;

public class FoodOrder {
    private final int id;
    private final int customerId;
    private final int itemId;
    private final int quantity;
    private final int unitPriceRupees;
    private OrderStatus status;

    public FoodOrder(int id, int customerId, int itemId, int quantity, int unitPriceRupees, OrderStatus status) {
        this.id = id;
        this.customerId = customerId;
        this.itemId = itemId;
        this.quantity = quantity;
        this.unitPriceRupees = unitPriceRupees;
        this.status = status;
    }

    public int getId() { return id; }
    public int getCustomerId() { return customerId; }
    public int getItemId() { return itemId; }
    public int getQuantity() { return quantity; }
    public int getUnitPriceRupees() { return unitPriceRupees; }
    public OrderStatus getStatus() { return status; }

    public long getTotalRupees() {
        return (long) unitPriceRupees * quantity;
    }

    public boolean markReady() {
        if (status == OrderStatus.PENDING) {
            status = OrderStatus.READY;
            return true;
        }
        return false;
    }

    public boolean markCollected() {
        if (status == OrderStatus.READY) {
            status = OrderStatus.COLLECTED;
            return true;
        }
        return false;
    }

    public void showDetails(String itemName) {
        System.out.printf("Order %d | Item: %s (ID: %d) | Qty: %d | Total: Rs %d | Status: %s%n",
                id, itemName, itemId, quantity, getTotalRupees(), status);
    }
}