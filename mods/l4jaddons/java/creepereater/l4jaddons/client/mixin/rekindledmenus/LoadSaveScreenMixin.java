package creepereater.l4jaddons.client.mixin.rekindledmenus;

import creepereater.l4jaddons.client.features.rekindledmenus.RekindledDifficulty;
import creepereater.l4jaddons.client.features.rekindledmenus.RekindledMenus;
import creepereater.l4jaddons.client.features.rekindledmenus.RekindledWorldMoreOptionsScreen;
import creepereater.l4jaddons.client.features.rekindledmenus.layout.RekindledLayout;
import creepereater.l4jaddons.client.features.rekindledmenus.profile.RekindledMenuProfiles;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.OptionalLong;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.FaviconTexture;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelSummary;
import net.minecraft.world.level.storage.LevelStorageSource.LevelStorageAccess;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import wily.factoryapi.base.client.FactoryGuiGraphics;
import wily.factoryapi.base.client.UIAccessor;
import wily.legacy.client.CommonColor;
import wily.legacy.client.screen.LegacyButton;
import wily.legacy.client.screen.LegacySliderButton;
import wily.legacy.client.screen.LoadSaveScreen;
import wily.legacy.client.screen.Panel;
import wily.legacy.client.screen.SaveRenderableList;
import wily.legacy.client.screen.TickBox;
import wily.legacy.util.LegacySprites;
import wily.legacy.util.client.LegacyRenderUtil;

@Mixin(
   value = {LoadSaveScreen.class},
   priority = 910
)
public abstract class LoadSaveScreenMixin extends Screen {
   @Unique
   private static final RekindledLayout L4JADDONS$LAYOUT = new RekindledLayout(150, 190, 135, 18, 7, 5, 10, 14);
   @Unique
   private static final RekindledLayout L4JADDONS$TU1_LAYOUT = new RekindledLayout(150, 224, 155, 20, 7, 5, 10, 14);
   @Unique
   private static final RekindledLayout L4JADDONS$FRIENDS_LAYOUT = new RekindledLayout(150, 224, 181, 46, 7, 5, 10, 14);
   @Unique
   private static final RekindledLayout L4JADDONS$TU5_LAYOUT = new RekindledLayout(150, 224, 221, 37, 7, 5, 10, 14);
   @Shadow
   @Final
   public LevelSummary summary;
   @Shadow
   @Final
   protected LevelStorageAccess access;
   @Shadow
   protected Difficulty difficulty;
   @Shadow
   @Final
   protected TickBox onlineTickBox;
   @Shadow
   @Final
   protected LegacySliderButton<GameType> gameTypeSlider;
   @Unique
   private TickBox l4jaddons$inviteTickBox;
   @Unique
   private TickBox l4jaddons$friendsTickBox;
   @Unique
   private LegacySliderButton<Difficulty> l4jaddons$difficultyButton;
   @Unique
   private LegacyButton l4jaddons$moreOptionsButton;
   @Unique
   private LegacyButton l4jaddons$loadButton;
   @Unique
   private String l4jaddons$seedText = "Seed: ";

   protected LoadSaveScreenMixin(Component title) {
      super(title);
   }

   @Shadow
   public abstract void onLoad();

