package creepereater.l4jaddons.features.lavaspawnprotection;

import net.minecraft.server.level.ServerPlayer;
import wily.factoryapi.FactoryEvent;
import wily.factoryapi.base.network.CommonNetwork;
import wily.factoryapi.base.network.CommonNetwork.EmptyPayload;
import wily.factoryapi.base.network.CommonNetwork.Identifier;
import wily.factoryapi.base.network.CommonNetwork.Payload.Context;

public final class LavaSpawnProtectionPackets {
   private LavaSpawnProtectionPackets() {
   }

   public static void init() {
      FactoryEvent.registerPayload(registry -> registry.register(false, LavaSpawnProtectionPackets.WarningPayload.ID));
   }

   public static void warn(ServerPlayer player) {
      CommonNetwork.sendToPlayer(player, LavaSpawnProtectionPackets.WarningPayload.INSTANCE);
   }

   public static final class WarningPayload extends EmptyPayload {
      public static final Identifier<LavaSpawnProtectionPackets.WarningPayload> ID = Identifier.create(
         net.minecraft.resources.Identifier.fromNamespaceAndPath("l4jaddons", "lava_spawn_warning"), LavaSpawnProtectionPackets.WarningPayload::new
      );
      public static final LavaSpawnProtectionPackets.WarningPayload INSTANCE = new LavaSpawnProtectionPackets.WarningPayload();

      private WarningPayload() {
         super(ID);
      }

      public void apply(Context context) {
         if (context.isClient()) {
            context.executor().execute(LavaSpawnProtectionClientHooks::showWarning);
         }
      }
   }
}
