package wily.legacy_world_sizes.mixin.base;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.feature.EndPlatformFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import wily.legacy_world_sizes.config.LWSWorldOptions;

@Mixin(EndPlatformFeature.class)
public class EndPlatformFeatureMixin {
    @ModifyVariable(method = "place", at = @At("HEAD"), argsOnly = true)
    private BlockPos modifyEndSpawnPoint(BlockPos original) {
        return original.equals(ServerLevel.END_SPAWN_POINT) ? LWSWorldOptions.endSpawnPoint.get() : original;
    }
}
