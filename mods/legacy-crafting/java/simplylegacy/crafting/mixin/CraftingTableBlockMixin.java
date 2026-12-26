package simplylegacy.crafting.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.OptionalInt;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.CraftingTableBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import simplylegacy.crafting.LegacyCrafting;

@Mixin(CraftingTableBlock.class)
public class CraftingTableBlockMixin {
    @WrapOperation(method = "useWithoutItem", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/entity/player/Player;openMenu(Lnet/minecraft/world/MenuProvider;)Ljava/util/OptionalInt;"))
    private OptionalInt openConsoleCrafting(Player player, MenuProvider provider, Operation<OptionalInt> original, @Local(argsOnly = true) BlockPos pos) {
        if (player instanceof ServerPlayer serverPlayer && !player.isSpectator() && LegacyCrafting.isEnabled(serverPlayer)) {
            LegacyCrafting.open(serverPlayer, pos);
            return OptionalInt.of(player.containerMenu.containerId);
        }
        return original.call(player, provider);
    }
}
