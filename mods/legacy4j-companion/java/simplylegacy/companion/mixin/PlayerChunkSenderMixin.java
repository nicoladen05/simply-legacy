package simplylegacy.companion.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.PlayerChunkSender;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import simplylegacy.companion.Players;
import simplylegacy.companion.VanillaContent;

/** Chunk packets write their blocks when they are created, not when they are sent. */
@Mixin(PlayerChunkSender.class)
public class PlayerChunkSenderMixin {
   @WrapMethod(method = "sendChunk")
   private static void writeVanillaContent(ServerGamePacketListenerImpl connection, ServerLevel level, LevelChunk chunk, Operation<Void> original) {
      boolean previous = VanillaContent.begin(Players.needsVanillaContent(connection.connection.channel));
      try {
         original.call(connection, level, chunk);
      } finally {
         VanillaContent.end(previous);
      }
   }
}
