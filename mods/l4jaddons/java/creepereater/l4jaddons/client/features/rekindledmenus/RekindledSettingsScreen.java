package creepereater.l4jaddons.client.features.rekindledmenus;

import com.mojang.blaze3d.platform.InputConstants;
import creepereater.l4jaddons.client.features.rekindledmenus.layout.RekindledLayout;
import creepereater.l4jaddons.client.features.rekindledmenus.profile.RekindledMenuProfile;
import creepereater.l4jaddons.client.features.rekindledmenus.profile.RekindledMenuProfileDefinition;
import creepereater.l4jaddons.client.features.rekindledmenus.profile.RekindledMenuProfiles;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.Difficulty;
import wily.factoryapi.base.client.FactoryGuiGraphics;
import wily.factoryapi.base.config.FactoryConfig;
import wily.factoryapi.base.config.FactoryConfigControl;
import wily.factoryapi.base.config.FactoryConfigDisplay;
import wily.factoryapi.base.config.FactoryConfig.StorageAccess;
import wily.legacy.client.CommonColor;
import wily.legacy.client.LegacyOptions;
import wily.legacy.client.screen.Legacy4JSettingsScreen;
import wily.legacy.client.screen.LegacyButton;
import wily.legacy.client.screen.LegacyConfigWidgets;
import wily.legacy.client.screen.LegacySliderButton;
import wily.legacy.client.screen.PanelVListScreen;
import wily.legacy.client.screen.RenderableVList;
import wily.legacy.client.screen.TickBox;
import wily.legacy.init.LegacyGameRules;
import wily.legacy.util.LegacySprites;

public final class RekindledSettingsScreen extends PanelVListScreen {
   private static final Component SPLIT_SCREEN = Component.translatable("l4jaddons.two_split_vertical");
   private static final Component VISIBLE_ON_MAPS = Component.translatable("l4jaddons.visible_on_maps");
   private final RekindledMenuProfileDefinition.ScreenProfile screenProfile;
   private final boolean showInfoBox;
   private final Map<LayoutElement, RekindledMenuProfileDefinition.ScreenWidget> profileWidgets = new IdentityHashMap<>();
   private Difficulty selectedDifficulty = Difficulty.EASY;

   public RekindledSettingsScreen(Screen parent) {
      this(parent, RekindledMenuProfiles.active());
   }

   public RekindledSettingsScreen(Screen parent, RekindledMenuProfile profile) {
      this(parent, profile, "settings", new RekindledMenuProfileDefinition.ScreenProfile(profile.settingsTitle(), profile.layout(), profile.settingsWidgets()));
   }

   public RekindledSettingsScreen(Screen parent, RekindledMenuProfile profile, String key) {
      this(parent, profile, key, profile.settingsScreen(key));
   }

   private RekindledSettingsScreen(Screen parent, RekindledMenuProfile profile, String key, RekindledMenuProfileDefinition.ScreenProfile screenProfile) {
      super(parent, screen -> screenProfile.layout().panel(screen), screenProfile.title());
      this.screenProfile = screenProfile;
      this.showInfoBox = screenProfile.widgets().stream().anyMatch(widget -> "difficulty".equals(widget.action()));
      profile.buildSettings(this, screenProfile);
   }

   public void addOption(FactoryConfig<?> option) {
      this.getRenderableVList().addRenderable(LegacyConfigWidgets.createWidget(option));
   }

   public void addOption(RekindledMenuProfileDefinition.ScreenWidget widget, FactoryConfig<?> option) {
      this.addProfileRenderable(widget, LegacyConfigWidgets.createWidget(option));
   }

   public <T> void addOption(RekindledMenuProfileDefinition.ScreenWidget widget, FactoryConfig<T> option, Component name) {
      this.addProfileRenderable(widget, LegacyConfigWidgets.createWidget(new RekindledSettingsScreen.NamedConfig(option, name)));
   }

   public void addDisabledSplitScreen(RekindledMenuProfileDefinition.ScreenWidget widget) {
      TickBox tickBox = new TickBox(0, 0, 200, false, value -> SPLIT_SCREEN, value -> null, value -> {});
      tickBox.active = false;
      this.addProfileRenderable(widget, tickBox);
   }

   public void addBooleanOption(RekindledMenuProfileDefinition.ScreenWidget widget, FactoryConfig<Boolean> option) {
      this.addBooleanOption(widget, option, Component.literal(widget.id()));
   }

