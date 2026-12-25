package creepereater.l4jaddons.client.features.oakboat;

import net.minecraft.world.entity.EntityTypes;
import wily.factoryapi.FactoryAPIClient;

public final class OakBoatClient {
   private OakBoatClient() {
   }

   public static void init() {
      FactoryAPIClient.registerLayerDefinition(OldBoatModel.LAYER, OldBoatModel::createBodyLayer);
      FactoryAPIClient.registerEntityRenderer(() -> EntityTypes.OAK_BOAT, OldBoatRenderer::new);
   }
}
