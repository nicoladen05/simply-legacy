package creepereater.l4jaddons.client.features.rekindledmenus.profile;

import wily.legacy.client.control.LegacyControlsOptions;
import creepereater.l4jaddons.L4JAddons;
import creepereater.l4jaddons.client.config.RekindledMenuVersion;
import creepereater.l4jaddons.client.features.legacycontrols.ControlsScreens;
import creepereater.l4jaddons.client.features.rekindledmenus.RekindledMenus;
import creepereater.l4jaddons.client.features.rekindledmenus.RekindledSettingsMenuScreen;
import creepereater.l4jaddons.client.features.rekindledmenus.RekindledSettingsScreen;
import creepereater.l4jaddons.client.features.rekindledmenus.layout.RekindledLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import wily.legacy.client.ContentManager;
import wily.legacy.client.LegacyOptions;
import wily.legacy.client.ContentManager.Category;
import wily.legacy.client.screen.Legacy4JContentListScreen;
import wily.legacy.skins.client.screen.TU3ChangeSkinScreen;

public final class JsonRekindledMenuProfile implements RekindledMenuProfile {
   private final RekindledMenuVersion version;
   private final RekindledMenuProfileDefinition definition;
   private final List<RekindledMenuProfile.Entry> entries;

   public JsonRekindledMenuProfile(RekindledMenuVersion version) {
      this.version = version;
      this.definition = RekindledMenuProfileDefinitionLoader.load(version.getSerializedName());
      this.entries = this.buildEntries();
   }

   @Override
   public RekindledMenuVersion version() {
      return this.version;
   }

   @Override
   public RekindledLayout layout() {
      return this.definition.layout();
   }

   @Override
   public Component settingsTitle() {
      return this.definition.settingsTitle();
   }

   @Override
   public List<RekindledMenuProfile.HelpTopic> helpTopics() {
      return this.definition.helpTopics();
   }

   @Override
   public List<RekindledMenuProfile.Entry> helpAndOptionsEntries() {
      return this.entries;
   }

   @Override
   public RekindledMenuProfileDefinition.ScreenProfile settingsMenu() {
      return this.definition.settingsMenu();
   }

   @Override
   public Map<String, RekindledMenuProfileDefinition.ScreenProfile> settingsScreens() {
      return this.definition.settingsScreens();
   }

   @Override
   public RekindledMenuProfileDefinition.ScreenProfile settingsScreen(String key) {
      return this.definition.settingsScreens().getOrDefault(key, this.definition.settings());
   }

   @Override
   public RekindledMenuProfileDefinition.ScreenProfile createWorldScreen() {
      return this.definition.createWorld();
   }

   @Override
   public List<RekindledMenuProfileDefinition.ScreenWidget> settingsWidgets() {
      return this.definition.settings().widgets();
   }

   @Override
   public List<RekindledMenuProfileDefinition.ScreenWidget> createWorldWidgets() {
      return this.createWorldScreen().widgets();
   }

   @Override
   public void buildSettings(RekindledSettingsScreen screen, RekindledMenuProfileDefinition.ScreenProfile profile) {
      for (RekindledMenuProfileDefinition.ScreenWidget widget : profile.widgets()) {
         this.applySetting(screen, widget);
      }
   }

   private List<RekindledMenuProfile.Entry> buildEntries() {
      ArrayList<RekindledMenuProfile.Entry> values = new ArrayList<>();

      for (RekindledMenuProfileDefinition.MenuEntry entry : this.definition.helpAndOptionsEntries()) {
         values.add(new RekindledMenuProfile.Entry(entry.title(), parent -> this.createEntryScreen(entry.action(), parent)));
      }

      return List.copyOf(values);
   }

   private Screen createEntryScreen(String action, Screen parent) {
      return (Screen)(switch (action) {
         case "how_to_play" -> RekindledMenus.createHowToPlayScreen(parent);
         case "controls" -> ControlsScreens.createLayoutScreen(parent);
         case "settings" -> this.settingsMenu().widgets().isEmpty() ? new RekindledSettingsScreen(parent, this) : new RekindledSettingsMenuScreen(parent, this);
         case "credits" -> new WinScreen(false, () -> Minecraft.getInstance().gui.setScreen(parent));
         case "reset_defaults" -> RekindledMenus.createResetScreen(parent);
         case "change_skin" -> new TU3ChangeSkinScreen(parent);
         case "reinstall_content" -> this.createContentScreen(parent);
         default -> parent;
      });
   }

   private Screen createContentScreen(Screen parent) {
      return (Screen)(ContentManager.CATEGORIES.isEmpty()
         ? parent
         : new Legacy4JContentListScreen(parent, (Category)ContentManager.CATEGORIES.get(0), List.of()));
   }

