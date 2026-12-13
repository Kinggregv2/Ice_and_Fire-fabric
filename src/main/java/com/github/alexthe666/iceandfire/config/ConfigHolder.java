package com.github.alexthe666.iceandfire.config;

import com.github.alexthe666.iceandfire.IafConfig;
import com.github.alexthe666.iceandfire.compat.forge.ForgeConfigSpec;
import net.fabricmc.loader.api.FabricLoader;
import org.apache.commons.lang3.tuple.Pair;

public final class ConfigHolder {

    public static final ForgeConfigSpec CLIENT_SPEC;
    public static final ForgeConfigSpec SERVER_SPEC;
    public static final ClientConfig CLIENT;
    public static final ServerConfig SERVER;

    static {
        {
            final Pair<ClientConfig, ForgeConfigSpec> specPair = new ForgeConfigSpec.Builder().configure(ClientConfig::new);
            CLIENT = specPair.getLeft();
            CLIENT_SPEC = specPair.getRight();
        }
        {
            final Pair<ServerConfig, ForgeConfigSpec> specPair = new ForgeConfigSpec.Builder().configure(ServerConfig::new);
            SERVER = specPair.getLeft();
            SERVER_SPEC = specPair.getRight();
        }
    }

    /** Loads both files (same names as on Forge) and bakes the values into {@link IafConfig}. */
    public static void load() {
        CLIENT_SPEC.load(FabricLoader.getInstance().getConfigDir().resolve("iceandfire-client.toml"));
        SERVER_SPEC.load(FabricLoader.getInstance().getConfigDir().resolve("iceandfire-common.toml"));
        IafConfig.bakeClient();
        BiomeConfig.init();
        IafConfig.bakeServer();
    }
}
