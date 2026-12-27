package simplylegacy.companion.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.inventory.MerchantMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import simplylegacy.companion.Players;
import simplylegacy.companion.VanillaPackets;

@Mixin(ServerGamePacketListenerImpl.class)
public class ServerGamePacketListenerMixin {
   @Shadow
   public ServerPlayer player;

   @ModifyExpressionValue(
      method = "handleSelectTrade",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/game/ServerboundSelectTradePacket;getItem()I")
   )
   private int findSelectedTrade(int selected) {
      return !Players.hasLegacy(this.player) && this.player.containerMenu instanceof MerchantMenu menu
         ? VanillaPackets.realTrade(menu.getOffers(), menu.getTraderLevel(), selected)
         : selected;
   }
}
