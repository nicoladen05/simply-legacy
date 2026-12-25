package creepereater.l4jaddons.client.features.rekindledmenus.profile;

import creepereater.l4jaddons.client.features.rekindledmenus.layout.RekindledLayout;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;

public record RekindledMenuProfileDefinition(
   RekindledLayout layout,
   Component settingsTitle,
   List<RekindledMenuProfile.HelpTopic> helpTopics,
   List<RekindledMenuProfileDefinition.MenuEntry> helpAndOptionsEntries,
   RekindledMenuProfileDefinition.ScreenProfile settingsMenu,
   Map<String, RekindledMenuProfileDefinition.ScreenProfile> settingsScreens,
   RekindledMenuProfileDefinition.ScreenProfile settings,
   RekindledMenuProfileDefinition.ScreenProfile createWorld
) {
   public record MenuEntry(String title, String action) {
   }

   public record ScreenProfile(Component title, RekindledLayout layout, List<RekindledMenuProfileDefinition.ScreenWidget> widgets) {
   }

   public record ScreenWidget(String id, String type, String action, int x, int y, int width, int height, Component label) {
      public boolean isLabel() {
         return "label".equals(this.type);
      }

      public boolean isButton() {
         return "button".equals(this.type);
      }
   }
}
