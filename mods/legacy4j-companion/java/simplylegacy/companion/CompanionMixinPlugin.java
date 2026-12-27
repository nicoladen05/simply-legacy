package simplylegacy.companion;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.mixin.injection.selectors.TargetSelector;

/**
 * Runs before any game class is loaded, so nothing in here or in {@link LegacyMixinFilter} may use Minecraft or FactoryAPI classes.
 */
public final class CompanionMixinPlugin implements IMixinConfigPlugin {
   private static final Set<String> TARGETS = new TreeSet<>();

   /** The classes that this mod changes. */
   static Set<String> targets() {
      return TARGETS;
   }

   @Override
   public void onLoad(String mixinPackage) {
      TargetSelector.register(LegacyHook.class, "companion");
   }

   /** Mixin first asks this while it reads this mod's config, which comes right before Legacy4J's because of its lower priority. */
   @Override
   public boolean shouldApplyMixin(String target, String mixin) {
      LegacyMixinFilter.install();
      return true;
   }

   @Override
   public List<String> getMixins() {
      return null;
   }

   @Override
   public void acceptTargets(Set<String> mine, Set<String> others) {
      TARGETS.addAll(mine);
   }

   @Override
   public String getRefMapperConfig() {
      return null;
   }

   @Override
   public void preApply(String name, ClassNode node, String mixin, IMixinInfo info) {
   }

   @Override
   public void postApply(String name, ClassNode node, String mixin, IMixinInfo info) {
   }
}
