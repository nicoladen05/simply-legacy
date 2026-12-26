package simplylegacy.crafting;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

public final class Payloads {
    private Payloads() {
    }

    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> type(String path) {
        return new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("simply_legacy_crafting", path));
    }

    /** Client to server: whether this player wants the console crafting screen. */
    public record Preference(boolean enabled) implements CustomPacketPayload {
        public static final Type<Preference> TYPE = Payloads.type("preference");
        public static final StreamCodec<RegistryFriendlyByteBuf, Preference> CODEC =
            StreamCodec.composite(ByteBufCodecs.BOOL, Preference::enabled, Preference::new);

        @Override
        public Type<Preference> type() {
            return TYPE;
        }
    }

    /** Client to server: open the 2x2 crafting screen. */
    public record OpenPlayerCrafting() implements CustomPacketPayload {
        public static final Type<OpenPlayerCrafting> TYPE = Payloads.type("open_player_crafting");
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenPlayerCrafting> CODEC = StreamCodec.unit(new OpenPlayerCrafting());

        @Override
        public Type<OpenPlayerCrafting> type() {
            return TYPE;
        }
    }

    /** One grid slot of a custom craft: any of these stacks. Strict slots only take exactly equal items. */
    public record SlotChoice(boolean strict, List<ItemStack> options) {
        public static final StreamCodec<RegistryFriendlyByteBuf, SlotChoice> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, SlotChoice::strict,
            ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list(1024)), SlotChoice::options,
            SlotChoice::new);

        public boolean test(ItemStack stack) {
            for (ItemStack option : options) {
                if (ItemStack.isSameItemSameComponents(stack, option)
                    || !strict && option.getComponentsPatch().isEmpty() && ItemStack.isSameItem(stack, option)) {
                    return true;
                }
            }
            return false;
        }
    }

    /** Client to server: craft in the open menu. Without a grid, the ingredients come from the recipe. */
    public record Craft(int containerId, Optional<Identifier> recipe, List<Optional<SlotChoice>> grid, boolean max) implements CustomPacketPayload {
        public static final Type<Craft> TYPE = Payloads.type("craft");
        public static final StreamCodec<RegistryFriendlyByteBuf, Craft> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, Craft::containerId,
            ByteBufCodecs.optional(Identifier.STREAM_CODEC.<RegistryFriendlyByteBuf>cast()), Craft::recipe,
            ByteBufCodecs.optional(SlotChoice.CODEC).apply(ByteBufCodecs.list(9)), Craft::grid,
            ByteBufCodecs.BOOL, Craft::max,
            Craft::new);

        @Override
        public Type<Craft> type() {
            return TYPE;
        }
    }

    /** Server to client: open the console crafting screen. */
    public record OpenScreen(int containerId, boolean small) implements CustomPacketPayload {
        public static final Type<OpenScreen> TYPE = Payloads.type("open_screen");
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenScreen> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, OpenScreen::containerId, ByteBufCodecs.BOOL, OpenScreen::small, OpenScreen::new);

        @Override
        public Type<OpenScreen> type() {
            return TYPE;
        }
    }

    /** Server to client: all crafting recipes, because the game only sends the unlocked ones. */
    public record Recipes(List<RecipeHolder<?>> recipes) implements CustomPacketPayload {
        public static final int MAX_SIZE = 16 * 1024 * 1024;
        public static final Type<Recipes> TYPE = Payloads.type("recipes");
        public static final StreamCodec<RegistryFriendlyByteBuf, Recipes> CODEC = StreamCodec.composite(
            RecipeHolder.STREAM_CODEC.apply(ByteBufCodecs.collection(ArrayList::new)).map(list -> (List<RecipeHolder<?>>) list, ArrayList::new),
            Recipes::recipes, Recipes::new);

        @Override
        public Type<Recipes> type() {
            return TYPE;
        }
    }
}
