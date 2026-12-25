package stfu.mixin.DeleteToTrash;

import com.sun.jna.platform.FileUtils;
import java.awt.Desktop;
import java.awt.Desktop.Action;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList.WorldListEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin({WorldListEntry.class})
public class WorldListEntryMixin {
   @ModifyConstant(
      method = {"deleteWorld"},
      constant = {@Constant(
         stringValue = "selectWorld.deleteWarning"
      )}
   )
   private String deleteWarning(String warning) {
      return !FileUtils.getInstance().hasTrash() && (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Action.MOVE_TO_TRASH))
         ? warning
         : "selectWorld.trashWarning";
   }
}
