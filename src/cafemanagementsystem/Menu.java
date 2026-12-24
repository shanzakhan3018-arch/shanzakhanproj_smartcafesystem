package cafemanagementsystem;

public class Menu {
    public static final int MAX_MENU_ITEMS = 100;

    private FoodItem[] foodItems;
    private int itemCount;

    public Menu() {
        foodItems = new FoodItem[MAX_MENU_ITEMS];
        itemCount = 0;
    }

    public int getItemCount() {
        return itemCount;
    }

    public int findIndexByID(int itemID) {
        for (int i = 0; i < itemCount; i++) {
            if (foodItems[i].getItemID() == itemID) {
                return i;
            }
        }
        return -1;
    }

    public FoodItem findByID(int itemID) {
        int index = findIndexByID(itemID);
        return index == -1 ? null : foodItems[index];
    }

    public boolean nameExists(String name) {
        return nameExists(name, -1);
    }

    public boolean nameExists(String name, int exceptItemID) {
        for (int i = 0; i < itemCount; i++) {
            if (foodItems[i].getItemID() != exceptItemID
                    && InputHelper.equalsIgnoreCase(foodItems[i].getItemName(), name)) {
                return true;
            }
        }
        return false;
    }

    public boolean addItem(FoodItem item) {
        if (itemCount >= MAX_MENU_ITEMS || findIndexByID(item.getItemID()) != -1) {
            return false;
        }
        foodItems[itemCount] = new FoodItem(item);
        itemCount++;
        return true;
    }

    public boolean insertAt(int index, FoodItem item) {
        if (itemCount >= MAX_MENU_ITEMS || findIndexByID(item.getItemID()) != -1) {
            return false;
        }
        if (index < 0) {
            index = 0;
        }
        if (index > itemCount) {
            index = itemCount;
        }
        for (int i = itemCount; i > index; i--) {
            foodItems[i] = foodItems[i - 1];
        }
        foodItems[index] = new FoodItem(item);
        itemCount++;
        return true;
    }

    public FoodItem removeByID(int itemID) {
        int index = findIndexByID(itemID);
        if (index == -1) {
            return null;
        }
        FoodItem removedItem = new FoodItem(foodItems[index]);
        for (int i = index; i < itemCount - 1; i++) {
            foodItems[i] = foodItems[i + 1];
        }
        itemCount--;
        foodItems[itemCount] = null;
        return removedItem;
    }

    public boolean replaceItem(FoodItem item) {
        int index = findIndexByID(item.getItemID());
        if (index == -1) {
            return false;
        }
        foodItems[index] = new FoodItem(item);
        return true;
    }

    private void printHeader() {
        System.out.printf("%n%-8s%-24s%-16s%10s   %s%n",
                "ID", "Item Name", "Category", "Price (PKR)", "Status");
        System.out.println("--------------------------------------------------------------------");
    }

    public void display() {
        display(false);
    }

    public void display(boolean onlyAvailable) {
        if (itemCount == 0) {
            System.out.println("The menu is empty.");
            return;
        }

        printHeader();
        boolean shown = false;
        for (int i = 0; i < itemCount; i++) {
            if (!onlyAvailable || foodItems[i].isAvailable()) {
                foodItems[i].display();
                shown = true;
            }
        }
        if (!shown) {
            System.out.println("No available items.");
        }
    }

    public int search(String keyword) {
        int matches = 0;
        System.out.println("\nSearch results for \"" + keyword + "\":");
        printHeader();

        for (int i = 0; i < itemCount; i++) {
            boolean idMatch = String.valueOf(foodItems[i].getItemID()).equals(keyword);
            if (idMatch
                    || InputHelper.containsIgnoreCase(foodItems[i].getItemName(), keyword)
                    || InputHelper.containsIgnoreCase(foodItems[i].getCategory(), keyword)) {
                foodItems[i].display();
                matches++;
            }
        }

        if (matches == 0) {
            System.out.println("Item not found.");
        }
        return matches;
    }

    public void sortByPrice(boolean ascending) {
        for (int i = 0; i < itemCount - 1; i++) {
            for (int j = 0; j < itemCount - i - 1; j++) {
                boolean shouldSwap = ascending
                        ? foodItems[j].getPrice() > foodItems[j + 1].getPrice()
                        : foodItems[j].getPrice() < foodItems[j + 1].getPrice();
                if (shouldSwap) {
                    FoodItem temp = foodItems[j];
                    foodItems[j] = foodItems[j + 1];
                    foodItems[j + 1] = temp;
                }
            }
        }
    }

    public FoodItem[] copyItems() {
        FoodItem[] copy = new FoodItem[itemCount];
        for (int i = 0; i < itemCount; i++) {
            copy[i] = new FoodItem(foodItems[i]);
        }
        return copy;
    }

    public void restoreItems(FoodItem[] source) {
        itemCount = source.length;
        for (int i = 0; i < MAX_MENU_ITEMS; i++) {
            foodItems[i] = i < itemCount ? new FoodItem(source[i]) : null;
        }
    }
}
