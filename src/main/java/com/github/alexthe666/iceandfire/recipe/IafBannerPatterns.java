package com.github.alexthe666.iceandfire.recipe;

import com.github.alexthe666.iceandfire.IceAndFire;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.entity.BannerPattern;

/**
 * Port: banner patterns are a data pack registry since 1.20.5 and cannot be registered from code. The patterns are
 * defined in data/iceandfire/banner_pattern/<name>.json (asset iceandfire:<name> = textures/entity/banner|shield/<name>.png,
 * translation key block.minecraft.banner.<name>, as the 1.20.1 lang file expects). The fields are now registry keys;
 * resolve them with {@code registryAccess().lookupOrThrow(Registries.BANNER_PATTERN).getOrThrow(key)}.
 */
public class IafBannerPatterns {
    /** Port: kept so IceAndFire#onInitialize can still call BANNERS.register(); nothing to register in code. */
    public static final Registrar BANNERS = new Registrar();
    public static final ResourceKey<BannerPattern> PATTERN_FIRE = create("fire");
    public static final ResourceKey<BannerPattern> PATTERN_ICE = create("ice");
    public static final ResourceKey<BannerPattern> PATTERN_LIGHTNING = create("lightning");
    public static final ResourceKey<BannerPattern> PATTERN_FIRE_HEAD = create("fire_head");
    public static final ResourceKey<BannerPattern> PATTERN_ICE_HEAD = create("ice_head");
    public static final ResourceKey<BannerPattern> PATTERN_LIGHTNING_HEAD = create("lightning_head");
    public static final ResourceKey<BannerPattern> PATTERN_AMPHITHERE = create("amphithere");
    public static final ResourceKey<BannerPattern> PATTERN_BIRD = create("bird");
    public static final ResourceKey<BannerPattern> PATTERN_EYE = create("eye");
    public static final ResourceKey<BannerPattern> PATTERN_FAE = create("fae");
    public static final ResourceKey<BannerPattern> PATTERN_FEATHER = create("feather");
    public static final ResourceKey<BannerPattern> PATTERN_GORGON = create("gorgon");
    public static final ResourceKey<BannerPattern> PATTERN_HIPPOCAMPUS = create("hippocampus");
    public static final ResourceKey<BannerPattern> PATTERN_HIPPOGRYPH_HEAD = create("hippogryph_head");
    public static final ResourceKey<BannerPattern> PATTERN_MERMAID = create("mermaid");
    public static final ResourceKey<BannerPattern> PATTERN_SEA_SERPENT = create("sea_serpent");
    public static final ResourceKey<BannerPattern> PATTERN_TROLL = create("troll");
    public static final ResourceKey<BannerPattern> PATTERN_WEEZER = create("weezer");
    public static final ResourceKey<BannerPattern> PATTERN_DREAD = create("dread");

    private static ResourceKey<BannerPattern> create(String name) {
        return ResourceKey.create(Registries.BANNER_PATTERN, Identifier.fromNamespaceAndPath(IceAndFire.MODID, name));
    }

    public static final class Registrar {
        public void register() {
        }
    }
}
