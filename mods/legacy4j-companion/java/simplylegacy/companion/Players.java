package simplylegacy.companion;

import io.netty.channel.Channel;
import io.netty.util.AttributeKey;
import java.util.function.Supplier;
import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;

/** Knows who has Legacy4J installed, and which player the server is currently working for. */
public final class Players {
   /** True for a player with Legacy4J, false for one without it. Connections without a real client, like Carpet's fake players, have no value. */
   private static final AttributeKey<Boolean> HAS_LEGACY = AttributeKey.valueOf("legacy4j_companion:has_legacy");
   private static final ThreadLocal<ServerPlayer> CURRENT = new ThreadLocal<>();

   private Players() {
   }

   static void setHasLegacy(Connection connection, boolean legacy) {
      connection.channel.attr(HAS_LEGACY).set(legacy);
   }

   /** Whether everything sent through this channel has to be readable without Legacy4J. */
   public static boolean needsVanillaContent(@Nullable Channel channel) {
      return channel != null && channel.attr(HAS_LEGACY).get() == Boolean.FALSE;
   }

   public static boolean hasLegacy(Connection connection) {
      return connection.channel != null && connection.channel.attr(HAS_LEGACY).get() == Boolean.TRUE;
   }

   public static boolean hasLegacy(@Nullable Entity entity) {
      return entity instanceof ServerPlayer player && player.connection != null && hasLegacy(player.connection.connection);
   }

   /** Whether the action that is running right now was started by a player with Legacy4J. */
   public static boolean isLegacyAction() {
      return hasLegacy(CURRENT.get());
   }

   public static void runAs(@Nullable ServerPlayer player, Runnable action) {
      callAs(player, () -> {
         action.run();
         return null;
      });
   }

   public static <T> T callAs(@Nullable ServerPlayer player, Supplier<T> action) {
      ServerPlayer previous = CURRENT.get();
      CURRENT.set(player);
      try {
         return action.get();
      } finally {
         if (previous == null) {
            CURRENT.remove();
         } else {
            CURRENT.set(previous);
         }
      }
   }
}
