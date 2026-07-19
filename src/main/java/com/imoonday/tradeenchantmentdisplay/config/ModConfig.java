package com.imoonday.tradeenchantmentdisplay.config;

import com.imoonday.tradeenchantmentdisplay.TradeEnchantmentDisplay;
import com.imoonday.tradeenchantmentdisplay.renderer.EnchantmentRenderer;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;
import me.shedaniel.autoconfig.serializer.PartitioningSerializer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

@Config(name = TradeEnchantmentDisplay.MOD_ID)
public class ModConfig extends PartitioningSerializer.GlobalData {

    @ConfigEntry.Category("screen")
    @ConfigEntry.Gui.TransitiveObject
    public Screen screen = new Screen();

    @ConfigEntry.Category("hud")
    @ConfigEntry.Gui.TransitiveObject
    public Hud hud = new Hud();

    @ConfigEntry.Category("merchant")
    @ConfigEntry.Gui.TransitiveObject
    public Merchant merchant = new Merchant();

    @ConfigEntry.Category("generic")
    @ConfigEntry.Gui.TransitiveObject
    public Generic generic = new Generic();

    @ConfigEntry.Category("cache")
    @ConfigEntry.Gui.TransitiveObject
    public Cache cache = new Cache();

    @Config(name = "screen")
    public static class Screen implements ConfigData {

        public boolean enabled = true;
        public boolean onlyEnchantedBooks = false;
        public int offsetX = 82;
        public int offsetY = 12;
        public boolean xAxisCentered = true;
        @ConfigEntry.BoundedDiscrete(min = 20, max = 200)
        public int fontScale = 85;
        @ConfigEntry.ColorPicker
        public int fontColor = 0xFFFFFF;
        @ConfigEntry.Gui.CollapsibleObject
        public FontColorForMaxLevel fontColorForMaxLevel = new FontColorForMaxLevel();
        @ConfigEntry.Gui.CollapsibleObject
        public MaxLevelPriceColor maxLevelPriceColor = new MaxLevelPriceColor();
        @ConfigEntry.ColorPicker(allowAlpha = true)
        public int bgColor = 0x00000000;
        @ConfigEntry.BoundedDiscrete(max = 20 * 5)
        @ConfigEntry.Gui.PrefixText
        public int duration = 20;
        public boolean displayOnTop = true;
        @ConfigEntry.Gui.PrefixText
        public String singularFormat = "$full_name";
        @ConfigEntry.Gui.PrefixText
        public String pluralFormat = "$full_name ($index/$total)";

        @Override
        public void validatePostLoad() throws ValidationException {
            if (duration < 0) {
                throw new ValidationException("Duration must be greater than or equal to 0");
            }
            if (pluralFormat.contains(EnchantmentRenderer.SIZE)) {
                pluralFormat = pluralFormat.replace(EnchantmentRenderer.SIZE, EnchantmentRenderer.TOTAL);
            }
        }
    }

    @Config(name = "hud")
    public static class Hud implements ConfigData {

        public boolean enabled = true;
        public boolean onlyEnchantedBooks = false;
        public boolean tipForNoEnchantment = true;
        public int offsetX = 10;
        public int offsetY = 10;
        @ConfigEntry.BoundedDiscrete(min = 20, max = 200)
        public int scale = 100;
        @ConfigEntry.ColorPicker
        public int fontColor = 0xFFFFFF;
        @ConfigEntry.Gui.CollapsibleObject
        public FontColorForMaxLevel fontColorForMaxLevel = new FontColorForMaxLevel();
        @ConfigEntry.ColorPicker(allowAlpha = true)
        public int dividerColor = 0x50FFFFFF;
        @ConfigEntry.ColorPicker(allowAlpha = true)
        public int bgColor = 0x50000000;
        @ConfigEntry.BoundedDiscrete(max = 20)
        public int paddingX = 5;
        @ConfigEntry.BoundedDiscrete(max = 20)
        public int paddingY = 5;
    }

    @Config(name = "merchant")
    public static class Merchant implements ConfigData {

        public boolean enabled = true;
        public double renderDistance = 64.0;
        @ConfigEntry.BoundedDiscrete(max = 20 * 5)
        @ConfigEntry.Gui.PrefixText
        public int duration = 40;
        public float offsetY = -0.5f;
        @ConfigEntry.ColorPicker
        public int nameColor = 0xFFAA00;
        @ConfigEntry.Gui.CollapsibleObject
        public FontColorForMaxLevel nameColorForMaxLevel = new FontColorForMaxLevel().withColor(0xFF5500);
        @ConfigEntry.ColorPicker
        public int priceColor = 0x55FF55;
        public List<String> enchantmentBlacklist = new ArrayList<>();

        @Override
        public void validatePostLoad() throws ValidationException {
            if (duration < 0) {
                throw new ValidationException("Duration must be greater than or equal to 0");
            }
        }
    }