   private void applySetting(RekindledSettingsScreen screen, RekindledMenuProfileDefinition.ScreenWidget widget) {
      Minecraft minecraft = Minecraft.getInstance();
      String action = widget.action();
      if (action != null && !action.isBlank()) {
         validateSettingType(widget);
         switch (action) {
            case "sound_music":
               screen.addOption(widget, LegacyOptions.ofSound(minecraft.options.getSoundSourceOptionInstance(SoundSource.MUSIC), "soundCategory.music"));
               break;
            case "sound_master":
               screen.addOption(widget, LegacyOptions.ofSound(minecraft.options.getSoundSourceOptionInstance(SoundSource.MASTER), "legacy.menu.sound"));
               break;
            case "legacy_gamma":
               screen.addOption(widget, LegacyOptions.legacyGamma);
               break;
            case "look_sensitivity":
               screen.addOption(widget, LegacyOptions.combinedLookSensitivity());
               break;
            case "split_screen_disabled":
               screen.addDisabledSplitScreen(widget);
               break;
            case "bob_view":
               screen.addBooleanOption(widget, LegacyOptions.of(minecraft.options.bobView()), Component.translatable("options.viewBobbing"));
               break;
            case "visible_maps":
               screen.addVisibleOnMaps(widget);
               break;
            case "in_game_gamertags":
               screen.addBooleanOption(widget, LegacyOptions.inGameOnlineIds, Component.translatable("legacy.options.inGameOnlineIds"));
               break;
            case "splitscreen_gamertags":
               screen.addBooleanOption(widget, LegacyOptions.inGameOnlineIds, Component.translatable("l4jaddons.split_gamertags"));
               break;
            case "hints":
               screen.addBooleanOption(widget, LegacyOptions.hints, Component.translatable("legacy.options.hints"));
               break;
            case "tooltips":
               screen.addBooleanOption(widget, LegacyOptions.inGameTooltips, Component.translatable("legacy.options.gameTooltips"));
               break;
            case "tooltip_boxes":
               screen.addBooleanOption(widget, LegacyOptions.tooltipBoxes, Component.translatable("legacy.options.tooltipBoxes"));
               break;
            case "autosave_interval":
               screen.addOption(widget, LegacyOptions.autoSaveInterval);
               break;
            case "game_sensitivity":
               screen.addOption(widget, LegacyControlsOptions.controllerSensitivity, Component.translatable("options.sensitivity"));
               break;
            case "interface_sensitivity":
               screen.addOption(widget, LegacyControlsOptions.interfaceSensitivity, Component.translatable("legacy.options.interfaceSensitivity"));
               break;
            case "interface_opacity":
               screen.addOption(widget, LegacyOptions.hudOpacity);
               break;
            case "render_clouds":
               screen.addBooleanOption(widget, LegacyOptions.lceClouds, Component.translatable("legacy.options.renderClouds"));
               break;
            case "bedrock_fog":
               screen.addStaticTickBox(widget, false);
               break;
            case "display_hud":
               screen.addBooleanOption(widget, LegacyOptions.displayHUD, Component.translatable("legacy.options.displayHUD"));
               break;
            case "display_hand":
               screen.addBooleanOption(widget, LegacyOptions.displayHand, Component.translatable("legacy.options.displayHand"));
               break;
            case "custom_skin_animation":
               screen.addBooleanOption(widget, LegacyOptions.customSkinAnimation, Component.translatable("legacy.options.customSkinAnimation"));
               break;
            case "difficulty":
               screen.addDifficulty(widget);
               break;
            case "animated_character":
               screen.addBooleanOption(widget, LegacyOptions.animatedCharacter, Component.translatable("legacy.options.animatedCharacter"));
               break;
            case "death_messages":
               screen.addBooleanOption(widget, LegacyOptions.deathMessages, Component.translatable("legacy.options.deathMessages"));
               break;
            case "hud_size":
               screen.addOption(widget, LegacyOptions.hudSize);
               break;
            case "lock_control_type_change":
               screen.addBooleanOption(widget, LegacyControlsOptions.lockControlTypeChange, Component.translatable("legacy.options.lockControlTypeChange"));
               break;
            case "control_type":
               screen.addOption(widget, LegacyOptions.selectedControlType);
               break;
            case "options_preset":
               screen.addOption(widget, LegacyOptions.optionsPreset);
               break;
            default:
               L4JAddons.LOGGER.warn("Unknown settings profile action {} for widget {}", action, widget.id());
         }
      } else {
         L4JAddons.LOGGER.warn("Missing settings profile action for widget {}", widget.id());
      }
   }

   private static void validateSettingType(RekindledMenuProfileDefinition.ScreenWidget widget) {
      String expected = expectedSettingType(widget.action());
      if (!expected.isEmpty() && !expected.equals(widget.type())) {
         L4JAddons.LOGGER
            .warn("Settings profile widget {} uses type {} for {} but expected {}", new Object[]{widget.id(), widget.type(), widget.action(), expected});
      }
   }

   private static String expectedSettingType(String action) {
      return switch (action) {
         case "split_screen_disabled", "bob_view", "visible_maps", "in_game_gamertags", "splitscreen_gamertags", "hints", "tooltips", "tooltip_boxes", "render_clouds", "bedrock_fog", "display_hud", "display_hand", "custom_skin_animation" -> "tick_box";
         case "sound_music", "sound_master", "legacy_gamma", "look_sensitivity", "difficulty", "autosave_interval", "game_sensitivity", "interface_sensitivity", "interface_opacity" -> "option";
         default -> "";
      };
   }
}
