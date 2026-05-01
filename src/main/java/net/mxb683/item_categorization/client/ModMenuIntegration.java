package net.mxb683.item_categorization.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.mxb683.item_categorization.preset.ColorBasedPreset;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

@Environment(EnvType.CLIENT)
public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> {
            ModConfig cfg = AutoConfig.getConfigHolder(ModConfig.class).getConfig();
            AtomicBoolean presetApplied = new AtomicBoolean(false);

            ConfigBuilder builder = ConfigBuilder.create()
                    .setParentScreen(parent)
                    .setTitle(Component.translatable("text.item_categorization.config.title"));

            ConfigEntryBuilder entryBuilder = builder.entryBuilder();

            // --- General category ---
            ConfigCategory general = builder.getOrCreateCategory(Component.translatable("text.item_categorization.config.category.general"));

            general.addEntry(entryBuilder.startBooleanToggle(Component.translatable("text.item_categorization.config.option.enabled"), cfg.enabled)
                    .setDefaultValue(true)
                    .setSaveConsumer(v -> cfg.enabled = v)
                    .build());


            general.addEntry(entryBuilder.startStrList(Component.translatable("text.item_categorization.config.option.categories"), cfg.categories)
                    .setDefaultValue(List.of("Overworld", "Nether", "End"))
                    .setSaveConsumer(v -> cfg.categories = new ArrayList<>(v))
                    .build());

            ConfigCategory colors = builder.getOrCreateCategory(Component.translatable("text.item_categorization.config.category.colors"));

            DyeColor[] order = {
                DyeColor.WHITE, DyeColor.LIGHT_GRAY, DyeColor.GRAY, DyeColor.BLACK,
                DyeColor.BROWN, DyeColor.RED, DyeColor.ORANGE, DyeColor.YELLOW,
                DyeColor.LIME, DyeColor.GREEN, DyeColor.CYAN, DyeColor.LIGHT_BLUE,
                DyeColor.BLUE, DyeColor.PURPLE, DyeColor.MAGENTA, DyeColor.PINK
            };

            Map<String, String> dyeToDisplay = new LinkedHashMap<>();
            Map<String, String> displayToDye = new LinkedHashMap<>();
            for (DyeColor c : order) {
                String display = Component.translatable("color.minecraft." + c.getName()).getString();
                dyeToDisplay.put(c.getName(), display);
                displayToDye.put(display, c.getName());
            }
            List<String> colorDisplayNames = new ArrayList<>(dyeToDisplay.values());
            String defaultColorDisplay = dyeToDisplay.get("white");

            List<String> allCategories = new ArrayList<>(cfg.categories);
            if (!allCategories.contains("Misc"))
                allCategories.add("Misc");

            for (String categoryName : allCategories) {
                String currentDye = cfg.colorMap().getOrDefault(categoryName, "white");
                String currentDisplay = dyeToDisplay.getOrDefault(currentDye, defaultColorDisplay);
                colors.addEntry(entryBuilder.startStringDropdownMenu(Component.literal(categoryName), currentDisplay)
                        .setSelections(colorDisplayNames)
                        .setSuggestionMode(false)
                        .setDefaultValue(defaultColorDisplay)
                        .setSaveConsumer(v -> {
                            cfg.categoryColors.removeIf(c -> c.category.equals(categoryName));
                            cfg.categoryColors.add(new ModConfig.CategoryColor(categoryName, displayToDye.getOrDefault(v, "white")));
                        })
                        .build());
            }

            // --- Assignments category ---
            ConfigCategory cat = builder.getOrCreateCategory(Component.translatable("text.item_categorization.config.category.assignments"));
            List<String> categoryChoices = new ArrayList<>(cfg.categories);
            if (!categoryChoices.contains("Misc")) {
                categoryChoices.add("Misc");
            }

            for (Item id : BuiltInRegistries.ITEM) {
                String key = id.toString();
                String current = cfg.asMap().getOrDefault(key, "Misc");
                Component label = Component.translatable(id.getDescriptionId());

                cat.addEntry(entryBuilder.startStringDropdownMenu(label, current)
                        .setSelections(categoryChoices)
                        .setDefaultValue("Misc")
                        .setSuggestionMode(false)
                        .setSaveConsumer(value -> {
                            if (presetApplied.get()) {
                                return;
                            }
                            if (value.isEmpty()) value = "Misc";
                            cfg.itemAssignments.removeIf(a -> a.itemId.equals(key));
                            cfg.itemAssignments.add(new ModConfig.Assignment(key, value));
                        })
                        .build());
            }

            general.addEntry(entryBuilder.startStringDropdownMenu(Component.translatable("text.item_categorization.config.option.preset"), cfg.presetName)
                    .setSelections(List.of("None", "By Color"))
                    .setSuggestionMode(false)
                    .setDefaultValue("None")
                    .setSaveConsumer(v -> {
                        cfg.presetName = v;
                        presetApplied.set(!"None".equals(v));
                        cfg.categories.clear();
                        cfg.categoryColors.clear();
                        cfg.itemAssignments.clear();
                        switch (v) {
                            case "By Color":
                                ColorBasedPreset cbp = new ColorBasedPreset();
                                cfg.categories.addAll(cbp.categories);
                                cfg.categoryColors.addAll(cbp.categoryColors);
                                cfg.itemAssignments.addAll(cbp.itemAssignments);
                                break;
                            default:
                        }
                    })
                    .build());
            builder.setSavingRunnable(() -> AutoConfig.getConfigHolder(ModConfig.class).save());
            return builder.build();
        };
    }
}
