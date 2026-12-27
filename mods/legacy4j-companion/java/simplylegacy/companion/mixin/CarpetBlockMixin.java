package simplylegacy.companion.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import simplylegacy.companion.Players;

/** Players with Legacy4J sink into carpets on their side, so the server has to agree. */
@Mixin(CarpetBlock.class)
public abstract class CarpetBlockMixin extends Block {
   @Unique
   private static final VoxelShape COMPANION$FLOOR = Shapes.box(0.0, -0.0625, 0.0, 1.0, 0.0, 1.0);

   private CarpetBlockMixin(Properties properties) {
      super(properties);
   }

   @Override
   protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return context instanceof EntityCollisionContext entity && Players.hasLegacy(entity.getEntity())
         ? COMPANION$FLOOR
         : super.getCollisionShape(state, level, pos, context);
   }
}
