package simplylegacy.companion;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

/** Legacy4J marks every player and used end portals on all maps. Vanilla only marks players who carry a copy of the map. */
public final class VanillaMaps {
   private static final String END_PORTAL = "used_end_portal_pos:";

   private VanillaMaps() {
   }

   public static Collection<MapDecoration> icons(MapItemSavedData map, MapId id, Player viewer) {
      List<MapDecoration> icons = new ArrayList<>();
      for (Map.Entry<String, MapDecoration> entry : map.decorations.entrySet()) {
         MapDecoration icon = entry.getValue();
         if (entry.getKey().startsWith(END_PORTAL)) {
            continue;
         }
         ServerPlayer marked = viewer.level().getServer().getPlayerList().getPlayerByName(entry.getKey());
         if (marked == null || !isPlayerIcon(icon)) {
            icons.add(icon);
         } else if (marked.getInventory().contains(stack -> id.equals(stack.get(DataComponents.MAP_ID)))) {
            icons.add(new MapDecoration(icon.type(), icon.x(), icon.y(), icon.rot(), Optional.empty()));
         }
      }
      return icons;
   }

   private static boolean isPlayerIcon(MapDecoration icon) {
      return icon.type().is(MapDecorationTypes.PLAYER) || icon.type().is(MapDecorationTypes.PLAYER_OFF_MAP) || icon.type().is(MapDecorationTypes.PLAYER_OFF_LIMITS);
   }
}
