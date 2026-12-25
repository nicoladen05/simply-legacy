package creepereater.l4jaddons.client.features.rekindledmenus;

import creepereater.l4jaddons.client.features.legacycontrols.ControlsScreens;
import creepereater.l4jaddons.client.features.rekindledmenus.layout.RekindledLayout;
import creepereater.l4jaddons.client.features.rekindledmenus.profile.RekindledMenuProfile;
import creepereater.l4jaddons.client.features.rekindledmenus.profile.RekindledMenuProfileDefinition;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import wily.legacy.client.screen.LegacyButton;
import wily.legacy.client.screen.PanelVListScreen;
import wily.legacy.client.screen.RenderableVList;

public final class RekindledSettingsMenuScreen extends PanelVListScreen {
   private final RekindledMenuProfile profile;
   private final RekindledMenuProfileDefinition.ScreenProfile menu;
   private final Map<LayoutElement, RekindledMenuProfileDefinition.ScreenWidget> profileWidgets = new IdentityHashMap<>();

   public RekindledSettingsMenuScreen(Screen parent, RekindledMenuProfile profile) {
      this(parent, profile, profile.settingsMenu());
   }

   private RekindledSettingsMenuScreen(Screen parent, RekindledMenuProfile profile, RekindledMenuProfileDefinition.ScreenProfile menu) {
      super(parent, screen -> menu.layout().panel(screen), menu.title());
      this.profile = profile;
      this.menu = menu;

      for (RekindledMenuProfileDefinition.ScreenWidget widget : menu.widgets()) {
         this.addButton(widget);
      }
   }

   public void renderableVListInit() {
      this.applyLayout(true);
   }

   public void initRenderableVListEntry(RenderableVList list, Renderable renderable) {
      if (renderable instanceof AbstractWidget widget) {
         widget.setWidth(list.listWidth);
      }
   }

   public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
      this.applyLayout(false);
      super.extractRenderState(graphics, mouseX, mouseY, delta);
   }

   private void applyLayout(boolean force) {
      RekindledLayout layout = this.menu.layout();
      layout.applyPanel(this, this.panel);
      if (force) {
         this.getRenderableVList().layoutSpacing(item -> layout.spacing()).init(this.panel.x, this.panel.y, this.panel.width, 0);
      }

      this.repositionRenderableVList(layout);
   }

   private void addButton(RekindledMenuProfileDefinition.ScreenWidget widget) {
      Component label = (Component)(widget.label().getString().isBlank() ? Component.translatable("l4jaddons.menu." + widget.id()) : widget.label());
      LegacyButton button = new LegacyButton(
         0, 0, widget.width(), widget.height(), label, value -> Minecraft.getInstance().gui.setScreen(this.open(widget.action()))
      );
      this.profileWidgets.put(button, widget);
      this.getRenderableVList().addRenderable(button);
   }

   private Screen open(String action) {
      if (this.profile.settingsScreens().containsKey(action)) {
         return new RekindledSettingsScreen(this, this.profile, action);
      } else {
         return (Screen)(switch (action) {
            case "settings_control", "controls_layout" -> ControlsScreens.createLayoutScreen(this);
            case "reset_defaults" -> RekindledMenus.createResetScreen(this);
            default -> this;
         });
      }
   }

   private void repositionRenderableVList(RekindledLayout layout) {
      RenderableVList list = this.getRenderableVList();
      list.listWidth = this.panel.width;
      list.listHeight = this.panel.height;
      int y = 0;

      for (Renderable renderable : list.renderables) {
         this.initRenderableVListEntry(list, renderable);
         if (renderable instanceof LayoutElement element) {
            RekindledMenuProfileDefinition.ScreenWidget widget = this.profileWidgets.get(element);
            if (widget == null) {
               element.setX(this.panel.x + layout.padding());
               element.setY(this.panel.y + layout.padding() + y);
               y += element.getHeight() + layout.spacing();
               if (renderable instanceof AbstractWidget button) {
                  button.setWidth(this.panel.width - layout.padding() * 2);
               }
            } else {
               element.setX(this.panel.x + widget.x());
               element.setY(this.panel.y + widget.y());
               if (renderable instanceof AbstractWidget button) {
                  button.setRectangle(widget.width(), widget.height(), this.panel.x + widget.x(), this.panel.y + widget.y());
               }
            }
         }
      }
   }
}
