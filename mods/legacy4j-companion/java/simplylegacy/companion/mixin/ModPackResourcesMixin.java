package simplylegacy.companion.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.io.InputStream;
import net.fabricmc.fabric.impl.resource.pack.ModNioPackResources;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.IoSupplier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import simplylegacy.companion.SharedRules;

/** Hides Legacy4J's versions of vanilla loot, trades and recipes, so the game finds its own. */
@Mixin(value = ModNioPackResources.class, remap = false)
public class ModPackResourcesMixin {
   @Shadow
   @Final
   private ModContainer mod;

   @WrapMethod(method = "getResource")
   private IoSupplier<InputStream> hideReplacedData(PackType type, Identifier id, Operation<IoSupplier<InputStream>> original) {
      return this.companion$isLegacyData(type) && SharedRules.isHidden(id.getNamespace(), id.getPath()) ? null : original.call(type, id);
   }

   @WrapMethod(method = "listResources")
   private void hideReplacedData(PackType type, String namespace, String path, PackResources.ResourceOutput output, Operation<Void> original) {
      PackResources.ResourceOutput filtered = this.companion$isLegacyData(type) ? (id, resource) -> {
         if (!SharedRules.isHidden(id.getNamespace(), id.getPath())) {
            output.accept(id, resource);
         }
      } : output;
      original.call(type, namespace, path, filtered);
   }

   @Unique
   private boolean companion$isLegacyData(PackType type) {
      return type == PackType.SERVER_DATA && this.mod.getMetadata().getId().equals("legacy");
   }
}
