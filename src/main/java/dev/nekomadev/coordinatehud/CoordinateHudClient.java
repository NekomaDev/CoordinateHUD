package dev.nekomadev.coordinatehud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public final class CoordinateHudClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        var hud = new CoordinateHud();
        hud.registerKey();
        var version = FabricLoader.getInstance().getModContainer("minecraft")
                .orElseThrow().getMetadata().getVersion().getFriendlyString();
        if (version.equals("26.4")) {
            HudRegistration264.register(hud);
        } else {
            HudRegistration261.register(hud);
        }
    }
}
