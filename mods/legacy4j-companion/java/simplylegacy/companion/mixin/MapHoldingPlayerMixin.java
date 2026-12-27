package simplylegacy.companion.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.Collection;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import simplylegacy.companion.Players;
import simplylegacy.companion.VanillaMaps;

@Mixin(MapItemSavedData.HoldingPlayer.class)
public class MapHoldingPlayerMixin {
   @Shadow
   @Final
   MapItemSavedData this$0;
   @Shadow
   @Final
   public Player player;

   @ModifyExpressionValue(method = "nextUpdatePacket", at = @At(value = "INVOKE", target = "Ljava/util/Map;values()Ljava/util/Collection;"))
   private Collection<MapDecoration> leaveOutLegacyIcons(Collection<MapDecoration> icons, @Local(argsOnly = true) MapId id) {
      return Players.hasLegacy(this.player) ? icons : VanillaMaps.icons(this.this$0, id, this.player);
   }
}
