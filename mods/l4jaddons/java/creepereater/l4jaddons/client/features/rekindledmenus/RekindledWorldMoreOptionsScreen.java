package creepereater.l4jaddons.client.features.rekindledmenus;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState.WorldTypeEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import wily.factoryapi.base.Bearer;
import wily.factoryapi.base.client.FactoryGuiGraphics;
import wily.factoryapi.base.client.UIAccessor;
import wily.legacy.client.CommonColor;
import wily.legacy.client.screen.LoadSaveScreen;
import wily.legacy.client.screen.Panel;
import wily.legacy.client.screen.TickBox;
import wily.legacy.util.LegacySprites;
import wily.legacy.util.client.LegacyRenderUtil;

public final class RekindledWorldMoreOptionsScreen extends Screen {
   private static final int PANEL_WIDTH = 224;
   private static final int EDIT_PANEL_HEIGHT = 96;
   private static final int CREATE_PANEL_HEIGHT = 166;
   private static final int TOOLTIP_HEIGHT = 69;
   private static final int PANEL_GAP = 6;
   private final Screen parent;
   private final LoadSaveScreen loadParent;
   private final WorldCreationUiState uiState;
   private final Panel panel;
   private final List<RekindledWorldMoreOptionsScreen.Option> options = new ArrayList<>();
   private boolean pvp = true;
   private boolean trustPlayers;
   private boolean fireSpreads = true;
   private boolean tntExplodes = true;
   private boolean hostPrivileges;
   private boolean generateStructures;
   private boolean superflatWorld;
   private boolean superflatChanged;
   private boolean bonusChest;
   private int tooltipX;
   private int tooltipY;
   private int tooltipWidth;
   private int tooltipHeight;

   public RekindledWorldMoreOptionsScreen(LoadSaveScreen parent) {
      super(Component.translatable("createWorld.tab.more.title"));
      this.parent = parent;
      this.loadParent = parent;
      this.uiState = null;
      this.panel = Panel.createPanel(this, p -> {});
      this.trustPlayers = parent.trustPlayers;
      this.hostPrivileges = parent.hostPrivileges;
      this.applyToParent();
   }

   public RekindledWorldMoreOptionsScreen(Screen parent, WorldCreationUiState uiState) {
      super(Component.translatable("createWorld.tab.more.title"));
      this.parent = parent;
      this.loadParent = null;
      this.uiState = uiState;
      this.panel = Panel.createPanel(this, p -> {});
      this.trustPlayers = this.createTrustPlayers();
      this.hostPrivileges = uiState.isAllowCommands();
      this.generateStructures = uiState.isGenerateStructures();
      this.superflatWorld = this.isPreset(WorldPresets.FLAT);
      this.bonusChest = uiState.isBonusChest();
      this.applyToParent();
   }

   protected void init() {
      this.clearWidgets();
      this.panel.init();
      this.addRenderableOnly(this.panel);
      this.options.clear();
      this.addOption(
         Component.translatable("gamerule.minecraft.pvp"), this.pvp, value -> this.pvp = value, Component.translatable("gamerule.minecraft.pvp.description")
      );
      this.addOption(
         Component.translatable("legacy.menu.selectWorld.trust_players"),
         this.trustPlayers,
         value -> this.trustPlayers = value,
         Component.translatable("legacy.menu.selectWorld.trust_players.description")
      );
      this.addOption(
         Component.translatable("legacy.gamerule.fire_spreads"),
         this.fireSpreads,
         value -> this.fireSpreads = value,
         Component.translatable("gamerule.doFireTick.description")
      );
      this.addOption(
         Component.translatable("legacy.gamerule.tnt_explodes"),
         this.tntExplodes,
         value -> this.tntExplodes = value,
         Component.translatable("gamerule.minecraft.tnt_explodes.description")
      );
      this.addOption(
         Component.translatable("legacy.menu.hostPrivileges"),
         this.hostPrivileges,
         value -> this.hostPrivileges = value,
         Component.translatable("legacy.menu.hostPrivileges.info")
      );
      if (this.isCreateWorld()) {
         this.addOption(
            Component.translatable("selectWorld.mapFeatures"),
            this.generateStructures,
            value -> this.generateStructures = value,
            Component.translatable("selectWorld.mapFeatures.info")
         );
         this.addOption(
            Component.translatable("legacy.menu.selectWorld.superflat_world"),
            this.superflatWorld,
            this::setSuperflatWorld,
            Component.translatable("legacy.menu.selectWorld.mapType.flat.description")
         );
         this.addOption(
            Component.translatable("selectWorld.bonusItems"),
            this.bonusChest,
            value -> this.bonusChest = value,
            Component.translatable("legacy.menu.selectWorld.bonusItems.description")
         );
      }

      if (!this.options.isEmpty()) {
         this.setInitialFocus(this.options.get(0).box);
      }

      this.applyLayout();
   }

