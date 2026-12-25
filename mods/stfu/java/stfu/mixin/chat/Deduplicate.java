package stfu.mixin.chat;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import stfu.config.Config;

@Mixin({ChatComponent.class})
public abstract class Deduplicate {
   @Unique
   private static final Style OCCURRENCES = Style.EMPTY.withColor(ChatFormatting.GRAY);
   @Shadow
   @Final
   private List<GuiMessage> allMessages;

   @Shadow
   protected abstract void refreshTrimmedMessages();

   @ModifyVariable(
      method = {"addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V", "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageSource;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V"},
      at = @At("HEAD"),
      argsOnly = true
   )
   private Component compact(Component message) {
      if (Config.get().compactChat != Config.CompactChat.NEVER && !this.allMessages.isEmpty()) {
         boolean isSeparator = true;

         for (char c : message.getString().trim().toCharArray()) {
            if (c != ' ' && c != '=' && c != '-' && c != '_' && c != '~') {
               isSeparator = false;
               break;
            }
         }

         if (isSeparator) {
            return message;
         } else {
            int matches = 0;

            for (GuiMessage other : Config.get().compactChat == Config.CompactChat.ONLY_CONSECUTIVE ? List.of(this.allMessages.get(0)) : this.allMessages) {
               Component content = other.content();
               if (content.getContents().equals(message.getContents()) && content.getStyle().equals(message.getStyle())) {
                  List<Component> siblings = content.getSiblings();
                  String o = null;
                  if (!siblings.isEmpty()) {
                     Component last = siblings.get(siblings.size() - 1);
                     if (last.getStyle() == OCCURRENCES) {
                        String raw = last.getString();
                        if (raw != null && raw.startsWith(" (") && raw.endsWith(")")) {
                           o = raw.substring(2, raw.length() - 1);
                           siblings.remove(siblings.size() - 1);
                        }
                     }
                  }

                  if (siblings.equals(message.getSiblings())) {
                     if (o == null) {
                        matches = 2;
                     } else {
                        try {
                           matches = Integer.parseInt(o) + 1;
                        } catch (NumberFormatException var11) {
                           continue;
                        }
                     }

                     this.allMessages.remove(other);
                     this.refreshTrimmedMessages();
                     break;
                  }
               }
            }

            return (Component)(matches > 1 ? message.copy().append(Component.literal(" (" + matches + ")").setStyle(OCCURRENCES)) : message);
         }
      } else {
         return message;
      }
   }
}
