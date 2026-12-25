package wily.legacy_world_sizes.mixin.base;

import net.minecraft.core.QuartPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import wily.legacy_world_sizes.config.LWSWorldOptions;

/**
 * The valid placements are searched using the biome at the chunk origin, so it's also the one that needs to be checked here.
 */
@Mixin(Structure.GenerationContext.class)
public class StructureMixin {
    @Unique
    private Structure.GenerationContext lws$self() {
        return (Structure.GenerationContext) (Object) this;
    }

    @Unique
    private boolean lws$isLimited() {
        return lws$self().heightAccessor() instanceof ChunkAccessAccessor accessor && accessor.getLevelHeightAccessor() instanceof Level level && LWSWorldOptions.legacyLevelLimits.get().get(level.dimension()) != null;
    }

    @ModifyArg(method = "isValidBiome", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/biome/BiomeResolver;getNoiseBiome(III)Lnet/minecraft/core/Holder;"), index = 0)
    private int changeValidBiomeX(int i) {
        return lws$isLimited() ? QuartPos.fromSection(lws$self().chunkPos().x()) : i;
    }

    @ModifyArg(method = "isValidBiome", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/biome/BiomeResolver;getNoiseBiome(III)Lnet/minecraft/core/Holder;"), index = 2)
    private int changeValidBiomeZ(int i) {
        return lws$isLimited() ? QuartPos.fromSection(lws$self().chunkPos().z()) : i;
    }

    // 26.3 uses this to skip structures early, before isValidBiome is reached
    @ModifyVariable(method = "couldStructureExistInColumn", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int changeColumnX(int blockX) {
        return lws$isLimited() ? lws$self().chunkPos().getMinBlockX() : blockX;
    }

    @ModifyVariable(method = "couldStructureExistInColumn", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private int changeColumnZ(int blockZ) {
        return lws$isLimited() ? lws$self().chunkPos().getMinBlockZ() : blockZ;
    }
}
