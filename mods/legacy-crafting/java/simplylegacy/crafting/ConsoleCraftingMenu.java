package simplylegacy.crafting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gamerules.GameRules;
import org.jspecify.annotations.Nullable;

/** Server side of Legacy4J's crafting screen. The slots must stay in the order of its LegacyCraftingMenu. */
public class ConsoleCraftingMenu extends AbstractContainerMenu {
    private static final int MAX_CRAFTS = 2304;
    @Nullable
    private final BlockPos table;
    private final ContainerLevelAccess access;
    private final int size;

    public ConsoleCraftingMenu(int containerId, Inventory inventory, @Nullable BlockPos table) {
        super(null, containerId);
        this.table = table;
        this.access = table == null ? ContainerLevelAccess.NULL : ContainerLevelAccess.create(inventory.player.level(), table);
        this.size = table == null ? 2 : 3;
        for (int slot = 9; slot < 36; slot++) {
            addSlot(new Slot(inventory, slot, 0, 0));
        }
        for (int slot = 0; slot < 9; slot++) {
            addSlot(new Slot(inventory, slot, 0, 0));
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return table == null || stillValid(access, player, Blocks.CRAFTING_TABLE);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < 27 ? !moveItemStackTo(stack, 27, 36, false) : !moveItemStackTo(stack, 0, 27, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY, original);
        } else {
            slot.setChanged();
        }
        return original;
    }

    public void craft(ServerPlayer player, Payloads.Craft request) {
        ServerLevel level = player.level();
        RecipeHolder<CraftingRecipe> chosen = request.recipe().map(id -> byId(level, id)).orElse(null);
        if (request.recipe().isPresent() && chosen == null) {
            return;
        }
        List<Predicate<ItemStack>> grid = request.grid().isEmpty() ? layout(chosen) : custom(request.grid());
        if (grid == null) {
            return;
        }
        for (int crafts = 0; crafts < (request.max() ? MAX_CRAFTS : 1); crafts++) {
            if (!craftOnce(player, level, chosen, grid)) {
                break;
            }
        }
        broadcastChanges();
    }

    @SuppressWarnings("unchecked")
    @Nullable
    private static RecipeHolder<CraftingRecipe> byId(ServerLevel level, net.minecraft.resources.Identifier id) {
        return level.recipeAccess().byKey(ResourceKey.create(Registries.RECIPE, id))
            .filter(holder -> holder.value() instanceof CraftingRecipe)
            .map(holder -> (RecipeHolder<CraftingRecipe>) holder).orElse(null);
    }

    private List<Predicate<ItemStack>> emptyGrid() {
        return new ArrayList<>(Collections.nCopies(size * size, null));
    }

    @Nullable
    private List<Predicate<ItemStack>> layout(@Nullable RecipeHolder<CraftingRecipe> holder) {
        if (holder == null) {
            return null;
        }
        List<Predicate<ItemStack>> grid = emptyGrid();
        if (holder.value() instanceof ShapedRecipe shaped) {
            if (shaped.getWidth() > size || shaped.getHeight() > size) {
                return null;
            }
            List<Optional<Ingredient>> ingredients = shaped.getIngredients();
            for (int i = 0; i < ingredients.size(); i++) {
                Ingredient ingredient = ingredients.get(i).orElse(null);
                grid.set(i / shaped.getWidth() * size + i % shaped.getWidth(), ingredient == null ? null : ingredient::test);
            }
        } else {
            List<Ingredient> ingredients = holder.value().placementInfo().ingredients();
            if (ingredients.isEmpty() || ingredients.size() > grid.size()) {
                return null;
            }
            for (int i = 0; i < ingredients.size(); i++) {
                grid.set(i, ingredients.get(i)::test);
            }
        }
        return grid;
    }

    @Nullable
    private List<Predicate<ItemStack>> custom(List<Optional<Payloads.SlotChoice>> choices) {
        List<Predicate<ItemStack>> grid = emptyGrid();
        if (choices.size() > grid.size()) {
            return null;
        }
        for (int i = 0; i < choices.size(); i++) {
            Payloads.SlotChoice choice = choices.get(i).orElse(null);
            grid.set(i, choice == null ? null : choice::test);
        }
        return grid;
    }

    /** Takes nothing unless the items really make a recipe, because the request comes from the client. */
    private boolean craftOnce(ServerPlayer player, ServerLevel level, @Nullable RecipeHolder<CraftingRecipe> chosen, List<Predicate<ItemStack>> grid) {
        List<ItemStack> sources = new ArrayList<>();
        sources.add(getCarried());
        slots.forEach(slot -> sources.add(slot.getItem()));
        int[] used = new int[sources.size()];
        List<ItemStack> items = new ArrayList<>(Collections.nCopies(grid.size(), ItemStack.EMPTY));
        for (int i = 0; i < grid.size(); i++) {
            Predicate<ItemStack> ingredient = grid.get(i);
            if (ingredient == null) {
                continue;
            }
            int found = -1;
            for (int source = 0; source < sources.size() && found < 0; source++) {
                ItemStack stack = sources.get(source);
                if (stack.getCount() > used[source] && ingredient.test(stack)) {
                    found = source;
                }
            }
            if (found < 0) {
                return false;
            }
            used[found]++;
            items.set(i, sources.get(found).copyWithCount(1));
        }

        CraftingInput input = CraftingInput.of(size, size, items);
        RecipeHolder<CraftingRecipe> holder = chosen != null ? chosen
            : level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, level).orElse(null);
        if (holder == null || !holder.value().matches(input, level)) {
            return false;
        }
        boolean special = holder.value().isSpecial();
        if (!special && level.getGameRules().get(GameRules.LIMITED_CRAFTING) && !player.getRecipeBook().contains(holder.id())) {
            return false;
        }
        ItemStack result = holder.value().assemble(input);
        if (result.isEmpty() || !result.isItemEnabled(level.enabledFeatures())) {
            return false;
        }
        List<ItemStack> remaining = holder.value().getRemainingItems(input);

        for (int source = 0; source < used.length; source++) {
            sources.get(source).shrink(used[source]);
        }
        slots.forEach(Slot::setChanged);
        result.onCraftedBy(player, result.getCount());
        player.triggerRecipeCrafted(holder, items);
        if (!special) {
            player.awardRecipes(List.of(holder));
        }
        for (ItemStack stack : remaining) {
            if (!stack.isEmpty()) {
                player.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
            }
        }
        player.getInventory().placeItemBackInInventory(result, Prediction.SERVER_ONLY);
        return true;
    }
}
