package wily.legacy_world_sizes.mixin.base;

import net.minecraft.world.level.levelgen.structure.placement.AbstractSpreadingStructurePlacement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractSpreadingStructurePlacement.class)
public interface StructurePlacementAccessor {
    @Accessor
    int getSalt();
}
