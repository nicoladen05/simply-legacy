package creepereater.l4jaddons.features.oakboat;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import wily.factoryapi.FactoryEvent;
import wily.factoryapi.base.network.CommonNetwork.Identifier;
import wily.factoryapi.base.network.CommonNetwork.Payload;
import wily.factoryapi.base.network.CommonNetwork.PlayBuf;
import wily.factoryapi.base.network.CommonNetwork.Payload.Context;

public final class BoatPackets {
   private BoatPackets() {
   }

   public static void init() {
      FactoryEvent.registerPayload(registry -> registry.register(true, BoatPackets.BreakBoatPayload.ID));
   }

   public record BreakBoatPayload(int entityId) implements Payload {
      public static final Identifier<BoatPackets.BreakBoatPayload> ID = Identifier.create(
         net.minecraft.resources.Identifier.fromNamespaceAndPath("l4jaddons", "break_oak_boat"),
         buffer -> new BoatPackets.BreakBoatPayload(((RegistryFriendlyByteBuf)buffer.get()).readVarInt())
      );

      public void apply(Context context) {
         context.executor().execute(() -> {
            if (context.player().level().getEntity(this.entityId) instanceof AbstractBoat boat) {
               if (context.player().getVehicle() == boat) {
                  if (boat.getControllingPassenger() == context.player()) {
                     BoatCrash.breakBoat(boat);
                  }
               }
            }
         });
      }

      public void encode(PlayBuf buffer) {
         ((RegistryFriendlyByteBuf)buffer.get()).writeVarInt(this.entityId);
      }

      public Identifier<? extends Payload> identifier() {
         return ID;
      }
   }
}
