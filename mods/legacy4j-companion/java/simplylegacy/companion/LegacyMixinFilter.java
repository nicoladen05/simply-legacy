package simplylegacy.companion;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.extensibility.IMixinConfig;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;

/** Leaves out the parts of Legacy4J that change the world for everyone. */
final class LegacyMixinFilter {
   private static final String CONFIG = "legacy.mixins.json";
   private static final String PACKAGE = "wily.legacy.mixin.base.";

   /** These throw away the saved light of every chunk that was made without Legacy4J, so the server must never run with them. */
   private static final List<String> LIGHT = List.of("SerializableChunkDataMixin", "BlockStateBaseMixin");

   private static final List<String> OTHERS = List.of(
      // snow and other falling blocks
      "SnowLayerBlockMixin", "FallingBlockMixin", "FallingBlockEntityMixin",
      // minecarts
      "OldMinecartBehaviorMixin", "AbstractMinecartMixin", "MinecartFurnaceMixin",
      // pistons
      "piston.AttachMixin", "piston.PistonBaseBlockMixin", "piston.PistonMovingBlockEntityMixin",
      // mobs and spawn eggs
      "SpiderMixin", "VindicatorMixin", "VillagerGoalPackagesMixin", "WanderingTraderMixin", "ZombieMixin", "EntityTypeMixin",
      "mobcaps.SpawnEggItemMixin", "villager_spawn_egg.VillagerEggMixin", "villager_spawn_egg.AssignProfessionMixin",
      "villager_spawn_egg.ResetProfessionMixin",
      // items, projectiles and enchantments
      "AbstractArrowMixin", "ThrownTridentMixin", "FireworkRocketEntityMixin", "ItemStackMixin", "EnchantmentMixin", "ScaffoldingBlockItemMixin",
      // block shapes and world generation
      "BambooSaplingBlockMixin", "BambooStalkBlockMixin", "GrowingPlantBlockMixin", "DoublePlantBlockMixin", "BonusChestFeatureMixin",
      // the companion has its own versions of these that only affect players with Legacy4J
      "CarpetBlockMixin", "ArmorStandMixin", "CartographyTableMapSlotMixin"
   );

   private static final Set<String> SKIPPED = new TreeSet<>();
   private static boolean installed;

   private LegacyMixinFilter() {
   }

   static void install() {
      if (installed) {
         return;
      }
      try {
         Object transformer = MixinEnvironment.getCurrentEnvironment().getActiveTransformer();
         Object handle = null;
         for (Object config : (List<?>)read(read(transformer, "processor"), "pendingConfigs")) {
            if (((IMixinConfig)config).getName().equals(CONFIG)) {
               handle = read(config, "plugin");
            }
         }
         if (handle == null) {
            throw new IllegalStateException(CONFIG + " is not loaded");
         }
         Field field = handle.getClass().getDeclaredField("plugin");
         field.setAccessible(true);
         IMixinConfigPlugin original = (IMixinConfigPlugin)field.get(handle);
         if (original == null) {
            throw new IllegalStateException(CONFIG + " has no plugin");
         }
         field.set(handle, wrap(original));
         installed = true;
      } catch (ReflectiveOperationException | RuntimeException error) {
         throw new CompanionError("Legacy4J's world changes could not be switched off", error);
      }
   }

   private static IMixinConfigPlugin wrap(IMixinConfigPlugin original) {
      return (IMixinConfigPlugin)Proxy.newProxyInstance(LegacyMixinFilter.class.getClassLoader(), new Class<?>[]{IMixinConfigPlugin.class}, (proxy, method, args) -> {
         if (method.getName().equals("shouldApplyMixin") && isUnwanted((String)args[1])) {
            return false;
         }
         try {
            return method.invoke(original, args);
         } catch (InvocationTargetException error) {
            throw error.getCause();
         }
      });
   }

   private static boolean isUnwanted(String mixin) {
      String name = mixin.startsWith(PACKAGE) ? mixin.substring(PACKAGE.length()) : mixin;
      if (!LIGHT.contains(name) && !OTHERS.contains(name)) {
         return false;
      }
      SKIPPED.add(name);
      return true;
   }

   /** Fails if Legacy4J renamed or removed a part that should have been left out, since its replacement would then be active. */
   static int check() {
      Set<String> missing = new TreeSet<>(LIGHT);
      missing.addAll(OTHERS);
      missing.removeAll(SKIPPED);
      if (!installed || !missing.isEmpty()) {
         throw new CompanionError("These parts of Legacy4J were expected but not found: " + missing, null);
      }
      return SKIPPED.size();
   }



   private static Object read(Object owner, String name) throws ReflectiveOperationException {
      Field field = owner.getClass().getDeclaredField(name);
      field.setAccessible(true);
      return field.get(owner);
   }
}
