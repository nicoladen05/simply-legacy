package creepereater.l4jaddons.client.mixin.rekindledmenus;

import creepereater.l4jaddons.L4JAddons;
import creepereater.l4jaddons.client.features.rekindledmenus.RekindledDifficulty;
import creepereater.l4jaddons.client.features.rekindledmenus.RekindledMenus;
import creepereater.l4jaddons.client.features.rekindledmenus.RekindledWorldMoreOptionsScreen;
import creepereater.l4jaddons.client.features.rekindledmenus.layout.RekindledLayout;
import creepereater.l4jaddons.client.features.rekindledmenus.profile.RekindledMenuProfileDefinition;
import creepereater.l4jaddons.client.features.rekindledmenus.profile.RekindledMenuProfiles;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState.SelectedGameMode;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Difficulty;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import wily.factoryapi.base.client.UIAccessor;
import wily.legacy.client.CommonColor;
import wily.legacy.client.screen.LegacyButton;
import wily.legacy.client.screen.LegacySliderButton;
import wily.legacy.client.screen.Panel;
import wily.legacy.client.screen.TickBox;
import wily.legacy.util.client.LegacyRenderUtil;

@Mixin(
   value = {CreateWorldScreen.class},
   priority = 900
)
public abstract class CreateWorldScreenMixin extends Screen {
   @Shadow
   @Final
   private WorldCreationUiState uiState;
   @Unique
   private Panel l4jaddons$panel;
   @Unique
   private RekindledLayout l4jaddons$layout;
   @Unique
   private List<RekindledMenuProfileDefinition.ScreenWidget> l4jaddons$createWorldWidgets = List.of();
   @Unique
   private Map<String, AbstractWidget> l4jaddons$widgets = Map.of();
   @Unique
   private boolean l4jaddons$vanillaCreateWorld;

   protected CreateWorldScreenMixin(Component title) {
      super(title);
   }

   @Shadow
   protected abstract void onCreate();

