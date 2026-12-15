package dev.nekomadev.coordinatehud;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.resources.Identifier;

final class HudRegistration261 {
    static void register(CoordinateHud hud) {
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("coordinate_hud", "panel"), (graphics, delta) -> hud.render(graphics));
    }
}
