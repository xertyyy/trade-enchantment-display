package com.imoonday.tradeenchantmentdisplay.mixin;

import com.imoonday.tradeenchantmentdisplay.TradeEnchantmentDisplay;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * NOTE (26.2 port): The original class also had two {@code @Redirect}s into
 * {@code performUseItemOn} that used {@code ItemInteractionResult} (removed in 26.2 – merged
 * into {@code InteractionResult}) and the now-renamed {@code useItemOn}. That "tradable block"
 * detection (e.g. Easy Villagers trader block) is re-added in a later step together with
 * {@link com.imoonday.tradeenchantmentdisplay.util.TradableBlockManager}. The villager-interaction
 * detection below is the core path and is ported to the new {@code interact} signature.
 */
@Mixin(MultiPlayerGameMode.class)
public class MultiPlayerGameModeMixin {

    // 26.2: interact(Player, Entity, EntityHitResult, InteractionHand) -> InteractionResult
    // This is only invoked for a genuine player-initiated interaction (the mod's own background
    // offer prefetch sends its ServerboundInteractPacket directly via the connection, bypassing
    // this method entirely). So any real click here should mark the trade as player-initiated,
    // regardless of whether the prefetch cache already has offers for this villager - otherwise
    // the very first click (before the background prefetch round-trip completes) gets its
    // handleOpenScreen/handleMerchantOffers cancelled by the other mixins, and the player has to
    // click again once the cache is warm.
    @Inject(method = "interact", at = @At("HEAD"))
    private void interact(Player player, Entity target, EntityHitResult hitResult, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (target instanceof Merchant) {
            TradeEnchantmentDisplay.setTrading(true);
        }
    }
}