   public void addBooleanOption(RekindledMenuProfileDefinition.ScreenWidget widget, FactoryConfig<Boolean> option, Component fallback) {
      TickBox tickBox = new TickBox(0, 0, 200, (Boolean)option.get(), value -> this.label(widget, fallback), value -> null, value -> {
         option.set(value.selected);
         option.save();
      }, option::get);
      this.addProfileRenderable(widget, tickBox);
   }

   public void addStaticTickBox(RekindledMenuProfileDefinition.ScreenWidget widget, boolean selected) {
      TickBox tickBox = new TickBox(0, 0, 200, selected, value -> this.label(widget), value -> null, value -> {});
      tickBox.active = false;
      this.addProfileRenderable(widget, tickBox);
   }

   public void addVisibleOnMaps(RekindledMenuProfileDefinition.ScreenWidget widget) {
      Minecraft minecraft = Minecraft.getInstance();
      this.addProfileRenderable(
         widget, new TickBox(0, 0, 200, this.visibleOnMapsValue(), value -> this.label(widget, VISIBLE_ON_MAPS), value -> null, tickBox -> {
            if (minecraft.player != null && minecraft.player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
               minecraft.player.connection.sendCommand("gamerule " + LegacyGameRules.GLOBAL_MAP_PLAYER_ICON.getId() + " " + tickBox.selected);
            }
         }, this::visibleOnMapsValue)
      );
   }

   private boolean visibleOnMapsValue() {
      Minecraft minecraft = Minecraft.getInstance();
      return minecraft.player == null || LegacyGameRules.getSidedBooleanGamerule(minecraft.player, LegacyGameRules.GLOBAL_MAP_PLAYER_ICON);
   }

   private Component label(RekindledMenuProfileDefinition.ScreenWidget widget) {
      return this.label(widget, Component.translatable("l4jaddons.menu." + widget.id()));
   }

   private Component label(RekindledMenuProfileDefinition.ScreenWidget widget, Component fallback) {
      return widget.label().getString().isBlank() ? fallback : widget.label();
   }

