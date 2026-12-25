package creepereater.l4jaddons.client.mixin.addonoptions;

import creepereater.l4jaddons.client.config.L4JAddonsConfig;
import creepereater.l4jaddons.client.config.LegacyUiProfile;
import creepereater.l4jaddons.client.features.addonoptions.LegacyUiProfileWarning;
import creepereater.l4jaddons.config.L4JAddonsCommonConfig;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import wily.factoryapi.base.client.FactoryConfigWidgets;
import wily.factoryapi.base.config.FactoryConfig;
import wily.factoryapi.base.config.FactoryConfigDisplay;
import wily.legacy.client.screen.LegacyConfigWidgets;
import wily.legacy.client.screen.LegacySliderButton;
import wily.legacy.client.screen.OptionsScreen;
import wily.legacy.client.screen.RenderableVList;
import wily.legacy.client.screen.OptionsScreen.Section;

@Mixin({Section.class})
abstract class OptionsScreenSectionMixin {
   @Shadow
   @Final
   public static Section GAME_OPTIONS;
   @Shadow
   @Final
   public static Section ADVANCED_GAME_OPTIONS;
   @Shadow
   @Final
   public static Section ADVANCED_GRAPHICS;
   @Shadow
   @Final
   public static Section USER_INTERFACE;
   @Shadow
   @Final
   public static Section ADVANCED_USER_INTERFACE;

   @Inject(
      method = {"<clinit>"},
      at = {@At("TAIL")}
   )
   private static void l4jaddons$addAddonOptions(CallbackInfo ci) {
      moveElement(GAME_OPTIONS, 2, 0);
      moveElement(USER_INTERFACE, 1, 0);
      moveElement(ADVANCED_USER_INTERFACE, 1, 0);
      addAtTop(ADVANCED_GAME_OPTIONS, OptionsScreenSectionMixin::addGameplayOptions);
      addAtTop(
         ADVANCED_GRAPHICS,
         screen -> screen.getRenderableVList()
            .addOptionsCategory(
               Component.translatable("l4jaddons.options.category.graphics"),
               new FactoryConfig[]{L4JAddonsConfig.TU1_SKY, L4JAddonsConfig.OLD_GLASS_RENDERING, L4JAddonsConfig.TWO_D_HEADS}
            )
      );
      addAtTop(ADVANCED_USER_INTERFACE, OptionsScreenSectionMixin::addUserInterfaceOptions);
   }

   private static void addGameplayOptions(OptionsScreen screen) {
      RenderableVList list = screen.getRenderableVList();
      list.addCategory(Component.translatable("l4jaddons.options.category.gameplay"));
      addSyncedOption(list, L4JAddonsCommonConfig.LAVA_SPAWN_PROTECTION);
      addSyncedOption(list, L4JAddonsCommonConfig.OAK_BOAT);
      addSyncedOption(list, L4JAddonsCommonConfig.STARTER_MAP_OPEN);
   }

   private static void addUserInterfaceOptions(OptionsScreen screen) {
      RenderableVList list = screen.getRenderableVList();
      list.addCategory(Component.translatable("l4jaddons.options.category.user_interface"));
      list.addOptions(new FactoryConfig[]{L4JAddonsConfig.ACHIEVEMENT_TOAST});
      list.addRenderable(createLegacyUiProfileWidget(screen));
      list.addOptions(
         new FactoryConfig[]{
            L4JAddonsConfig.CONTROLLER_KEYBOARD,
            L4JAddonsConfig.CONTROLLER_DIAGRAM,
            L4JAddonsConfig.LEGACY_CONTROLS,
            L4JAddonsConfig.LEGACY_POTION_CREATIVE_STORAGE
         }
      );
   }

   private static LegacySliderButton<LegacyUiProfile> createLegacyUiProfileWidget(final OptionsScreen screen) {
      FactoryConfigDisplay<LegacyUiProfile> display = L4JAddonsConfig.LEGACY_UI_PROFILE.getDisplay();
      return new LegacySliderButton<LegacyUiProfile>(
         0,
         0,
         0,
         16,
         button -> display.getMessage((LegacyUiProfile)button.getObjectValue()),
         button -> tooltip(display, button),
         LegacyUiProfileWarning.value(),
         () -> List.of(LegacyUiProfile.values()),
         OptionsScreenSectionMixin::setLegacyUiProfile,
         LegacyUiProfileWarning::value
      ) {
         public void setFocused(boolean focused) {
            boolean leaving = this.isFocused() && !focused;
            super.setFocused(focused);
            if (leaving) {
               LegacyUiProfileWarning.tryShow(screen);
            }
         }
      };
   }

   private static Tooltip tooltip(FactoryConfigDisplay<LegacyUiProfile> display, LegacySliderButton<LegacyUiProfile> button) {
      return FactoryConfigWidgets.getCachedTooltip((Component)display.tooltip().apply((LegacyUiProfile)button.getObjectValue()));
   }

   private static void setLegacyUiProfile(LegacySliderButton<LegacyUiProfile> button) {
      LegacyUiProfileWarning.select((LegacyUiProfile)button.getObjectValue());
      button.updateMessage();
   }

   private static <T> void addSyncedOption(RenderableVList list, FactoryConfig<T> config) {
      list.addRenderable(LegacyConfigWidgets.createWidget(config, 0, 0, 0, value -> config.sync()));
   }

   private static void addAtTop(Section section, Consumer<OptionsScreen> element) {
      section.elements().add(0, element);
   }

   private static void moveElement(Section section, int from, int to) {
      List<Consumer<OptionsScreen>> elements = section.elements();
      if (from < elements.size()) {
         elements.add(to, elements.remove(from));
      }
   }
}