    @Config(name = "generic")
    public static class Generic implements ConfigData {

        public boolean alwaysAttemptToGetNearbyOffers = true;
        public int requestFrequency = 5;
        public List<String> nonInteractableItems = new ArrayList<>(List.of(
                BuiltInRegistries.ITEM.getKey(Items.VILLAGER_SPAWN_EGG).toString(),
                BuiltInRegistries.ITEM.getKey(Items.NAME_TAG).toString()
        ));
        @ConfigEntry.Gui.Tooltip
        public List<String> tradableBlocks = new ArrayList<>(List.of(
                "easy_villagers:trader"
        ));
    }

    @Config(name = "cache")
    public static class Cache implements ConfigData {

        public boolean enabled = true;
        public String filePath = "trades.nbt";
        public boolean distinguishPortBetweenServers = false;
    }

    /**
     * Price-based coloring for MAX-LEVEL enchanted books: the enchantment name is tinted by how
     * good the emerald price is. Cheaper = better. Books below max level stay plain white.
     * Thresholds are inclusive upper bounds (emeralds); anything above the medium bound is "bad".
     * Vanilla librarian book prices span roughly 5–64 emeralds.
     */
    public static class MaxLevelPriceColor {

        public boolean enabled = true;
        @ConfigEntry.BoundedDiscrete(max = 64)
        @ConfigEntry.Gui.PrefixText
        public int cheapestMaxPrice = 12;
        @ConfigEntry.BoundedDiscrete(max = 64)
        public int goodMaxPrice = 24;
        @ConfigEntry.BoundedDiscrete(max = 64)
        public int mediumMaxPrice = 40;
        @ConfigEntry.ColorPicker
        public int cheapestColor = 0x5555FF; // blue  – "Günstiger geht's nicht"
        @ConfigEntry.ColorPicker
        public int goodColor = 0x55FF55;     // green – "Guter Preis"
        @ConfigEntry.ColorPicker
        public int mediumColor = 0xFFFF55;   // yellow – "Mittelguter Preis"
        @ConfigEntry.ColorPicker
        public int badColor = 0xFF5555;      // red   – "Schlechter Preis"
        public boolean bold = true;
        public boolean italic = false;
        // false by default so single-level max enchants (e.g. Mending, Infinity) are still price-colored
        public boolean ignoreSingleLevel = false;
        public boolean underline = false;

        public boolean shouldColor(int level, int maxLevel) {
            return enabled && level >= maxLevel && (!ignoreSingleLevel || maxLevel > 1 || level > 1);
        }

        public int colorForPrice(int price) {
            if (price <= cheapestMaxPrice) return cheapestColor;
            if (price <= goodMaxPrice) return goodColor;
            if (price <= mediumMaxPrice) return mediumColor;
            return badColor;
        }

        public MutableComponent format(MutableComponent component, int price) {
            return component.setStyle(component.getStyle().withColor(colorForPrice(price)).withBold(bold).withItalic(italic).withUnderlined(underline));
        }
    }

    public static class FontColorForMaxLevel {

        public boolean enabled = true;
        @ConfigEntry.ColorPicker
        public int color = 0xFFD700;
        public boolean bold = true;
        public boolean italic = false;
        public boolean underline = false;
        public boolean ignoreSingleLevel = true;

        public MutableComponent format(MutableComponent component) {
            return component.setStyle(component.getStyle().withColor(color).withBold(bold).withItalic(italic).withUnderlined(underline));
        }

        public boolean shouldFormat(int level, int maxLevel) {
            return enabled && level >= maxLevel && (!ignoreSingleLevel || maxLevel > 1 || level > 1);
        }

        public FontColorForMaxLevel withEnabled(boolean enabled) {
            this.enabled = enabled;
            return this;
        }

        public FontColorForMaxLevel withColor(int color) {
            this.color = color;
            return this;
        }

        public FontColorForMaxLevel withBold(boolean bold) {
            this.bold = bold;
            return this;
        }

        public FontColorForMaxLevel withItalic(boolean italic) {
            this.italic = italic;
            return this;
        }

        public FontColorForMaxLevel withUnderline(boolean underline) {
            this.underline = underline;
            return this;
        }

        public FontColorForMaxLevel withIgnoreSingleLevel(boolean ignoreSingleLevel) {
            this.ignoreSingleLevel = ignoreSingleLevel;
            return this;
        }
    }

    public static ModConfig get() {
        return AutoConfig.getConfigHolder(ModConfig.class).get();
    }

    public static Screen getScreen() {
        return get().screen;
    }

    public static Hud getHud() {
        return get().hud;
    }

    public static Merchant getMerchant() {
        return get().merchant;
    }

    public static Generic getGeneric() {
        return get().generic;
    }

    public static Cache getCache() {
        return get().cache;
    }

    public static void save() {
        AutoConfig.getConfigHolder(ModConfig.class).save();
    }
}
