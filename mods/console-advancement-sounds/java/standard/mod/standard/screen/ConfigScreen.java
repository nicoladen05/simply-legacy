package standard.mod.standard.screen;

import java.io.IOException;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.CycleButton.Builder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import standard.mod.standard.DutchWindmills;
import standard.mod.standard.Type;

public class ConfigScreen extends Screen {
   private final Screen parent;

   public ConfigScreen(Screen parent) {
      super(Component.literal("Dutch config screen"));
      this.parent = parent;
   }

   protected void init() {
      super.init();
      boolean s = Math.random() < 0.01;
      Builder<Type> type = new Builder<>((Type a) -> Component.literal(s ? a.d2 : a.d), () -> DutchWindmills.config.type);
      type.withValues(Type.values());
      CycleButton<Type> jeff = type.create(
         this.width / 2 - 100, 20, 200, 20, Component.literal(s ? "taip (ing)" : "TYPE"), (a, b) -> DutchWindmills.config.type = b
      );
      this.addRenderableWidget(jeff);
      this.addRenderableWidget(
         Button.builder(Component.literal(s ? "Shave" : "Save"), a -> this.onClose())
            .bounds(this.width / 2 - 100, this.height - 25, 200, 20)
            .tooltip(Tooltip.create(Component.literal("Save the config")))
            .build()
      );
   }

   public void extractRenderState(GuiGraphicsExtractor guiGraphics, int i, int j, float f) {
      super.extractRenderState(guiGraphics, i, j, f);
      guiGraphics.centeredText(this.font, "The config screen", this.width / 2, 5, -1);
   }

   public void onClose() {
      try {
         DutchWindmills.config.save();
      } catch (IOException var2) {
         throw new RuntimeException(var2);
      }

      this.minecraft.gui.setScreen(this.parent);
   }
}
