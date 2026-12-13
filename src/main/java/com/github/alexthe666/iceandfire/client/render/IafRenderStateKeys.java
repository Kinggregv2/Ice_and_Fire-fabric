package com.github.alexthe666.iceandfire.client.render;

import com.github.alexthe666.iceandfire.IceAndFire;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.world.entity.Entity;

/**
 * Port: extra data stored in vanilla entity render states (see EntityRendererMixin).
 */
public final class IafRenderStateKeys {
    public static final RenderStateDataKey<Entity> ENTITY = RenderStateDataKey.create(() -> IceAndFire.MODID + ":entity");
    public static final RenderStateDataKey<Float> PARTIAL_TICK = RenderStateDataKey.create(() -> IceAndFire.MODID + ":partial_tick");

    private IafRenderStateKeys() {
    }
}