   private void addOption(Component label, boolean selected, Consumer<Boolean> setter, Component tooltip) {
      TickBox box = new TickBox(0, 0, 200, selected, value -> label, value -> null, tickBox -> {
         setter.accept(tickBox.selected);
         this.applyToParent();
      });
      this.addRenderableWidget(box);
      this.options.add(new RekindledWorldMoreOptionsScreen.Option(box, tooltip));
   }

   private void applyToParent() {
      if (this.loadParent != null) {
         this.loadParent.trustPlayers = this.trustPlayers;
         this.loadParent.hostPrivileges = this.hostPrivileges;
         this.loadParent.applyGameRules = (rulesx, server) -> {
            rulesx.set(GameRules.PVP, this.pvp, server);
            rulesx.set(GameRules.FIRE_SPREAD_RADIUS_AROUND_PLAYER, this.fireSpreads ? 128 : 0, server);
            rulesx.set(GameRules.TNT_EXPLODES, this.tntExplodes, server);
         };
      } else if (this.uiState != null) {
         GameRules rules = this.uiState.getGameRules();
         rules.set(GameRules.PVP, this.pvp, null);
         rules.set(GameRules.FIRE_SPREAD_RADIUS_AROUND_PLAYER, this.fireSpreads ? 128 : 0, null);
         rules.set(GameRules.TNT_EXPLODES, this.tntExplodes, null);
         this.uiState.setGameRules(rules);
         this.uiState.setAllowCommands(this.hostPrivileges);
         this.uiState.setGenerateStructures(this.generateStructures);
         this.uiState.setBonusChest(this.bonusChest);
         if (this.superflatChanged) {
            this.setPreset(this.superflatWorld ? WorldPresets.FLAT : WorldPresets.NORMAL);
         }

         this.applyCreateTrustPlayers();
      }
   }

   private void setSuperflatWorld(boolean value) {
      if (this.superflatWorld != value) {
         this.superflatWorld = value;
         this.superflatChanged = true;
      }
   }

   private boolean createTrustPlayers() {
      Bearer<Boolean> bearer = this.trustPlayersBearer();
      return bearer == null ? true : (Boolean)bearer.get();
   }

   private void applyCreateTrustPlayers() {
      Bearer<Boolean> bearer = this.trustPlayersBearer();
      if (bearer != null) {
         bearer.set(this.trustPlayers);
      }
   }

   private Bearer<Boolean> trustPlayersBearer() {
      try {
         Field field = this.parent.getClass().getDeclaredField("trustPlayers");
         field.setAccessible(true);
         if (field.get(this.parent) instanceof Bearer<?> bearer) {
            return bearer.secureCast(Boolean.class);
         }
      } catch (ReflectiveOperationException var4) {
      }

      return null;
   }

   private boolean isPreset(ResourceKey<WorldPreset> preset) {
      return this.uiState != null && this.uiState.getWorldType().preset().is(preset);
   }

   private void setPreset(ResourceKey<WorldPreset> preset) {
      WorldTypeEntry entry = this.preset(preset);
      if (entry != null) {
         this.uiState.setWorldType(entry);
      }
   }

