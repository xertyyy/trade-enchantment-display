package com.imoonday.tradeenchantmentdisplay.mixin;

import com.imoonday.tradeenchantmentdisplay.renderer.EnchantmentRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 26.2 port: draws the enchantment name of each visible trade's result item directly in the trade
 * list (no hover required). The old {@code @Inject} used the removed GuiGraphics render() with a
 * fragile LocalCapture of vanilla locals. In 26.2 the screen draws via the deferred
 * {@code extractContents(GuiGraphicsExtractor, ...)} pipeline, so we inject at its TAIL and
 * replicate the vanilla trade-list layout exactly (verified against MerchantScreen bytecode):
 * result slot at (leftPos+40, n), rows 20px apart, first visible row n = topPos+19, only rows
 * scrollOff..scrollOff+7 visible. The offer list is refreshed by vanilla every reroll, so the text
 * updates automatically.
 */
@Mixin(MerchantScreen.class)
public abstract class MerchantScreenMixin extends AbstractContainerScreen<MerchantMenu> {

    @Unique
    private int drawTick;

    @Shadow
    private int scrollOff;

    private MerchantScreenMixin(MerchantMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Inject(method = "extractContents", at = @At("TAIL"))
    private void tradeenchantmentdisplay$renderEnchantNames(GuiGraphicsExtractor gg, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        MerchantOffers offers = this.menu.getOffers();
        if (offers.isEmpty()) return;
        boolean scroll = offers.size() > 7; // MerchantScreen#canScroll(size) == size > 7
        int k = this.topPos + 16 + 1;
        int index = 0;
        for (MerchantOffer offer : offers) {
            if (scroll && (index < scrollOff || index >= 7 + scrollOff)) {
                index++;
                continue;
            }
            int n = k + 2;
            int price = offer.getCostA().getCount(); // emerald cost of this trade
            EnchantmentRenderer.renderInScreen(gg, this.font, offer.getResult(), price, this.leftPos, n, drawTick);
            k += 20;
            index++;
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        drawTick++;
    }
}
