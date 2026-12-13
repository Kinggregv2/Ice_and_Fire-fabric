package com.github.alexthe666.iceandfire.mixin.client;

import com.github.alexthe666.iceandfire.event.ClientEvents;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Port: Forge ScreenEvent.Opening (custom Ice and Fire main menu).
 */
@Mixin(Gui.class)
public abstract class GuiSetScreenMixin {
    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    private Screen iceandfire$onScreenOpening(Screen screen) {
        return ClientEvents.INSTANCE.onGuiOpened(screen);
    }
}
