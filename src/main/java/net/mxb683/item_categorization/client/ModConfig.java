package net.mxb683.item_categorization.client;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;
import net.mxb683.item_categorization.ItemCategorization;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Config(name = ItemCategorization.MOD_ID)
public class ModConfig implements ConfigData {
    public boolean enabled = true;
    public String presetName = "None";

    public List<String> categories = List.of("Overworld", "Nether", "End", "Misc");

    public List<Assignment> itemAssignments = new ArrayList<>();

    public List<CategoryColor> categoryColors = new ArrayList<>();

    public Map<String, String> asMap() {
        Map<String, String> m = new HashMap<>();
        for (Assignment a : itemAssignments) m.put(a.itemId, a.category);
        return m;
    }

    public Map<String, String> colorMap() {
        Map<String, String> m = new HashMap<>();
        for (CategoryColor c : categoryColors) m.put(c.category, c.color);
        return m;
    }

    public static class Assignment {
        public String itemId = "minecraft:stone";
        public String category = "Misc";

        public Assignment() {}
        public Assignment(String itemId, String category) {
            this.itemId = itemId;
            this.category = category;
        }
    }

    public static class CategoryColor {
        public String category = "Misc";
        public String color = "white";

        public CategoryColor() {}
        public CategoryColor(String category, String color) {
            this.category = category;
            this.color = color;
        }
    }
}
