package stfu.mixin.keybinds;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import stfu.Main;

@Mixin({KeyboardHandler.class})
public abstract class RemapNarrator {
   /** Key code of "b", which vanilla compares the narrator shortcut with. */
   private static final int VANILLA_NARRATOR_SHORTCUT = 98;

   @WrapOperation(
      method = {"keyPress"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/input/KeyEvent;shortcutKey()I",
         ordinal = 1
      )}
   )
   private int shutNarrator(KeyEvent event, Operation<Integer> original) {
      int bound = Main.NARRATOR_KEY.key.getValue();
      return bound != -1 && event.key() == bound ? VANILLA_NARRATOR_SHORTCUT : -2;
   }
}
