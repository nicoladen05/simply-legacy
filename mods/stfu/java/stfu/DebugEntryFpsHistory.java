package stfu;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.StartTick;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

@Environment(EnvType.CLIENT)
public class DebugEntryFpsHistory implements DebugScreenEntry {
   private static final ArrayDeque<Integer> history = new ArrayDeque<>(1200);

   public void display(DebugScreenDisplayer debugScreenDisplayer, Level level, LevelChunk levelChunk, LevelChunk levelChunk2) {
      debugScreenDisplayer.addPriorityLine(
         String.format(
            Locale.ROOT,
            "%d fps (%d min %d avg %d max)",
            Main.client.getFps(),
            Collections.min(history),
            history.stream().reduce(Integer::sum).orElseThrow() / history.size(),
            Collections.max(history)
         )
      );
   }

   public boolean isAllowed(boolean bl) {
      return true;
   }

   static {
      ClientTickEvents.START_CLIENT_TICK.register((StartTick)client -> history.add(client.getFps()));
   }
}
