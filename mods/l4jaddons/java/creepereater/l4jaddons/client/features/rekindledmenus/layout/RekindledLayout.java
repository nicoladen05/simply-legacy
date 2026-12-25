package creepereater.l4jaddons.client.features.rekindledmenus.layout;

import net.minecraft.client.gui.screens.Screen;
import wily.legacy.client.screen.Panel;
import wily.legacy.util.LegacySprites;

public record RekindledLayout(int basePanelHeight, int panelWidth, int panelHeight, int panelYOffset, int padding, int spacing, int smallRow, int row) {
   public static final RekindledLayout TU0 = new RekindledLayout(150, 190, 166, 18, 7, 5, 10, 14);

   public Panel panel(Screen screen) {
      return Panel.createPanel(screen, panel -> {
         panel.appearance(LegacySprites.PANEL, this.panelWidth, this.panelHeight);
         panel.pos(panel.centeredLeftPos(screen), this.panelY(screen, panel.height));
      });
   }

   public void applyPanel(Screen screen, Panel panel) {
      panel.size(this.panelWidth, this.panelHeight);
      panel.setX(panel.centeredLeftPos(screen));
      panel.setY(this.panelY(screen, panel.height));
   }

   private int panelY(Screen screen, int height) {
      return (screen.height - this.basePanelHeight) / 2 + this.panelYOffset + this.basePanelHeight - height;
   }
}
