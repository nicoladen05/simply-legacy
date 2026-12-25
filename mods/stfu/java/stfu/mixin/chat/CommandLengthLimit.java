package stfu.mixin.chat;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import org.apache.commons.lang3.StringUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ChatScreen.class})
public class CommandLengthLimit {
   @Shadow
   protected EditBox input;

   @Inject(
      method = {"init"},
      at = {@At("RETURN")}
   )
   private void init(CallbackInfo ci) {
      this.input.setMaxLength(Integer.MAX_VALUE);
   }

   @Inject(
      method = {"onEdited"},
      at = {@At("HEAD")}
   )
   private void onChatFieldUpdate(String chatText, CallbackInfo ci) {
      if (!chatText.startsWith("/") && !chatText.isEmpty()) {
         if (this.input.getCursorPosition() > 256) {
            this.input.moveCursorTo(256, false);
         }

         this.input.setMaxLength(256);
      } else {
         this.input.setMaxLength(Integer.MAX_VALUE);
      }
   }

   @Inject(
      method = {"normalizeChatMessage"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void normalize(String chatText, CallbackInfoReturnable<String> cir) {
      if (chatText.startsWith("/")) {
         cir.setReturnValue(StringUtils.normalizeSpace(chatText.trim()));
      }
   }
}
