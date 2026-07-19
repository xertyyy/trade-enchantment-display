package com.imoonday.tradeenchantmentdisplay.fabric;

import com.imoonday.tradeenchantmentdisplay.TradeEnchantmentDisplay;
import com.imoonday.tradeenchantmentdisplay.command.Command;
import com.imoonday.tradeenchantmentdisplay.command.ModCommands;
import com.imoonday.tradeenchantmentdisplay.keybinding.ModKeys;
import com.imoonday.tradeenchantmentdisplay.util.MerchantOfferHandler;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;

import java.util.List;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

public final class TradeEnchantmentDisplayFabric implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        TradeEnchantmentDisplay.init();
        registerKeys();
        // NOTE (26.2 port): HudRenderCallback was removed from Fabric API 26.x (replaced by the
        // layered HudElementRegistry). The HUD overlay of merchant offers is re-added in the
        // rendering step; the data path (MerchantOfferHandler ticks) stays active below.
        ClientTickEvents.END_LEVEL_TICK.register(world -> {
            MerchantOfferHandler.clientWorldTick();
        });
        ClientTickEvents.END_CLIENT_TICK.register(MerchantOfferHandler::clientTick);
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            MerchantOfferHandler.onJoined();
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            MerchantOfferHandler.onDisconnected();
        });
        ClientEntityEvents.ENTITY_UNLOAD.register((entity, client) -> {
            MerchantOfferHandler.onEntityRemoved(entity);
        });
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            LiteralArgumentBuilder<FabricClientCommandSource> builder = literal(ModCommands.ROOT);
            for (Command command : ModCommands.getCommands()) {
                builder.then(literal(command.getName()).executes(context -> command.execute(context.getSource())));
            }
            dispatcher.register(builder);
        });
    }

    private static void registerKeys() {
        List<ModKeys.KeyBinding> keys = ModKeys.getKeys();
        for (ModKeys.KeyBinding key : keys) {
            KeyMappingHelper.registerKeyMapping(key.keyMapping());
        }
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            for (ModKeys.KeyBinding key : keys) {
                while (key.keyMapping().consumeClick()) {
                    key.run(client);
                }
            }
        });
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            // 26.2: AfterKeyPress now receives a single KeyEvent (key/scancode/modifiers bundled).
            ScreenKeyboardEvents.afterKeyPress(screen).register((screen1, keyEvent) -> {
                for (ModKeys.KeyBinding keyBinding : keys) {
                    if (keyBinding.keyMapping().matches(keyEvent)) {
                        keyBinding.runOnScreen(screen1);
                    }
                }
            });
        });
    }
}