   @Inject(
      method = {"init"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void l4jaddons$init(CallbackInfo ci) {
      if (RekindledMenus.active()) {
         if (this.l4jaddons$vanillaCreateWorld) {
            this.l4jaddons$clearProfileState();
         } else {
            ci.cancel();
            this.clearWidgets();
            RekindledMenuProfileDefinition.ScreenProfile createWorld = RekindledMenuProfiles.active().createWorldScreen();
            this.l4jaddons$layout = createWorld.layout();
            this.l4jaddons$createWorldWidgets = createWorld.widgets();
            this.l4jaddons$widgets = new HashMap<>();
            this.l4jaddons$panel = this.l4jaddons$layout.panel(this);
            this.l4jaddons$panel.init();
            this.addRenderableOnly(this.l4jaddons$panel);

            for (RekindledMenuProfileDefinition.ScreenWidget widget : this.l4jaddons$createWorldWidgets) {
               this.l4jaddons$addProfileWidget(widget);
            }

            EditBox nameEdit = this.l4jaddons$widget("name", EditBox.class);
            if (nameEdit != null) {
               this.setInitialFocus(nameEdit);
            }

            AbstractWidget difficultyWidget = this.l4jaddons$widgets.get("difficulty");
            if (difficultyWidget instanceof LegacySliderButton<?> difficulty) {
               this.uiState.addListener(state -> {
                  difficulty.updateValue();
                  difficulty.updateMessage();
                  difficulty.active = !state.isHardcore();
               });
            }

            this.l4jaddons$applyLayout();
            this.uiState.onChanged();
         }
      }
   }

   @Unique
   private void l4jaddons$clearProfileState() {
      this.l4jaddons$panel = null;
      this.l4jaddons$layout = null;
      this.l4jaddons$createWorldWidgets = List.of();
      this.l4jaddons$widgets = Map.of();
   }

   @Unique
   private void l4jaddons$addProfileWidget(RekindledMenuProfileDefinition.ScreenWidget widget) {
      if (!widget.isLabel()) {
         AbstractWidget screenWidget = this.l4jaddons$createProfileWidget(widget);
         if (screenWidget != null) {
            this.l4jaddons$widgets.put(widget.id(), (AbstractWidget)this.addRenderableWidget(screenWidget));
         }
      }
   }

   @Unique
   private AbstractWidget l4jaddons$createProfileWidget(RekindledMenuProfileDefinition.ScreenWidget widget) {
      String action = widget.action();
      if (action != null && !action.isBlank()) {
         this.l4jaddons$validateWidgetType(widget);

         return (AbstractWidget)(switch (action) {
            case "online_game", "invite_only", "friends_of_friends" -> this.l4jaddons$disabledTickBox(
               this.l4jaddons$label(widget, Component.translatable("l4jaddons.menu." + widget.id())), false
            );
            case "friends_of_friends_checked" -> this.l4jaddons$disabledTickBox(
               this.l4jaddons$label(widget, Component.translatable("l4jaddons.menu." + widget.id())), true
            );
            case "world_name" -> this.l4jaddons$nameEdit();
            case "seed" -> this.l4jaddons$seedEdit(widget.label());
            case "game_mode" -> this.l4jaddons$gameModeButton();
            case "difficulty" -> this.l4jaddons$difficultyButton();
            case "create_world" -> new LegacyButton(
               0, 0, widget.width(), widget.height(), this.l4jaddons$label(widget, Component.translatable("selectWorld.create")), button -> this.onCreate()
            );
            case "load_world" -> new LegacyButton(
               0,
               0,
               widget.width(),
               widget.height(),
               this.l4jaddons$label(widget, Component.translatable("legacy.menu.load_save.load")),
               button -> this.onCreate()
            );
            case "more_options" -> new LegacyButton(
               0,
               0,
               widget.width(),
               widget.height(),
               this.l4jaddons$label(widget, Component.translatable("createWorld.tab.more.title")),
               button -> Minecraft.getInstance().gui.setScreen(new RekindledWorldMoreOptionsScreen(this, this.uiState))
            );
            default -> {
               L4JAddons.LOGGER.warn("Unknown create world profile action {} for widget {}", widget.action(), widget.id());
               yield null;
            }
         });
      } else {
         L4JAddons.LOGGER.warn("Missing create world profile action for widget {}", widget.id());
         return null;
      }
   }

   @Unique
   private void l4jaddons$validateWidgetType(RekindledMenuProfileDefinition.ScreenWidget widget) {
      String expected = this.l4jaddons$expectedWidgetType(widget.action());
      if (!expected.isEmpty() && !expected.equals(widget.type())) {
         L4JAddons.LOGGER
            .warn("Create world profile widget {} uses type {} for {} but expected {}", new Object[]{widget.id(), widget.type(), widget.action(), expected});
      }
   }

   @Unique
   private String l4jaddons$expectedWidgetType(String action) {
      return switch (action) {
         case "online_game", "invite_only", "friends_of_friends", "friends_of_friends_checked" -> "tick_box";
         case "world_name", "seed" -> "text";
         case "game_mode", "difficulty" -> "option";
         case "create_world", "load_world", "more_options" -> "button";
         default -> "";
      };
   }

   @Unique
   private EditBox l4jaddons$nameEdit() {
      EditBox editBox = new EditBox(this.font, 0, 0, 1, 1, Component.translatable("selectWorld.enterName"));
      String name = this.uiState.getName();
      if (name.isBlank()) {
         name = "New World";
         this.uiState.setName(name);
      }

      editBox.setValue(name);
      editBox.setResponder(this.uiState::setName);
      this.uiState
         .addListener(
            state -> editBox.setTooltip(
               Tooltip.create(
                  Component.translatable("selectWorld.targetFolder", new Object[]{Component.literal(state.getTargetFolder()).withStyle(ChatFormatting.ITALIC)})
               )
            )
         );
      return editBox;
   }

   @Unique
   private EditBox l4jaddons$seedEdit(Component label) {
      EditBox editBox = new EditBox(this.font, 0, 0, 1, 1, label);
      editBox.setValue(this.uiState.getSeed());
      editBox.setResponder(value -> this.uiState.setSeed(editBox.getValue()));
      return editBox;
   }

   @Unique
   private LegacySliderButton<SelectedGameMode> l4jaddons$gameModeButton() {
      return new LegacySliderButton<>(
         0,
         0,
         1,
         1,
         slider -> slider.getDefaultMessage(Component.translatable("selectWorld.gameMode"), ((SelectedGameMode)slider.getObjectValue()).displayName),
         slider -> Tooltip.create(((SelectedGameMode)slider.getObjectValue()).getInfo()),
         this.uiState.getGameMode(),
         () -> List.of(SelectedGameMode.SURVIVAL, SelectedGameMode.CREATIVE),
         slider -> this.uiState.setGameMode((SelectedGameMode)slider.getObjectValue()),
         this.uiState::getGameMode
      );
   }

   @Unique
   private LegacySliderButton<Difficulty> l4jaddons$difficultyButton() {
      return new LegacySliderButton<>(
         0,
         0,
         1,
         1,
         slider -> slider.getDefaultMessage(Component.translatable("options.difficulty"), RekindledDifficulty.name((Difficulty)slider.getObjectValue())),
         slider -> Tooltip.create(RekindledDifficulty.info((Difficulty)slider.getObjectValue())),
         this.uiState.getDifficulty(),
         () -> Arrays.asList(Difficulty.values()),
         slider -> this.uiState.setDifficulty((Difficulty)slider.getObjectValue()),
         this.uiState::getDifficulty
      );
   }

   @Unique
   private TickBox l4jaddons$disabledTickBox(Component msg, boolean selected) {
      TickBox tickBox = new TickBox(0, 0, 1, selected, value -> msg, value -> null, value -> {});
      tickBox.active = false;
      return tickBox;
   }

   @Unique
   private void l4jaddons$openVanillaCreateWorld() {
      this.l4jaddons$vanillaCreateWorld = true;
      Minecraft.getInstance().gui.setScreen(this);
   }

   @Unique
   private Component l4jaddons$label(RekindledMenuProfileDefinition.ScreenWidget widget, Component fallback) {
      return widget.label().getString().isBlank() ? fallback : widget.label();
   }

   private Component l4jaddons$label(RekindledMenuProfileDefinition.ScreenWidget widget) {
      return (Component)(widget.label().getString().isBlank() ? Component.translatable("l4jaddons.menu." + widget.id()) : widget.label());
   }

   @Inject(
      method = {"extractRenderState"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void l4jaddons$render(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      if (RekindledMenus.active() && !this.l4jaddons$vanillaCreateWorld && this.l4jaddons$panel != null) {
         ci.cancel();
         this.l4jaddons$applyLayout();
         LegacyRenderUtil.renderDefaultBackground(UIAccessor.of(this), graphics, false);
         super.extractRenderState(graphics, mouseX, mouseY, delta);

         for (RekindledMenuProfileDefinition.ScreenWidget widget : this.l4jaddons$createWorldWidgets) {
            if (widget.isLabel()) {
               if (widget.id().equals("icon")) {
                  this.l4jaddons$drawIconHolder(graphics, widget);
               } else {
                  this.l4jaddons$drawLabel(graphics, widget);
               }
            }
         }
      }
   }

   @Unique
   private void l4jaddons$drawIconHolder(GuiGraphicsExtractor graphics, RekindledMenuProfileDefinition.ScreenWidget widget) {
      int x = this.l4jaddons$panel.x + widget.x();
      int y = this.l4jaddons$panel.y + widget.y();
      int width = Math.max(1, widget.width());
      int height = Math.max(1, widget.height());
      graphics.fill(x - 1, y - 1, x + width + 1, y + height + 1, -10526881);
      graphics.fill(x, y, x + width, y + height, -6250336);
   }

   @Unique
   private void l4jaddons$drawLabel(GuiGraphicsExtractor graphics, RekindledMenuProfileDefinition.ScreenWidget widget) {
      AbstractWidget target = this.l4jaddons$labelTarget(widget.id());
      Component label = (Component)(widget.label().getString().isBlank() ? Component.translatable("l4jaddons.menu." + widget.id()) : widget.label());
      int x = target == null ? this.l4jaddons$panel.x + widget.x() : target.getX();
      int y = target == null ? this.l4jaddons$panel.y + widget.y() : target.getY() - 9 - 2;
      graphics.text(this.font, label, x, y, (Integer)CommonColor.GRAY_TEXT.get(), false);
   }

   @Unique
   private AbstractWidget l4jaddons$labelTarget(String id) {
      return switch (id) {
         case "name_label" -> (AbstractWidget)this.l4jaddons$widgets.get("name");
         case "seed_label" -> (AbstractWidget)this.l4jaddons$widgets.get("seed");
         case "seed_hint" -> this.l4jaddons$widgets.containsKey("game_mode") ? null : (AbstractWidget)this.l4jaddons$widgets.get("difficulty");
         default -> null;
      };
   }

   @Unique
   private void l4jaddons$applyLayout() {
      if (this.l4jaddons$panel != null && this.l4jaddons$layout != null) {
         this.l4jaddons$layout.applyPanel(this, this.l4jaddons$panel);

         for (RekindledMenuProfileDefinition.ScreenWidget widget : this.l4jaddons$createWorldWidgets) {
            if (!widget.isLabel()) {
               this.l4jaddons$place(
                  this.l4jaddons$widgets.get(widget.id()),
                  this.l4jaddons$panel.x + widget.x(),
                  this.l4jaddons$panel.y + widget.y(),
                  widget.width(),
                  widget.height()
               );
            }
         }
      }
   }

   @Unique
   private <T extends AbstractWidget> T l4jaddons$widget(String id, Class<T> type) {
      AbstractWidget widget = this.l4jaddons$widgets.get(id);
      return type.isInstance(widget) ? type.cast(widget) : null;
   }

   @Unique
   private void l4jaddons$place(AbstractWidget widget, int x, int y, int width, int height) {
      if (widget != null) {
         widget.setRectangle(width, height, x, y);
      }
   }
}
