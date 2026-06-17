package at.fvie.swingapp.util;

import at.fvie.swingapp.dao.ItemDAO;
import at.fvie.swingapp.entity.Item;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DataInitializer {
    private static final String[] CATEGORIES = {"Electronics", "Office", "Furniture", "Tools", "Decor"};
    private static final String[] NAMES = {"Widget", "Gadget", "Tool", "Item", "Object", "Part"};

    public static void initializeDataIfNeeded() {
        ItemDAO dao = new ItemDAO();
        try {
            if (dao.getCount() == 0) {
                List<Item> items = new ArrayList<>();
                Random random = new Random();
                for (int i = 0; i < 200; i++) {
                    String category = CATEGORIES[random.nextInt(CATEGORIES.length)];
                    String name = NAMES[random.nextInt(NAMES.length)] + " " + (i + 1);
                    double value = 10 + (random.nextDouble() * 490);
                    int quantity = 1 + random.nextInt(50);
                    items.add(new Item(null, name, category, value, quantity));
                }
                dao.saveItems(items);
                System.out.println("Database initialized with 200 records.");
            } else {
                System.out.println("Database already contains data. Skipping initialization.");
            }
        } catch (Exception e) {
            System.err.println("Error during data initialization check: " + e.getMessage());
            // Do not rethrow, just log. We want the app to start even if init fails (e.g. read-only DB)
        }
    }
}
