package simplylegacy.crafting;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import org.jspecify.annotations.Nullable;
import simplylegacy.crafting.mixin.ServerPlayerAccessor;

public class LegacyCrafting implements ModInitializer {
    private static final Set<UUID> ENABLED = new HashSet<>();

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.serverboundPlay().register(Payloads.Preference.TYPE, Payloads.Preference.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(Payloads.OpenPlayerCrafting.TYPE, Payloads.OpenPlayerCrafting.CODEC);
        PayloadTypeRegistry.serverboundPlay().registerLarge(Payloads.Craft.TYPE, Payloads.Craft.CODEC, 256 * 1024);
        PayloadTypeRegistry.clientboundPlay().register(Payloads.OpenScreen.TYPE, Payloads.OpenScreen.CODEC);
        PayloadTypeRegistry.clientboundPlay().registerLarge(Payloads.Recipes.TYPE, Payloads.Recipes.CODEC, Payloads.Recipes.MAX_SIZE);

        // Legacy4J does all of this itself, for example in singleplayer
        if (FabricLoader.getInstance().isModLoaded("legacy")) {
            return;
        }

        ServerPlayNetworking.registerGlobalReceiver(Payloads.Preference.TYPE, (payload, context) -> {
            if (!payload.enabled()) {
                ENABLED.remove(context.player().getUUID());
            } else if (ServerPlayNetworking.canSend(context.player(), Payloads.OpenScreen.TYPE) && ENABLED.add(context.player().getUUID())) {
                ServerPlayNetworking.send(context.player(), recipes(context.server()));
            }
        });
        ServerPlayNetworking.registerGlobalReceiver(Payloads.OpenPlayerCrafting.TYPE, (payload, context) -> {
            if (isEnabled(context.player()) && context.player().isAlive() && !context.player().isSpectator()) {
                open(context.player(), null);
            }
        });
        ServerPlayNetworking.registerGlobalReceiver(Payloads.Craft.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            if (player.containerMenu instanceof ConsoleCraftingMenu menu && menu.containerId == payload.containerId()
                && !player.isSpectator() && menu.stillValid(player)) {
                menu.craft(player, payload);
            }
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> ENABLED.remove(handler.getPlayer().getUUID()));
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resources, success) -> {
            Payloads.Recipes payload = recipes(server);
            server.getPlayerList().getPlayers().stream().filter(LegacyCrafting::isEnabled)
                .forEach(player -> ServerPlayNetworking.send(player, payload));
        });
    }

    public static boolean isEnabled(ServerPlayer player) {
        return ENABLED.contains(player.getUUID());
    }

    /** Opens the crafting table at the position, or the 2x2 grid without one. */
    public static void open(ServerPlayer player, @Nullable BlockPos table) {
        if (player.containerMenu != player.inventoryMenu) {
            player.closeContainer();
        }
        ServerPlayerAccessor accessor = (ServerPlayerAccessor) player;
        accessor.simplylegacy$nextContainerCounter();
        ConsoleCraftingMenu menu = new ConsoleCraftingMenu(accessor.simplylegacy$containerCounter(), player.getInventory(), table);
        // not a registered menu type: that would lock out players without this mod
        ServerPlayNetworking.send(player, new Payloads.OpenScreen(menu.containerId, table == null));
        accessor.simplylegacy$initMenu(menu);
        player.containerMenu = menu;
    }

    private static Payloads.Recipes recipes(MinecraftServer server) {
        // a client can't read recipe types of mods it may not have
        List<RecipeHolder<?>> recipes = server.getRecipeManager().getRecipes().stream()
            .filter(holder -> holder.value().getType() == RecipeType.CRAFTING)
            .filter(holder -> BuiltInRegistries.RECIPE_SERIALIZER.getKey(holder.value().getSerializer()).getNamespace().equals("minecraft"))
            .<RecipeHolder<?>>map(holder -> holder)
            .toList();
        return new Payloads.Recipes(recipes);
    }
}
