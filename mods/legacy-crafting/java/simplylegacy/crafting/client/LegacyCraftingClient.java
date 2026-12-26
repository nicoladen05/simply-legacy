package simplylegacy.crafting.client;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import simplylegacy.crafting.Payloads;
import wily.factoryapi.base.StackIngredient;
import wily.factoryapi.base.network.CommonNetwork;
import wily.factoryapi.base.network.CommonRecipeManager;
import wily.legacy.Legacy4JClient;
import wily.legacy.client.LegacyOptions;
import wily.legacy.client.screen.LegacyCraftingScreen;
import wily.legacy.inventory.LegacyCraftingMenu;
import wily.legacy.network.ServerMenuCraftPayload;
import wily.legacy.network.ServerOpenClientMenuPayload;

public class LegacyCraftingClient implements ClientModInitializer {
    private static boolean announced;

    @Override
    public void onInitializeClient() {
        if (!FabricLoader.getInstance().isModLoaded("legacy")) {
            return;
        }
        ClientPlayNetworking.registerGlobalReceiver(Payloads.Recipes.TYPE, (payload, context) -> {
            Map<Identifier, RecipeHolder<?>> recipes = payload.recipes().stream()
                .collect(Collectors.toMap(holder -> holder.id().identifier(), Function.identity()));
            new CommonRecipeManager.ClientPayload(Map.of(RecipeType.CRAFTING, recipes)).applyClient();
        });
        ClientPlayNetworking.registerGlobalReceiver(Payloads.OpenScreen.TYPE, (payload, context) -> open(context.client(), context.player(), payload));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> announced = false);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean wanted = client.player != null && isActive();
            if (wanted != announced && client.player != null && ClientPlayNetworking.canSend(Payloads.Preference.TYPE)) {
                ClientPlayNetworking.send(new Payloads.Preference(wanted));
                announced = wanted;
            }
        });
    }

    /** Whether the server has this mod but not Legacy4J, and the player wants console crafting. */
    public static boolean isActive() {
        return Minecraft.getInstance().getConnection() != null && !Legacy4JClient.hasModOnServer()
            && !LegacyOptions.hasClassicCrafting() && !LegacyOptions.forceMixedCrafting.get()
            && ClientPlayNetworking.canSend(Payloads.Craft.TYPE);
    }

    private static void open(Minecraft client, LocalPlayer player, Payloads.OpenScreen payload) {
        LegacyCraftingMenu menu = payload.small()
            ? LegacyCraftingMenu.playerCraftingMenu(payload.containerId(), player.getInventory())
            : LegacyCraftingMenu.craftingMenu(payload.containerId(), player.getInventory());
        player.containerMenu = menu;
        client.gui.setScreen(payload.small()
            ? LegacyCraftingScreen.playerCraftingScreen(menu, player.getInventory(), LegacyCraftingMenu.CRAFTING_TITLE)
            : LegacyCraftingScreen.craftingScreen(menu, player.getInventory(), LegacyCraftingMenu.CRAFTING_TITLE));
    }

    /** Sends Legacy4J's crafting requests over our own channel. Returns false for everything else. */
    public static boolean send(CommonNetwork.Payload payload) {
        if (!(payload instanceof ServerMenuCraftPayload || payload instanceof ServerOpenClientMenuPayload) || !isActive()) {
            return false;
        }
        if (payload instanceof ServerMenuCraftPayload craft) {
            List<Optional<Payloads.SlotChoice>> grid = craft.customIngredients().stream()
                .map(slot -> slot.map(LegacyCraftingClient::choice)).toList();
            int containerId = Minecraft.getInstance().player.containerMenu.containerId;
            ClientPlayNetworking.send(new Payloads.Craft(containerId, craft.craftId(), grid, craft.max()));
        } else {
            ClientPlayNetworking.send(new Payloads.OpenPlayerCrafting());
        }
        return true;
    }

    private static Payloads.SlotChoice choice(Ingredient ingredient) {
        if (ingredient instanceof StackIngredient exact) {
            return new Payloads.SlotChoice(exact.isStrict(), Arrays.stream(exact.getStacks()).map(stack -> stack.copyWithCount(1)).toList());
        }
        return new Payloads.SlotChoice(false, ingredient.items().map(ItemStack::new).toList());
    }
}
