package com.imoonday.tradeenchantmentdisplay.renderer;

import com.imoonday.tradeenchantmentdisplay.config.ModConfig;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.joml.Matrix3x2fStack;

import java.util.List;

/**
 * 26.2 port: the enchantment-name overlay in the villager/merchant trade screen.
 *
 * Rendering was migrated from the removed {@code GuiGraphics} + 3D {@code PoseStack} API to the
 * new deferred {@link GuiGraphicsExtractor} (drawing via {@code text}/{@code centeredText}/{@code fill})
 * with a 2D {@link Matrix3x2fStack} for scaling. The HUD and in-world nametag surfaces remain
 * disabled for now.
 */
public class EnchantmentRenderer {

    public static final String FULL_NAME = "$full_name";
    public static final String NAME = "$name";
    public static final String LEVEL = "$level";
    public static final String INDEX = "$index";
    public static final String SIZE = "$size";
    public static final String TOTAL = "$total";
    private static ModConfig config;

    public static void renderInScreen(GuiGraphicsExtractor gg, Font font, ItemStack stack, int price, int leftX, int topY, int drawTick) {
        if (!initializeConfigAndCheck()) return;
        ModConfig.Screen settings = config.screen;
        if (!settings.enabled) return;
        if (shouldPass(stack, settings.onlyEnchantedBooks)) return;
        List<Object2IntMap.Entry<Holder<Enchantment>>> entries = EnchantmentHelper.getEnchantmentsForCrafting(stack).entrySet().stream().toList();
        if (entries.isEmpty()) return;
        if (settings.duration < 0) {
            settings.duration = 0;
            ModConfig.save();
        }
        Component text = generateText(entries, price, drawTick);
        Matrix3x2fStack pose = gg.pose();
        pose.pushMatrix();
        float scale = settings.fontScale / 100.0f;
        if (scale != 1.0f) {
            pose.scale(scale, scale);
        }
        int x = (int) ((leftX + settings.offsetX) / scale);
        int y = (int) ((topY + settings.offsetY) / scale);
        drawTextWithBackground(gg, font, text, x, y, settings);
        pose.popMatrix();
    }

    private static void drawTextWithBackground(GuiGraphicsExtractor gg, Font font, Component text, int x, int y, ModConfig.Screen settings) {
        TextColor textColor = text.getStyle().getColor();
        int color = withAlpha(textColor != null ? textColor.getValue() : settings.fontColor);
        if (settings.xAxisCentered) {
            if (settings.bgColor != 0) {
                gg.fill(x - font.width(text) / 2 - 2, y - 2, x + font.width(text) / 2 + 2, y + font.lineHeight + 1, settings.bgColor);
            }
            gg.centeredText(font, text, x, y, color);
        } else {
            if (settings.bgColor != 0) {
                gg.fill(x - 2, y - 2, x + font.width(text) + 2, y + font.lineHeight + 1, settings.bgColor);
            }
            gg.text(font, text, x, y, color);
        }
    }

    /** 26.2 text() treats a zero alpha byte as fully transparent; force opaque like the old drawString did. */
    private static int withAlpha(int color) {
        return (color & 0xFF000000) == 0 ? 0xFF000000 | color : color;
    }

    private static Component generateText(List<Object2IntMap.Entry<Holder<Enchantment>>> entries, int price, int drawTick) {
        int size = entries.size();
        ModConfig.Screen settings = config.screen;
        int index = settings.duration == 0 ? 0 : drawTick / settings.duration % size;
        Holder<Enchantment> holder = entries.get(index).getKey();
        Enchantment enchantment = holder.value();
        int level = entries.get(index).getIntValue();
        String fullName = Enchantment.getFullname(holder, level).getString();
        String name = enchantment.description().getString();
        String levelText = "";
        int maxLevel = enchantment.getMaxLevel();
        if (level != 1 || maxLevel != 1) {
            levelText = I18n.get("enchantment.level." + level);
        }
        MutableComponent text;
        if (size > 1) {
            text = Component.literal(settings.pluralFormat.replace(FULL_NAME, fullName).replace(NAME, name).replace(LEVEL, levelText).replace(INDEX, String.valueOf(index + 1)).replace(TOTAL, String.valueOf(size)).replace(SIZE, String.valueOf(size)));
        } else {
            text = Component.literal(settings.singularFormat.replace(FULL_NAME, fullName).replace(NAME, name).replace(LEVEL, levelText));
        }
        // Coloring for the shown enchantment:
        //  - below max level      -> plain white (settings.fontColor)
        //  - at max level         -> price-based color (blue/green/yellow/red) if enabled,
        //                            otherwise the legacy single max-level accent color.
        ModConfig.MaxLevelPriceColor priceColor = settings.maxLevelPriceColor;
        ModConfig.FontColorForMaxLevel accentColor = settings.fontColorForMaxLevel;
        if (priceColor.shouldColor(level, maxLevel)) {
            text = priceColor.format(text, price);
        } else if (accentColor.shouldFormat(level, maxLevel)) {
            text = accentColor.format(text);
        } else {
            text = text.withStyle(text.getStyle().withColor(settings.fontColor));
        }
        return text;
    }

    public static boolean shouldPass(ItemStack stack, boolean onlyEnchantedBooks) {
        return !stack.is(Items.ENCHANTED_BOOK) && (onlyEnchantedBooks || !stack.isEnchanted());
    }

    private static boolean initializeConfigAndCheck() {
        if (config == null) {
            config = ModConfig.get();
        }
        return config != null;
    }
}
