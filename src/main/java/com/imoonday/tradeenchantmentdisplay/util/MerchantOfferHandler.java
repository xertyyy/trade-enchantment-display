package com.imoonday.tradeenchantmentdisplay.util;

import com.imoonday.tradeenchantmentdisplay.TradeEnchantmentDisplay;
import com.imoonday.tradeenchantmentdisplay.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class MerchantOfferHandler {

    public static final int MAX_WAITING_TIME = 10;
    private static int waitingTime = 0;

    public static <T extends Entity & Merchant> void clientWorldTick() {
        updateWaitingTime();
        if (!MerchantOfferUtils.shouldRequestingOffers()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui.screen() != null) return; // 26.2: current screen moved to Gui#screen()
        T merchant = getValidMerchant(mc);
        MerchantOfferInfo info = MerchantOfferInfo.getInstance();
        if (merchant != null && !isWaiting()) {
            if (info.hasId(merchant.getId())) return;
            info.clearOffers();
            info.setId(merchant.getId());
            sendRequest(merchant);
        } else if (!TradeEnchantmentDisplay.isTrading()) {
            info.clearId();
        }
    }

    public static boolean isWaiting() {
        return waitingTime > 0;
    }

    public static void startWaiting() {
        startWaiting(MAX_WAITING_TIME);
    }

    public static void startWaiting(int time) {
        waitingTime = time;
    }

    public static void updateWaitingTime() {
        if (waitingTime > 0) {
            waitingTime--;
        }
    }

    @SuppressWarnings("unchecked")
    public static <T extends Entity & Merchant> T getValidMerchant(Minecraft mc) {
        if (mc == null) return null;
        LocalPlayer player = mc.player;
        if (player == null) return null;
        if (TradeEnchantmentDisplay.isTrading()) return null;
        HitResult hitResult = mc.hitResult;
        if (!(hitResult instanceof EntityHitResult entityHitResult) || entityHitResult.getType() == EntityHitResult.Type.MISS) {
            return null;
        }
        Entity entity = entityHitResult.getEntity();
        if (!(entity instanceof Merchant merchant)) return null;
        if (entity instanceof Villager villager) {
            var profession = villager.getVillagerData().profession();
            if (profession.is(VillagerProfession.NONE) || profession.is(VillagerProfession.NITWIT)) {
                return null;
            }
            ItemStack stack = player.getMainHandItem();
            if (MerchantOfferUtils.checkInteractableWithVillager(stack)) {
                startWaiting();
                return null;
            }
        }
        return (T) merchant;
    }

    public static boolean sendRequest(Entity merchant) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection != null) {
            // 26.2: the old static ServerboundInteractPacket.createInteractionPacket(...) is gone.
            // The packet is now a flat record (entityId, hand, location, usingSecondaryAction).
            // TODO(rendering/behaviour step): verify at runtime that Vec3.ZERO is accepted for a
            // plain right-click interaction and correctly triggers the merchant to send its offers.
            boolean secondary = Minecraft.getInstance().player.isShiftKeyDown();
            connection.send(new ServerboundInteractPacket(merchant.getId(), InteractionHand.MAIN_HAND, Vec3.ZERO, secondary));
            return true;
        }
        return false;
    }

    public static void clientTick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player != null && mc.level != null) {
            ModConfig.Generic generic = ModConfig.getGeneric();
            boolean tryInteract = generic.alwaysAttemptToGetNearbyOffers && MerchantOfferUtils.shouldRequestingOffers();
            if (tryInteract) {
                MerchantOfferCache cache = MerchantOfferCache.getInstance();
                List<Entity> entities = mc.level.getEntities(player, player.getBoundingBox().inflate(player.entityInteractionRange()));
                entities.sort(Comparator.comparingDouble(e -> e.distanceTo(player)));
                int cooldown = generic.requestFrequency;
                for (Entity entity : entities) {
                    if (!cache.contains(entity.getUUID()) && MerchantOfferUtils.isValidMerchant(entity) && !MerchantOfferCache.isRequested(entity) && MerchantOfferUtils.tryRequest(entity)) {
                        MerchantOfferCache.markRequested(entity);
                        startWaiting(cooldown);
                        break;
                    }
                }
            }
        }
    }

    public static void onEntityRemoved(Entity entity) {
        if (!(entity instanceof Merchant)) return;
        if (entity.isAlive()) return;
        MerchantOfferCache cache = MerchantOfferCache.getInstance();
        UUID uuid = entity.getUUID();
        cache.removeIfExist(uuid);
    }

    public static void onJoined() {
        MerchantOfferCache.getInstance().load();
    }

    public static void onDisconnected() {
        MerchantOfferCache.getInstance().save();
        MerchantOfferCache.getInstance().clear();
        MerchantOfferCache.clearRequestedIds();
    }
}
