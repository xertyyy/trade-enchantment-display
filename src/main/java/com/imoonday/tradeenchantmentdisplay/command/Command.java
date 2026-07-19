package com.imoonday.tradeenchantmentdisplay.command;

import com.mojang.logging.LogUtils;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;

public interface Command extends Runnable {

    Logger LOGGER = LogUtils.getLogger();

    String getName();

    // 26.2: Gui#setOverlayMessage was removed – route feedback through the client command source.
    default int execute(FabricClientCommandSource source) {
        try {
            run();
            source.sendFeedback(Component.translatable("commands.tradeenchantmentdisplay.run.success").withStyle(ChatFormatting.GREEN));
            return 1;
        } catch (Exception e) {
            source.sendError(Component.translatable("commands.tradeenchantmentdisplay.run.fail").withStyle(ChatFormatting.RED));
            LOGGER.error("Error executing command: {}", e.getMessage());
            return 0;
        }
    }
}