   public void addDifficulty(RekindledMenuProfileDefinition.ScreenWidget widget) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level != null && minecraft.player != null) {
         this.selectedDifficulty = minecraft.level.getDifficulty();
         LegacySliderButton<Difficulty> button = new LegacySliderButton<>(
            0,
            0,
            230,
            16,
            slider -> slider.getDefaultMessage(Component.translatable("options.difficulty"), RekindledDifficulty.name((Difficulty)slider.getObjectValue())),
            slider -> Tooltip.create(RekindledDifficulty.info((Difficulty)slider.getObjectValue())),
            minecraft.level.getDifficulty(),
            () -> Arrays.asList(Difficulty.values()),
            slider -> {
               this.selectedDifficulty = (Difficulty)slider.getObjectValue();
               if (minecraft.player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
                  minecraft.player.connection.sendCommand("difficulty " + ((Difficulty)slider.getObjectValue()).getSerializedName());
               }
            },
            () -> minecraft.level.getDifficulty()
         );
         button.active = minecraft.player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
         this.addProfileRenderable(widget, button);
      } else {
         if (widget == null) {
            this.addOption(LegacyOptions.createWorldDifficulty);
         } else {
            this.addOption(widget, LegacyOptions.createWorldDifficulty);
         }
      }
   }

   public void renderableVListInit() {
      this.applyLayout(true);
   }

   public void initRenderableVListEntry(RenderableVList list, Renderable renderable) {
      if (renderable instanceof AbstractWidget widget) {
         widget.setWidth(list.listWidth);
      }

      RekindledLayout layout = this.screenProfile.layout();
      if (renderable instanceof LegacySliderButton<?> slider) {
         slider.setHeight(layout.row());
      } else if (renderable instanceof LegacyButton button) {
         button.setHeight(layout.row());
      } else if (renderable instanceof TickBox tickBox) {
         tickBox.updateHeight();
         tickBox.setHeight(layout.smallRow());
      }
   }

   public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
      this.applyLayout(false);
      super.extractRenderState(graphics, mouseX, mouseY, delta);
      if (this.showInfoBox) {
         this.renderInfoBox(graphics);
      }
   }

   public boolean keyPressed(KeyEvent event) {
      if (event.key() == InputConstants.KEY_O) {
         this.minecraft.gui.setScreen(new Legacy4JSettingsScreen(this));
         return true;
      } else {
         return super.keyPressed(event);
      }
   }

   private void applyLayout(boolean force) {
      RekindledLayout layout = this.screenProfile.layout();
      layout.applyPanel(this, this.panel);
      if (force) {
         this.getRenderableVList().layoutSpacing(item -> layout.spacing()).init(this.panel.x, this.panel.y, this.panel.width, 0);
      }

      this.repositionRenderableVList(layout);
   }

   private void repositionRenderableVList(RekindledLayout layout) {
      RenderableVList list = this.getRenderableVList();
      list.listWidth = this.panel.width;
      list.listHeight = this.panel.height;
      int y = 0;

      for (Renderable renderable : list.renderables) {
         this.initRenderableVListEntry(list, renderable);
         if (renderable instanceof LayoutElement element) {
            RekindledMenuProfileDefinition.ScreenWidget profileWidget = this.profileWidgets.get(element);
            if (profileWidget == null) {
               int rowHeight = renderable instanceof TickBox
                  ? layout.smallRow()
                  : (!(renderable instanceof LegacyButton) && !(renderable instanceof LegacySliderButton) ? element.getHeight() : layout.row());
               element.setX(this.panel.x + layout.padding());
               element.setY(this.panel.y + layout.padding() + y);
               y += rowHeight + layout.spacing();
               if (renderable instanceof AbstractWidget widget) {
                  widget.setWidth(this.panel.width - layout.padding() * 2);
               }
            } else {
               element.setX(this.panel.x + profileWidget.x());
               element.setY(this.panel.y + profileWidget.y());
               if (renderable instanceof AbstractWidget widget) {
                  widget.setRectangle(profileWidget.width(), profileWidget.height(), this.panel.x + profileWidget.x(), this.panel.y + profileWidget.y());
               }
            }
         }
      }
   }

   private void addProfileRenderable(RekindledMenuProfileDefinition.ScreenWidget widget, Renderable renderable) {
      if (widget != null && renderable instanceof LayoutElement element) {
         this.profileWidgets.put(element, widget);
      }

      this.getRenderableVList().addRenderable(renderable);
   }

   private void renderInfoBox(GuiGraphicsExtractor graphics) {
      int boxWidth = Math.max(40, Math.min(342, this.width - 30));
      int boxHeight = 64;
      int x = (this.width - boxWidth) / 2;
      int y = Math.min(this.height - boxHeight - 20, this.panel.y + this.panel.height + 8);
      FactoryGuiGraphics.of(graphics).blitSprite(LegacySprites.POINTER_PANEL, x, y, boxWidth, boxHeight);
      List<FormattedCharSequence> lines = this.font.split(RekindledDifficulty.info(this.selectedDifficulty), boxWidth - 16);

      for (int i = 0; i < Math.min(lines.size(), 4); i++) {
         graphics.text(this.font, lines.get(i), x + 8, y + 8 + i * 10, (Integer)CommonColor.TIP_TEXT.get(), false);
      }
   }

   private record NamedConfig<T>(FactoryConfig<T> config, Component name) implements FactoryConfig<T> {
      public String getKey() {
         return this.config.getKey();
      }

      public T defaultValue() {
         return (T)this.config.defaultValue();
      }

      public FactoryConfigControl<T> control() {
         return this.config.control();
      }

      public StorageAccess getStorageAccess() {
         return this.config.getStorageAccess();
      }

      public FactoryConfigDisplay<T> getDisplay() {
         return new RekindledSettingsScreen.NamedDisplay<>(this.config.getDisplay(), this.name);
      }

      public T get() {
         return (T)this.config.get();
      }

      public void set(T value) {
         this.config.set(value);
      }
   }

   private record NamedDisplay<T>(FactoryConfigDisplay<T> display, Component name) implements FactoryConfigDisplay<T> {
      public Function<T, Component> tooltip() {
         return this.display.tooltip();
      }

      public BiFunction<Component, T, Component> captionFunction() {
         return this.display.captionFunction();
      }

      public Function<T, Component> valueToComponent() {
         return this.display.valueToComponent();
      }

      public BiFunction<FactoryConfigDisplay<T>, T, Component> messageFunction() {
         return this.display.messageFunction();
      }
   }
}
