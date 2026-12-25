package stfu.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud.ContextualInfo;
import net.minecraft.client.gui.contextualbar.ContextualBar;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.PlayerRideableJumping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import stfu.Main;
import stfu.config.Config;

@Mixin({Hud.class})
public abstract class CombineBars {
   @Shadow
   protected abstract boolean willPrioritizeJumpInfo();

   @Inject(
      method = {"nextContextualInfoState"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void getCurrentBarType(CallbackInfoReturnable<ContextualInfo> cir) {
      if (Config.get().combineBars) {
         cir.setReturnValue(ContextualInfo.LOCATOR);
      }
   }

   @WrapOperation(
      method = {"renderHotbarAndDecorations", "extractHotbarAndDecorations"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/contextualbar/ContextualBar;extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"
      )}
   )
   private void renderBar(ContextualBar instance, GuiGraphicsExtractor context, DeltaTracker tickCounter, Operation<Void> original) {
      if (!Config.get().combineBars) {
         original.call(new Object[]{instance, context, tickCounter});
      } else {
         LocalPlayer player = Main.client.player;
         int nextLevelExperience = player.getXpNeededForNextLevel();
         PlayerRideableJumping mount = player.jumpableVehicle();
         int centerX = (Main.client.getWindow().getGuiScaledWidth() - 182) / 2;
         int centerY = Main.client.getWindow().getGuiScaledHeight() - 24 - 5;
         if (Main.client.gameMode.hasExperience()) {
            context.blitSprite(RenderPipelines.GUI_TEXTURED, Identifier.withDefaultNamespace("hud/experience_bar_background"), centerX, centerY, 182, 5);
         } else if (player.connection.getWaypointManager().hasWaypoints()) {
            context.blitSprite(RenderPipelines.GUI_TEXTURED, Identifier.withDefaultNamespace("hud/locator_bar_background"), centerX, centerY, 182, 5);
         } else if (this.willPrioritizeJumpInfo()) {
            context.blitSprite(RenderPipelines.GUI_TEXTURED, Identifier.withDefaultNamespace("hud/jump_bar_background"), centerX, centerY, 182, 5);
         }

         if (nextLevelExperience > 0 && player.experienceProgress > 0.0F && Main.client.gameMode.hasExperience()) {
            context.blitSprite(
               RenderPipelines.GUI_TEXTURED,
               Identifier.withDefaultNamespace("hud/experience_bar_progress"),
               182,
               5,
               0,
               0,
               centerX,
               centerY,
               (int)(player.experienceProgress * 183.0F),
               5
            );
         }

         if (mount != null) {
            if (mount.getJumpCooldown() > 0) {
               context.blitSprite(RenderPipelines.GUI_TEXTURED, Identifier.withDefaultNamespace("hud/jump_bar_cooldown"), centerX, centerY, 182, 5);
            } else {
               int progress = (int)(Main.client.player.getJumpRidingScale() * 183.0F);
               if (progress > 0) {
                  context.blitSprite(
                     RenderPipelines.GUI_TEXTURED, Identifier.withDefaultNamespace("hud/jump_bar_progress"), 182, 5, 0, 0, centerX, centerY, progress, 5
                  );
               }
            }
         }
      }
   }
}
