package stfu.mixin.rendering;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin({Hud.class})
public abstract class FixTitleSize {
   @Shadow
   @Nullable
   private Component title;
   @Shadow
   @Nullable
   private Component subtitle;

   @Shadow
   public abstract Font getFont();

   @ModifyArgs(
      method = {"extractTitle"},
      at = @At(
         value = "INVOKE",
         target = "Lorg/joml/Matrix3x2fStack;scale(FF)Lorg/joml/Matrix3x2f;",
         ordinal = 0
      )
   )
   private void renderTitle(Args args, @Local(argsOnly = true) GuiGraphicsExtractor guiGraphics) {
      int titleWidth = this.getFont().width(this.title);
      int maxWidth = guiGraphics.guiWidth() - 16;
      if (titleWidth * 4 > maxWidth) {
         args.set(0, (float)maxWidth / titleWidth);
         args.set(1, (float)maxWidth / titleWidth);
      }
   }

   @ModifyArgs(
      method = {"extractTitle"},
      at = @At(
         value = "INVOKE",
         target = "Lorg/joml/Matrix3x2fStack;scale(FF)Lorg/joml/Matrix3x2f;",
         ordinal = 1
      )
   )
   private void renderSubTitle(Args args, @Local(argsOnly = true) GuiGraphicsExtractor guiGraphics) {
      int titleWidth = this.getFont().width(this.subtitle);
      int maxWidth = guiGraphics.guiWidth() - 16;
      if (titleWidth * 2 > maxWidth) {
         args.set(0, (float)maxWidth / titleWidth);
         args.set(1, (float)maxWidth / titleWidth);
      }
   }
}
