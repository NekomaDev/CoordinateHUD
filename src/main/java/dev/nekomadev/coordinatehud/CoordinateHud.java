package dev.nekomadev.coordinatehud;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class CoordinateHud implements ClientModInitializer {
    private static final int TEXT = 0xffeef3ff;
    private static final int MUTED = 0xffaebdd5;
    private static final int ACCENT = 0xff78d9ff;
    private boolean visible;

    @Override
    public void onInitializeClient() {
        var toggle = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.coordinate_hud.toggle", 'H', KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.consumeClick()) {
                if (client.player != null) visible = !visible;
            }
        });
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("coordinate_hud", "panel"), (graphics, delta) -> render(graphics));
    }

    private void render(GuiGraphicsExtractor graphics) {
        var client = Minecraft.getInstance();
        if (!visible || client.player == null || client.level == null) return;

        var level = client.level;
        var player = client.player;
        BlockPos position = player.blockPosition();
        var biome = level.getBiome(position);
        Identifier biomeId = biome.unwrapKey().map(key -> key.identifier())
                .orElse(Identifier.fromNamespaceAndPath("minecraft", "unknown"));
        String path = biomeId.getPath();
        int biomeColor = switch (path) {
            case "cherry_grove" -> 0xffa9c7;
            case "desert", "beach", "badlands", "eroded_badlands" -> 0xf1c783;
            case "nether_wastes", "crimson_forest" -> 0xf58a7b;
            case "warped_forest" -> 0x55d9cb;
            default -> path.contains("ocean") || path.contains("river") ? biome.value().getWaterColor()
                    : path.contains("snow") || path.contains("frozen") || path.contains("ice") ? 0xbce5fa
                    : biome.value().getGrassColor(position.getX(), position.getZ());
        };
        var lines = new ArrayList<Component>();
        var exactPosition = player.position();
        lines.add(Component.literal(String.format(Locale.ROOT, "XYZ    %.2f / %.2f / %.2f",
                exactPosition.x(), exactPosition.y(), exactPosition.z())).withColor(TEXT));
        String biomeName = "biome." + biomeId.getNamespace() + "." + path.replace('/', '.');
        lines.add(Component.literal("Biome    ").withColor(MUTED)
                .append(Component.translatableWithFallback(biomeName, path.replace('_', ' ')).withColor(biomeColor)));

        if (client.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            BlockPos target = hit.getBlockPos();
            var state = level.getBlockState(target);
            if (!state.isAir()) {
                lines.add(Component.empty().append(state.getBlock().getName()).withColor(ACCENT));
                lines.add(Component.literal(BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString()).withColor(MUTED));
                lines.add(Component.literal("Block    " + target.getX() + " / " + target.getY() + " / " + target.getZ()).withColor(TEXT));
                float hardness = state.getDestroySpeed(level, target);
                lines.add(Component.literal("Hardness    " + (hardness < 0 ? "Unbreakable" : hardness)).withColor(MUTED));
                String properties = state.getValues()
                        .map(entry -> entry.property().getName() + ": " + entry.value())
                        .collect(Collectors.joining("   "));
                if (!properties.isEmpty()) lines.add(Component.literal(properties).withColor(MUTED));
            }
        }
        draw(graphics, client, lines);
    }

    private void draw(GuiGraphicsExtractor graphics, Minecraft client, List<Component> lines) {
        int width = Math.min(graphics.guiWidth() - 34,
                lines.stream().mapToInt(client.font::width).max().orElse(0));
        if (width <= 0) return;
        var wrapped = lines.stream().flatMap(line -> client.font.split(line, width).stream()).toList();
        graphics.fill(8, 8, 26 + width, 22 + wrapped.size() * 12, 0xd9101828);
        graphics.fill(8, 8, 10, 22 + wrapped.size() * 12, ACCENT);
        for (int i = 0; i < wrapped.size(); i++) {
            graphics.text(client.font, wrapped.get(i), 17, 15 + i * 12, TEXT, false);
        }
    }
}
