package net.mxb683.item_categorization.client;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;

import java.io.FileWriter;
import java.io.IOException;

public class ItemCategorizationClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        AutoConfig.register(ModConfig.class, GsonConfigSerializer::new);
        ItemTooltipCallback.EVENT.register((stack, _, _, lines) -> {
            ModConfig cfg = AutoConfig.getConfigHolder(ModConfig.class).getConfig();
            if (!cfg.enabled) return;
            String categoryName = cfg.asMap().get(stack.getItem().toString());
            String colorName = cfg.colorMap().get(categoryName);
            if (colorName == null) colorName = "white";
            DyeColor dyeColor = DyeColor.byName(colorName, DyeColor.WHITE);
            if (dyeColor == DyeColor.BLACK) dyeColor = DyeColor.GRAY;
            Component categoryLine = Component.literal(Component.translatable("tooltip.item_categorization.category").getString() + categoryName).withColor(dyeColor.getTextColor());
            lines.add(categoryLine);

            // Used to generate a helper file for creating presets
//            try {
//                FileWriter fw = new FileWriter("config/color_based_preset_helper_file.txt");
//                for (Item i : BuiltInRegistries.ITEM) {
//                    fw.write("                new Assignment(\"" + i + "\", \"\"),\n");
//                    fw.flush();
//                }
//            } catch (IOException e) {
//                throw new RuntimeException(e);
//            }
        });
    }
}
