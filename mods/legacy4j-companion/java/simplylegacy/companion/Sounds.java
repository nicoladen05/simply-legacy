package simplylegacy.companion;

import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;

/** Limits sounds to the players with or without Legacy4J. */
public final class Sounds {
   private static final ThreadLocal<Boolean> AUDIENCE = new ThreadLocal<>();

   private Sounds() {
   }

   public static void playFor(boolean legacy, Runnable sound) {
      Boolean previous = AUDIENCE.get();
      AUDIENCE.set(legacy);
      try {
         sound.run();
      } finally {
         AUDIENCE.set(previous);
      }
   }

   public static boolean canHear(@Nullable Entity player) {
      Boolean audience = AUDIENCE.get();
      return audience == null || audience == Players.hasLegacy(player);
   }
}
