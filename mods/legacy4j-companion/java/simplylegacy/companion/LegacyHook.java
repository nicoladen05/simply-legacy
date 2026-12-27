package simplylegacy.companion;

import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.mixin.injection.selectors.ElementNode;
import org.spongepowered.asm.mixin.injection.selectors.ISelectorContext;
import org.spongepowered.asm.mixin.injection.selectors.ITargetSelector;
import org.spongepowered.asm.mixin.injection.selectors.ITargetSelectorDynamic;
import org.spongepowered.asm.mixin.injection.selectors.MatchResult;
import org.spongepowered.asm.mixin.transformer.meta.MixinMerged;
import org.spongepowered.asm.util.Annotations;

/**
 * Lets a mixin say {@code @companion:hook(name)} to change a method that Legacy4J added to a game class. Mixin renames those methods when it adds
 * them, so they can't be found by their plain name.
 */
@ITargetSelectorDynamic.SelectorId(namespace = "companion", value = "hook")
public final class LegacyHook implements ITargetSelectorDynamic {
   private final String name;

   private LegacyHook(String name) {
      this.name = name;
   }

   public static LegacyHook parse(String input, ISelectorContext context) {
      return new LegacyHook(input.trim());
   }

   @Override
   public <T> MatchResult match(ElementNode<T> node) {
      MethodNode method = node == null ? null : node.getMethod();
      AnnotationNode merged = method == null ? null : Annotations.getVisible(method, MixinMerged.class);
      return merged != null && Annotations.<String>getValue(merged, "mixin").startsWith("wily.legacy.mixin.") && method.name.endsWith("$" + this.name)
         ? MatchResult.EXACT_MATCH
         : MatchResult.NONE;
   }

   @Override
   public int getMinMatchCount() {
      return 1;
   }

   /** Mixin only looks at methods of other mixins if a single one is asked for. */
   @Override
   public int getMaxMatchCount() {
      return 1;
   }

   @Override
   public ITargetSelector next() {
      return null;
   }

   @Override
   public ITargetSelector configure(Configure request, String... args) {
      return this;
   }

   @Override
   public ITargetSelector validate() {
      return this;
   }

   @Override
   public ITargetSelector attach(ISelectorContext context) {
      return this;
   }

   @Override
   public String toString() {
      return "Legacy4J's hook " + this.name;
   }
}
