package creepereater.l4jaddons.client.features.rekindledmenus.profile;

import creepereater.l4jaddons.client.config.RekindledMenuVersion;
import creepereater.l4jaddons.client.features.rekindledmenus.RekindledSettingsScreen;
import creepereater.l4jaddons.client.features.rekindledmenus.layout.RekindledLayout;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public interface RekindledMenuProfile {
   RekindledMenuVersion version();

   RekindledLayout layout();

   Component settingsTitle();

   List<RekindledMenuProfile.HelpTopic> helpTopics();

   List<RekindledMenuProfile.Entry> helpAndOptionsEntries();

   RekindledMenuProfileDefinition.ScreenProfile settingsMenu();

   Map<String, RekindledMenuProfileDefinition.ScreenProfile> settingsScreens();

   RekindledMenuProfileDefinition.ScreenProfile settingsScreen(String var1);

   RekindledMenuProfileDefinition.ScreenProfile createWorldScreen();

   List<RekindledMenuProfileDefinition.ScreenWidget> settingsWidgets();

   List<RekindledMenuProfileDefinition.ScreenWidget> createWorldWidgets();

   void buildSettings(RekindledSettingsScreen var1, RekindledMenuProfileDefinition.ScreenProfile var2);

   public record Entry(String title, Function<Screen, Screen> screenFactory) {
      public Screen create(Screen parent) {
         return this.screenFactory.apply(parent);
      }
   }

   public record HelpTopic(String title, String path) {
   }
}
