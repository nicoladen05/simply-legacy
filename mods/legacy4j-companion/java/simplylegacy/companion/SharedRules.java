package simplylegacy.companion;

import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.gamerules.GameRule;
import wily.factoryapi.base.config.FactoryConfig;
import wily.legacy.config.LegacyCommonOptions;
import wily.legacy.init.LegacyGameRules;

/** The settings of Legacy4J that would change the world for everyone, and the ones that only concern the player who acts. */
public final class SharedRules {
   private static final Set<FactoryConfig<Boolean>> OFF = Set.of(
      LegacyCommonOptions.legacyLootTables,
      LegacyCommonOptions.legacyMobInteractions,
      LegacyCommonOptions.legacySkeletonHorseRiding,
      LegacyCommonOptions.villagerSpawnEggProfessions
   );
   private static final Set<FactoryConfig<Boolean>> PER_PLAYER = Set.of(
      LegacyCommonOptions.legacyCombat,
      LegacyCommonOptions.legacySwordBlocking,
      LegacyCommonOptions.legacyMapBehavior,
      LegacyCommonOptions.legacyWorldInteractions,
      LegacyCommonOptions.legacyBlockProtection
   );

   /** Data files in which Legacy4J replaces a vanilla one. */
   private static final List<String> HIDDEN_DATA = List.of(
      "loot_table/", "villager_trade/", "tags/villager_trade/", "jukebox_song/", "recipe/", "tags/item/cat_collar_dyes", "tags/item/wolf_collar_dyes"
   );

   private SharedRules() {
   }

   public static boolean isEnabled(FactoryConfig<Boolean> option, boolean enabled) {
      return enabled && !OFF.contains(option) && (!PER_PLAYER.contains(option) || Players.isLegacyAction());
   }

   /** Players with Legacy4J get these values from the server, so what they expect matches what happens. */
   static void apply(MinecraftServer server) {
      OFF.forEach(option -> option.set(false));
      set(server, LegacyGameRules.TNT_LIMIT, 0);
      set(server, LegacyGameRules.LEGACY_MAP_GRID, false);
      set(server, LegacyGameRules.DEFAULT_SHOW_ARMOR_STANDS_ARMS, false);
   }

   private static <T> void set(MinecraftServer server, Supplier<GameRule<T>> rule, T value) {
      server.overworld().getGameRules().set(rule.get(), value, server);
   }

   public static boolean isHidden(String namespace, String path) {
      return namespace.equals("minecraft") && HIDDEN_DATA.stream().anyMatch(path::startsWith);
   }
}
