package creepereater.l4jaddons.client.features.xboxachievement;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public interface XboxAchievementToastAccess {
   int l4jaddons$toastWidth(Font var1);

   void l4jaddons$renderXboxToast(GuiGraphicsExtractor var1, Font var2, long var3, float var5);
}
