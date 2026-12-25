package wily.legacy_world_sizes.mixin.base;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.feature.EndGatewayFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import wily.legacy_world_sizes.config.LWSWorldOptions;

import java.util.Optional;

@Mixin(EndGatewayFeature.class)
public class EndGatewayFeatureMixin {
    @ModifyExpressionValue(method = "place", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/levelgen/feature/EndGatewayFeature;exit:Ljava/util/Optional;"))
    private Optional<BlockPos> knownExit(Optional<BlockPos> original) {
        return original.isPresent() && original.get().equals(ServerLevel.END_SPAWN_POINT) ? LWSWorldOptions.endSpawnPoint.optional() : original;
    }
}
