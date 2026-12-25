package stfu.mixin.DeleteToTrash;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.sun.jna.platform.FileUtils;
import java.awt.Desktop;
import java.awt.Desktop.Action;
import java.io.File;
import java.io.IOException;
import java.nio.file.FileVisitor;
import java.nio.file.Path;
import net.minecraft.world.level.storage.LevelStorageSource.LevelStorageAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import stfu.config.Config;

@Mixin({LevelStorageAccess.class})
public abstract class LevelStorageAccessMixin {
   @Shadow
   public abstract void close() throws IOException;

   @WrapOperation(
      method = {"deleteLevel"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/nio/file/Files;walkFileTree(Ljava/nio/file/Path;Ljava/nio/file/FileVisitor;)Ljava/nio/file/Path;"
      )}
   )
   public Path deleteToTrash(Path path, FileVisitor<? super Path> visitor, Operation<Path> original) {
      if (Config.get().deleteToTrash) {
         try {
            this.close();
         } catch (IOException var5) {
         }

         if (FileUtils.getInstance().hasTrash()) {
            System.out.println("Deleting with utils");

            try {
               FileUtils.getInstance().moveToTrash(new File[]{path.toFile()});
               System.out.println("Deleted with FileUtils");
               return null;
            } catch (IOException var6) {
               System.out.println(var6.getMessage());
            }
         }

         if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Action.MOVE_TO_TRASH) && Desktop.getDesktop().moveToTrash(path.toFile())) {
            System.out.println("Deleted with Desktop");
            return null;
         }

         System.out.println("Failed to move to trash");
      }

      return (Path)original.call(new Object[]{path, visitor});
   }
}
