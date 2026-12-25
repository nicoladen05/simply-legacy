package simplylegacy.compat;

import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** Skips the fixes for mods that were removed from the pack. */
public final class CompatMixinPlugin implements IMixinConfigPlugin {
   @Override
   public boolean shouldApplyMixin(String target, String mixin) {
      FabricLoader loader = FabricLoader.getInstance();
      return loader.isModLoaded("legacy") && (!mixin.endsWith("BisectModCompatMixin") || loader.isModLoaded("bhmenu"));
   }

   @Override
   public void onLoad(String mixinPackage) {
   }

   @Override
   public String getRefMapperConfig() {
      return null;
   }

   @Override
   public void acceptTargets(Set<String> mine, Set<String> others) {
   }

   @Override
   public List<String> getMixins() {
      return null;
   }

   @Override
   public void preApply(String name, ClassNode node, String mixin, IMixinInfo info) {
   }

   @Override
   public void postApply(String name, ClassNode node, String mixin, IMixinInfo info) {
   }
}