   @Inject(
      method = {"init"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void l4jaddons$init(CallbackInfo ci) {
      if (RekindledMenus.active()) {
         ci.cancel();
         this.clearWidgets();
         Panel panel = this.l4jaddons$panel();
         panel.init();
         this.addRenderableOnly(panel);
         this.onlineTickBox.selected = false;
         this.onlineTickBox.active = !this.l4jaddons$usesTu5Layout();
         this.l4jaddons$inviteTickBox = this.l4jaddons$disabledTickBox(Component.translatable("legacy.menu.online.invite_only"));
         this.l4jaddons$friendsTickBox = this.l4jaddons$disabledTickBox(
            Component.translatable("legacy.menu.online.allow_friends_of_friends"), this.l4jaddons$usesCheckedFriendsLayout()
         );
         this.l4jaddons$seedText = this.l4jaddons$loadSeedText();
         this.l4jaddons$difficultyButton = new LegacySliderButton<>(
            0,
            0,
            1,
            1,
            slider -> slider.getDefaultMessage(Component.translatable("options.difficulty"), RekindledDifficulty.name((Difficulty)slider.getObjectValue())),
            slider -> Tooltip.create(RekindledDifficulty.info((Difficulty)slider.getObjectValue())),
            this.difficulty,
            () -> Arrays.asList(Difficulty.values()),
            slider -> this.difficulty = (Difficulty)slider.getObjectValue()
         );
         this.l4jaddons$moreOptionsButton = new LegacyButton(
            0,
            0,
            1,
            1,
            Component.translatable("createWorld.tab.more.title"),
            button -> Minecraft.getInstance().gui.setScreen(new RekindledWorldMoreOptionsScreen((LoadSaveScreen)(Object)this))
         );
         this.l4jaddons$loadButton = new LegacyButton(0, 0, 1, 1, Component.translatable("legacy.menu.load_save.load"), button -> this.onLoad());
         this.l4jaddons$addWidget(this.onlineTickBox);
         this.l4jaddons$addWidget(this.l4jaddons$inviteTickBox);
         if (this.l4jaddons$usesFriendsLayout()) {
            this.l4jaddons$addWidget(this.l4jaddons$friendsTickBox);
         }

         if (this.l4jaddons$usesTu5Layout()) {
            this.l4jaddons$addWidget(this.gameTypeSlider);
         }

         this.l4jaddons$addWidget(this.l4jaddons$difficultyButton);
         if (this.l4jaddons$usesTu5Layout()) {
            this.l4jaddons$addWidget(this.l4jaddons$moreOptionsButton);
         }

         this.l4jaddons$addWidget(this.l4jaddons$loadButton);
         this.setInitialFocus(this.l4jaddons$loadButton);
         this.l4jaddons$applyLayout();
      }
   }

   @Inject(
      method = {"extractRenderState"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void l4jaddons$extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      if (RekindledMenus.active()) {
         ci.cancel();
         this.onlineTickBox.updateValue();
         this.l4jaddons$applyLayout();
         LegacyRenderUtil.renderDefaultBackground(UIAccessor.of(this), graphics, false);
         super.extractRenderState(graphics, mouseX, mouseY, delta);
         this.l4jaddons$renderSaveHeader(graphics);
      }
   }

   @Unique
   private void l4jaddons$applyLayout() {
      if (RekindledMenus.active()) {
         Panel panel = this.l4jaddons$panel();
         this.l4jaddons$layout().applyPanel(this, panel);
         if (this.l4jaddons$usesTu5Layout()) {
            int x = panel.x + 12;
            this.l4jaddons$place(this.onlineTickBox, x, panel.y + 63, 200, 10);
            this.l4jaddons$place(this.l4jaddons$inviteTickBox, x, panel.y + 82, 200, 10);
            this.l4jaddons$place(this.l4jaddons$friendsTickBox, x, panel.y + 101, 200, 10);
            this.l4jaddons$place(this.gameTypeSlider, x, panel.y + 118, 200, 20);
            this.l4jaddons$place(this.l4jaddons$difficultyButton, x, panel.y + 144, 200, 16);
            this.l4jaddons$place(this.l4jaddons$moreOptionsButton, x, panel.y + 165, 200, 20);
            this.l4jaddons$place(this.l4jaddons$loadButton, x, panel.y + 190, 200, 20);
         } else if (this.l4jaddons$usesFriendsLayout()) {
            int x = panel.x + 12;
            this.l4jaddons$place(this.onlineTickBox, x, panel.y + 64, 200, 10);
            this.l4jaddons$place(this.l4jaddons$inviteTickBox, x, panel.y + 83, 200, 10);
            this.l4jaddons$place(this.l4jaddons$friendsTickBox, x, panel.y + 102, 200, 10);
            this.l4jaddons$place(this.l4jaddons$difficultyButton, x, panel.y + 121, 200, 16);
            this.l4jaddons$place(this.l4jaddons$loadButton, x, panel.y + 148, 200, 20);
         } else if (this.l4jaddons$usesTu1Layout()) {
            int x = panel.x + 12;
            this.l4jaddons$place(this.onlineTickBox, x, panel.y + 55, 206, 10);
            this.l4jaddons$place(this.l4jaddons$inviteTickBox, x, panel.y + 74, 206, 10);
            this.l4jaddons$place(this.l4jaddons$difficultyButton, x, panel.y + 96, 200, 16);
            this.l4jaddons$place(this.l4jaddons$loadButton, x, panel.y + 122, 200, 20);
         } else {
            int x = panel.x + 11;
            this.l4jaddons$place(this.onlineTickBox, x, panel.y + 50, 199, 10);
            this.l4jaddons$place(this.l4jaddons$inviteTickBox, x, panel.y + 67, 199, 10);
            this.l4jaddons$place(this.l4jaddons$difficultyButton, x, panel.y + 89, 199, 15);
            this.l4jaddons$place(this.l4jaddons$loadButton, x, panel.y + 114, 199, 18);
         }

         this.onlineTickBox.updateHeight();
         this.l4jaddons$inviteTickBox.updateHeight();
         if (this.l4jaddons$friendsTickBox != null) {
            this.l4jaddons$friendsTickBox.updateHeight();
         }

         if (this.l4jaddons$usesTu5Layout()) {
            this.gameTypeSlider.updateMessage();
         }
      }
   }

   @Unique
   private void l4jaddons$renderSaveHeader(GuiGraphicsExtractor graphics) {
      Panel panel = this.l4jaddons$panel();
      boolean wideLayout = this.l4jaddons$usesWideHeaderLayout();
      int iconX = panel.x + 12;
      int iconY = panel.y + 10;
      int iconSize = 30;
      int nameX = panel.x + 50;
      int nameY = panel.y + 22;
      FactoryGuiGraphics.of(graphics).blitSprite(LegacySprites.SQUARE_ENTITY_PANEL, iconX - 1, iconY - 1, iconSize + 2, iconSize + 2);
      Identifier icon = this.l4jaddons$saveIcon();
      graphics.blit(RenderPipelines.GUI_TEXTURED, icon, iconX, iconY, 0.0F, 0.0F, iconSize, iconSize, 64, 64, 64, 64);
      if (!this.l4jaddons$usesTu5Layout()) {
         graphics.text(this.font, this.summary.getLevelName(), nameX, nameY, (Integer)CommonColor.GRAY_TEXT.get(), false);
      }

      if (this.l4jaddons$usesTu5Layout()) {
         graphics.text(this.font, this.summary.getLevelName(), nameX, nameY - 9, (Integer)CommonColor.GRAY_TEXT.get(), false);
         this.l4jaddons$renderMode(graphics);
      }

      if (this.l4jaddons$usesFriendsLayout()) {
         this.l4jaddons$renderSeed(graphics);
      }
   }

   @Unique
   private void l4jaddons$renderMode(GuiGraphicsExtractor graphics) {
      int modeX = this.panelTextX() - 16;
      int modeY = this.panelTextY() + 3;
      String text = "Created in " + this.l4jaddons$gameModeName() + " Mode";
      graphics.text(this.font, text, modeX, modeY, (Integer)CommonColor.GRAY_TEXT.get(), false);
   }

   @Unique
   private int panelTextX() {
      Panel panel = this.l4jaddons$panel();
      return panel.x + (this.l4jaddons$usesWideHeaderLayout() ? 66 : 46);
   }

   @Unique
   private int panelTextY() {
      Panel panel = this.l4jaddons$panel();
      return panel.y + (this.l4jaddons$usesWideHeaderLayout() ? 28 : 18);
   }

   @Unique
   private String l4jaddons$gameModeName() {
      GameType mode = this.summary.getGameMode();

      return switch (mode) {
         case CREATIVE -> "Creative";
         case ADVENTURE -> "Adventure";
         case SPECTATOR -> "Spectator";
         default -> "Survival";
      };
   }

   @Unique
   private void l4jaddons$renderSeed(GuiGraphicsExtractor graphics) {
      int seedX = this.onlineTickBox.getX() + 2;
      int seedY = this.onlineTickBox.getY() - 14;
      graphics.text(this.font, this.l4jaddons$seedText, seedX, seedY, (Integer)CommonColor.GRAY_TEXT.get(), false);
   }

   @Unique
   private RekindledLayout l4jaddons$layout() {
      if (this.l4jaddons$usesTu5Layout()) {
         return L4JADDONS$TU5_LAYOUT;
      } else if (this.l4jaddons$usesFriendsLayout()) {
         return L4JADDONS$FRIENDS_LAYOUT;
      } else {
         return this.l4jaddons$usesTu1Layout() ? L4JADDONS$TU1_LAYOUT : L4JADDONS$LAYOUT;
      }
   }

   @Unique
   private boolean l4jaddons$usesTu1Layout() {
      String version = RekindledMenuProfiles.active().version().getSerializedName();
      return version.equals("tu1") || version.equals("tu2");
   }

   @Unique
   private boolean l4jaddons$usesFriendsLayout() {
      String version = RekindledMenuProfiles.active().version().getSerializedName();
      return version.equals("tu3")
         || version.equals("tu4")
         || version.equals("tu5")
         || version.equals("tu6")
         || version.equals("tu7")
         || version.equals("tu8")
         || version.equals("tu9");
   }

   @Unique
   private boolean l4jaddons$usesCheckedFriendsLayout() {
      String version = RekindledMenuProfiles.active().version().getSerializedName();
      return version.equals("tu3") || version.equals("tu4");
   }

   @Unique
   private boolean l4jaddons$usesTu5Layout() {
      String version = RekindledMenuProfiles.active().version().getSerializedName();
      return version.equals("tu5") || version.equals("tu6") || version.equals("tu7") || version.equals("tu8") || version.equals("tu9");
   }

   @Unique
   private boolean l4jaddons$usesWideHeaderLayout() {
      return this.l4jaddons$usesTu1Layout() || this.l4jaddons$usesFriendsLayout();
   }

   @Unique
   private String l4jaddons$loadSeedText() {
      OptionalLong seed = this.l4jaddons$loadSeed();
      return seed.isPresent() ? "Seed: " + seed.getAsLong() : "Seed: ";
   }

   @Unique
   private OptionalLong l4jaddons$loadSeed() {
      try {
         OptionalLong seed = this.l4jaddons$loadWorldGenSeed();
         return seed.isPresent() ? seed : this.l4jaddons$loadLegacySeed();
      } catch (Exception var2) {
         return OptionalLong.empty();
      }
   }

   @Unique
   private OptionalLong l4jaddons$loadWorldGenSeed() throws IOException {
      Path path = this.access.getLevelPath(LevelResource.DATA).resolve("minecraft").resolve("world_gen_settings.dat");
      if (!Files.isRegularFile(path)) {
         return OptionalLong.empty();
      } else {
         CompoundTag data = NbtIo.readCompressed(path, NbtAccounter.unlimitedHeap()).getCompoundOrEmpty("data");
         OptionalLong seed = this.l4jaddons$seed(data, "seed");
         return seed.isPresent() ? seed : this.l4jaddons$seed(data.getCompoundOrEmpty("options"), "seed");
      }
   }

   @Unique
   private OptionalLong l4jaddons$loadLegacySeed() throws IOException {
      Path path = this.access.getLevelPath(LevelResource.LEVEL_DATA_FILE);
      if (!Files.isRegularFile(path)) {
         return OptionalLong.empty();
      } else {
         CompoundTag data = NbtIo.readCompressed(path, NbtAccounter.unlimitedHeap()).getCompoundOrEmpty("Data");
         OptionalLong seed = this.l4jaddons$seed(data.getCompoundOrEmpty("WorldGenSettings").getCompoundOrEmpty("options"), "seed");
         if (seed.isPresent()) {
            return seed;
         } else {
            seed = this.l4jaddons$seed(data.getCompoundOrEmpty("WorldGenSettings"), "seed");
            return seed.isPresent() ? seed : this.l4jaddons$seed(data, "RandomSeed");
         }
      }
   }

   @Unique
   private OptionalLong l4jaddons$seed(CompoundTag tag, String key) {
      return tag.getLong(key).map(OptionalLong::of).orElseGet(OptionalLong::empty);
   }

   @Unique
   private Identifier l4jaddons$saveIcon() {
      FaviconTexture texture = SaveRenderableList.getIcon(this.summary);
      return texture.textureLocation();
   }

   @Unique
   private Panel l4jaddons$panel() {
      return ((PanelBackgroundScreenAccessor)(Object)this).l4jaddons$panel();
   }

   @Unique
   private TickBox l4jaddons$disabledTickBox(Component msg) {
      return this.l4jaddons$disabledTickBox(msg, false);
   }

   @Unique
   private TickBox l4jaddons$disabledTickBox(Component msg, boolean selected) {
      TickBox tickBox = new TickBox(0, 0, 1, selected, value -> msg, value -> null, value -> {});
      tickBox.active = false;
      return tickBox;
   }

   @Unique
   private void l4jaddons$addWidget(AbstractWidget widget) {
      this.addRenderableWidget(widget);
   }

   @Unique
   private void l4jaddons$place(AbstractWidget widget, int x, int y, int width, int height) {
      if (widget != null) {
         widget.setRectangle(width, height, x, y);
      }
   }
}