   private WorldTypeEntry preset(ResourceKey<WorldPreset> preset) {
      for (WorldTypeEntry entry : this.uiState.getNormalPresetList()) {
         if (entry.preset().is(preset)) {
            return entry;
         }
      }

      for (WorldTypeEntry entryx : this.uiState.getAltPresetList()) {
         if (entryx.preset().is(preset)) {
            return entryx;
         }
      }

      return null;
   }

   private boolean isCreateWorld() {
      return this.uiState != null;
   }

   private int panelHeight() {
      return this.isCreateWorld() ? 166 : 96;
   }

   private int optionY(int index) {
      return this.isCreateWorld() && index >= 5 ? 107 + (index - 5) * 17 : 6 + index * 17;
   }

   public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
      this.applyLayout();
      LegacyRenderUtil.renderDefaultBackground(UIAccessor.of(this), graphics, false);
      super.extractRenderState(graphics, mouseX, mouseY, delta);
      this.renderWorldOptions(graphics);
      this.renderTooltip(graphics);
   }

   private void renderWorldOptions(GuiGraphicsExtractor graphics) {
      if (this.isCreateWorld()) {
         int labelX = this.panel.x + 12;
         int labelY = this.panel.y + 93;
         int boxX = this.panel.x + 9;
         int boxY = this.panel.y + 102;
         int boxWidth = Math.max(1, this.panel.width - 18);
         int boxHeight = 56;
         graphics.text(this.font, Component.translatable("createWorld.tab.world.title"), labelX, labelY, -12566464, false);
         graphics.fill(boxX, boxY, boxX + boxWidth, boxY + 1, -10461088);
         graphics.fill(boxX, boxY + boxHeight - 1, boxX + boxWidth, boxY + boxHeight, -10461088);
         graphics.fill(boxX, boxY, boxX + 1, boxY + boxHeight, -10461088);
         graphics.fill(boxX + boxWidth - 1, boxY, boxX + boxWidth, boxY + boxHeight, -10461088);
      }
   }

   private void renderTooltip(GuiGraphicsExtractor graphics) {
      FactoryGuiGraphics.of(graphics).blitSprite(LegacySprites.POINTER_PANEL, this.tooltipX, this.tooltipY, this.tooltipWidth, this.tooltipHeight);
      Component text = this.focusedTooltip();
      List<FormattedCharSequence> lines = this.font.split(text, this.tooltipWidth - 10);
      int count = Math.min(5, lines.size());

      for (int i = 0; i < count; i++) {
         graphics.text(this.font, lines.get(i), this.tooltipX + 5, this.tooltipY + 6 + i * 12, (Integer)CommonColor.TIP_TEXT.get(), false);
      }
   }

   private Component focusedTooltip() {
      for (RekindledWorldMoreOptionsScreen.Option option : this.options) {
         if (option.box.isHoveredOrFocused()) {
            return option.tooltip;
         }
      }

      return (Component)(this.options.isEmpty() ? Component.empty() : this.options.get(0).tooltip);
   }

   public void onClose() {
      Minecraft.getInstance().gui.setScreen(this.parent);
   }

   private void applyLayout() {
      int panelWidth = 224;
      int panelHeight = this.panelHeight();
      int x = (this.width - panelWidth) / 2;
      int y = (this.height - (panelHeight + 6 + 69)) / 2 + 8;
      this.panel.appearance(LegacySprites.PANEL, panelWidth, panelHeight);
      this.panel.pos(x, y);

      for (int i = 0; i < this.options.size(); i++) {
         TickBox box = this.options.get(i).box;
         box.setRectangle(this.panel.width - 24, 10, this.panel.x + 12, this.panel.y + this.optionY(i));
         box.updateHeight();
      }

      this.tooltipX = this.panel.x;
      this.tooltipY = this.panel.y + this.panel.height + 6;
      this.tooltipWidth = Math.max(40, this.panel.width);
      this.tooltipHeight = 69;
   }

   private record Option(TickBox box, Component tooltip) {
   }
}
