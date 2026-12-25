package creepereater.l4jaddons.client.features.oakboat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import creepereater.l4jaddons.features.oakboat.OakBoatFeature;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.AbstractBoatRenderer;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public final class OldBoatRenderer extends AbstractBoatRenderer {
   private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("l4jaddons", "textures/entity/boat/oak.png");
   private static final double WATERLINE_OFFSET = 0.0625;
   private final OldBoatModel model;
   private final BoatRenderer vanilla;

   public OldBoatRenderer(Context context) {
      super(context, TEXTURE);
      this.model = new OldBoatModel(context.bakeLayer(OldBoatModel.LAYER));
      this.vanilla = new BoatRenderer(context, ModelLayers.OAK_BOAT);
      this.shadowRadius = 0.8F;
   }

   public void submit(BoatRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
      if (!OakBoatFeature.isEnabled()) {
         this.shadowRadius = 0.8F;
         this.vanilla.submit(state, poseStack, collector, cameraState);
      } else {
         this.shadowRadius = 0.5F;
         float leftStroke = Math.abs(Mth.sin(state.rowingTimeLeft));
         float rightStroke = Math.abs(Mth.sin(state.rowingTimeRight));
         float stroke = leftStroke * rightStroke;
         float bob = Mth.sin(state.ageInTicks * 0.35F) * 0.02F * stroke;
         float pitch = Mth.sin(state.ageInTicks * 0.35F + 0.8F) * 1.8F * stroke;
         poseStack.pushPose();
         poseStack.translate(0.0, 0.0625 + bob, 0.0);
         poseStack.rotateDegrees(Axis.XP, pitch);
         super.submit(state, poseStack, collector, cameraState);
         poseStack.popPose();
      }
   }

   protected EntityModel<BoatRenderState> model() {
      return this.model;
   }
}
