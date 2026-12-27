package simplylegacy.companion;

import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundMerchantOffersPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jspecify.annotations.Nullable;
import wily.legacy.inventory.LegacyMerchantOffer;

/** Leaves out what only makes sense with Legacy4J before a packet is sent to a player without it. */
public final class VanillaPackets {
   private static final Set<String> MOD_CHANNELS = Set.of("legacy", "factory_api");
   private static final Set<String> CONSOLE_MESSAGES = Set.of("legacy.chat.entered_dimension", "legacy.chat.left_dimension");

   private VanillaPackets() {
   }

   /** Returns null if the player shouldn't get the packet at all. */
   @Nullable
   public static Packet<?> filter(Packet<?> packet) {
      return switch (packet) {
         case ClientboundCustomPayloadPacket custom when MOD_CHANNELS.contains(custom.payload().type().id().getNamespace()) -> null;
         case ClientboundBlockEntityDataPacket data when isModded(data.getType()) -> null;
         case ClientboundSystemChatPacket chat when chat.content().getContents() instanceof TranslatableContents text
            && CONSOLE_MESSAGES.contains(text.getKey()) -> null;
         case ClientboundMerchantOffersPacket trades -> new ClientboundMerchantOffersPacket(
            trades.getContainerId(), unlocked(trades.offers, trades.getVillagerLevel()), trades.getVillagerLevel(), trades.getVillagerXp(),
            trades.showProgress(), trades.canRestock()
         );
         default -> packet;
      };
   }

   public static boolean isModded(BlockEntityType<?> type) {
      return !VanillaContent.isVanilla(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type));
   }

   /** Legacy4J shows the trades of the next villager level ahead of time. */
   private static MerchantOffers unlocked(MerchantOffers offers, int level) {
      MerchantOffers unlocked = new MerchantOffers();
      offers.stream().filter(offer -> isUnlocked(offer, level)).forEach(unlocked::add);
      return unlocked;
   }

   private static boolean isUnlocked(MerchantOffer offer, int level) {
      return level <= 0 || ((LegacyMerchantOffer)offer).getRequiredLevel() <= level;
   }

   /** Turns the position in the shortened trade list back into the position in the real one. */
   public static int realTrade(MerchantOffers offers, int level, int selected) {
      int shown = 0;
      for (int index = 0; index < offers.size(); index++) {
         if (isUnlocked(offers.get(index), level) && shown++ == selected) {
            return index;
         }
      }
      return selected;
   }
}
