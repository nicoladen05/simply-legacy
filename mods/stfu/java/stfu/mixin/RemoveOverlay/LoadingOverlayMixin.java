package stfu.mixin.RemoveOverlay;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.gui.screens.Overlay;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import stfu.config.Config;

@Mixin({LoadingOverlay.class})
public abstract class LoadingOverlayMixin extends Overlay {
   @Shadow
   @Final
   private boolean fadeIn;

   @ModifyConstant(
      method = {"render", "extractRenderState"},
      constant = {@Constant(
         floatValue = 2.0F
      )}
   )
   private float disableFade(float progress) {
      return Config.get().disableFade ? 1.0F : progress;
   }

   // LoadingOverlay inherits isPausing() in 26.3, so this overrides it instead of injecting.
   @Override
   public boolean isPausing() {
      return !(Config.get().disableSplash && this.fadeIn) && super.isPausing();
   }

   @Inject(
      method = {"isReadyToFadeOut"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void isInGracePeriod(CallbackInfoReturnable<Boolean> cir) {
      cir.setReturnValue(true);
   }

   @WrapOperation(
      method = {"extractRenderState"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V"
      )}
   )
   private void render(GuiGraphicsExtractor instance, int x0, int y0, int x1, int y1, int col, Operation<Void> original) {
      if (!Config.get().disableSplash || !this.fadeIn) {
         original.call(new Object[]{instance, x0, y0, x1, y1, col});
      }
   }

   @WrapOperation(
      method = {"extractRenderState"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIIIIII)V"
      )}
   )
   private void render(
      GuiGraphicsExtractor instance,
      RenderPipeline renderPipeline,
      Identifier texture,
      int x,
      int y,
      float u,
      float v,
      int width,
      int height,
      int srcWidth,
      int srcHeight,
      int textureWidth,
      int textureHeight,
      int color,
      Operation<Void> original
   ) {
      if (!Config.get().disableSplash || !this.fadeIn) {
         original.call(new Object[]{instance, renderPipeline, texture, x, y, u, v, width, height, srcWidth, srcHeight, textureWidth, textureHeight, color});
      }
   }
}
