package creepereater.l4jaddons.client.features.addonoptions;

import creepereater.l4jaddons.client.config.L4JAddonsConfig;
import creepereater.l4jaddons.client.config.LegacyUiProfile;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import wily.legacy.client.screen.ConfirmationScreen;
import wily.legacy.client.screen.OptionsScreen;

public final class LegacyUiProfileWarning {
   private static LegacyUiProfile pending;
   private static boolean shown;
   private static boolean opening;

   private LegacyUiProfileWarning() {
   }

   public static LegacyUiProfile value() {
      return pending == null ? L4JAddonsConfig.legacyUiProfile() : pending;
   }

   public static void select(LegacyUiProfile profile) {
      LegacyUiProfile next = profile == null ? LegacyUiProfile.L4J : profile;
      if (!shown && next.rekindledVersion() != null) {
         pending = next;
      } else {
         pending = null;
         L4JAddonsConfig.setLegacyUiProfile(next);
      }
   }

   public static boolean tryShow(Screen parent) {
      return tryShow(parent, false);
   }

   public static boolean tryShowBeforeClose(Screen parent) {
      return tryShow(parent, true);
   }

   private static boolean tryShow(Screen parent, boolean closeAfterAccept) {
      if (pending != null && !opening) {
         final AtomicBoolean accepted = new AtomicBoolean();
         opening = true;
         Minecraft.getInstance()
            .gui
            .setScreen(
               new ConfirmationScreen(
                  parent,
                  Component.translatable("l4jaddons.options.legacy_ui_profile.warning.title"),
                  Component.translatable("l4jaddons.options.legacy_ui_profile.warning.message"),
                  screen -> {
                     accepted.set(true);
                     applyPending();
                     screen.onClose();
                     if (closeAfterAccept) {
                        parent.onClose();
                     }
                  }
               ) {
                  public void onClose() {
                     if (!accepted.get()) {
                        LegacyUiProfileWarning.cancel(this.parent);
                     }

                     super.onClose();
                  }
               }
            );
         opening = false;
         return true;
      } else {
         return false;
      }
   }

   private static void applyPending() {
      if (pending != null) {
         L4JAddonsConfig.setLegacyUiProfile(pending);
         pending = null;
         shown = true;
      }
   }

   private static void cancel(Screen parent) {
      pending = null;
      L4JAddonsConfig.setLegacyUiProfile(LegacyUiProfile.L4J);
      if (parent instanceof OptionsScreen options) {
         options.updateWidgets(true);
      }
   }
}
