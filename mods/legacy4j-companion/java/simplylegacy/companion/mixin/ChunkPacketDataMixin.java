package simplylegacy.companion.mixin;

import java.util.List;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import simplylegacy.companion.VanillaContent;
import simplylegacy.companion.VanillaPackets;

@Mixin(ClientboundLevelChunkPacketData.class)
public class ChunkPacketDataMixin {
   @Shadow
   @Final
   private List<ClientboundLevelChunkPacketData.BlockEntityInfo> blockEntitiesData;

   @Inject(method = "<init>(Lnet/minecraft/world/level/chunk/LevelChunk;)V", at = @At("RETURN"))
   private void leaveOutModded(LevelChunk chunk, CallbackInfo info) {
      if (VanillaContent.isActive()) {
         this.blockEntitiesData.removeIf(entry -> VanillaPackets.isModded(entry.type));
      }
   }
}
