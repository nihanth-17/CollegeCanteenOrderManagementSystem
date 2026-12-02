package canteen;

public class MenuItem {
    private final int id;
    private final String name;
    private final String category;
    private final int unitPriceRupees;

    public MenuItem(int id, String name, String category, int unitPriceRupees) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.unitPriceRupees = unitPriceRupees;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public int getUnitPriceRupees() { return unitPriceRupees; }

    public void showDetails() {
        System.out.printf("Item %d | %s | %s | Rs %d%n", id, name, category, unitPriceRupees);
    }
}