package simplylegacy.companion;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Encoder;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Map;
import java.util.TreeSet;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAwardStatsPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.stats.Stat;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Swaps modded content for vanilla content while something is written for a player without Legacy4J. The world itself keeps the modded content.
 *
 * <p>Vanilla numbers its content first, so everything from the first modded number on has to be replaced.
 */
public final class VanillaContent {
   private static final Map<String, String> REPLACEMENTS = Map.of(
      "legacy:shrub", "minecraft:short_grass",
      "legacy:colored_water_cauldron", "minecraft:water_cauldron",
      "legacy:water", "minecraft:water_bucket",
      "legacy:lava", "minecraft:lava_bucket",
      "legacy:entity.generic.old_splash", "minecraft:entity.generic.splash",
      "legacy:water_cauldron", "minecraft:furnace",
      "factory_api:json_argument_type", "minecraft:nbt_compound_tag"
   );
   /** What to show for modded blocks and items without a replacement. Other content uses the first entry of its registry. */
   private static final Map<String, String> FALLBACKS = Map.of("minecraft:block", "minecraft:stone", "minecraft:item", "minecraft:stone");
   private static final ThreadLocal<Boolean> ACTIVE = ThreadLocal.withInitial(() -> false);

   private VanillaContent() {
   }

   /** Implemented by everything that numbers content. */
   public interface Numbered {
      void companion$replaceFrom(int first, int[] replacements);
   }

   public static boolean isActive() {
      return ACTIVE.get();
   }

   public static boolean begin(boolean vanilla) {
      boolean previous = ACTIVE.get();
      ACTIVE.set(vanilla);
      return previous;
   }

   public static void end(boolean previous) {
      ACTIVE.set(previous);
   }

   static boolean isVanilla(Identifier id) {
      return id.getNamespace().equals("minecraft") || id.getNamespace().equals("brigadier");
   }

   static void prepare() {
      BuiltInRegistries.REGISTRY.forEach(VanillaContent::prepareRegistry);
      prepareBlockStates();
   }

   private static <T> void prepareRegistry(Registry<T> registry) {
      int first = Integer.MAX_VALUE;
      int size = 0;
      for (T entry : registry) {
         int id = registry.getId(entry);
         size = Math.max(size, id + 1);
         if (!isVanilla(registry.getKey(entry))) {
            first = Math.min(first, id);
         }
      }
      if (first == Integer.MAX_VALUE) {
         return;
      }
      int[] replacements = new int[size - first];
      for (T entry : registry) {
         int id = registry.getId(entry);
         if (id >= first) {
            Identifier key = registry.getKey(entry);
            if (isVanilla(key)) {
               throw new CompanionError("vanilla content comes after modded content: " + key + " in " + registry.key().identifier(), null);
            }
            replacements[id - first] = registry.getId(replacement(registry, entry));
         }
      }
      ((Numbered)registry).companion$replaceFrom(first, replacements);
      Companion.LOGGER.debug("Hiding {} entries of {} from players without Legacy4J", replacements.length, registry.key().identifier());
   }

   private static void prepareBlockStates() {
      int size = Block.BLOCK_STATE_REGISTRY.size();
      int first = 0;
      while (first < size && isVanilla(BuiltInRegistries.BLOCK.getKey(Block.BLOCK_STATE_REGISTRY.byId(first).getBlock()))) {
         first++;
      }
      if (first == size) {
         return;
      }
      int[] replacements = new int[size - first];
      TreeSet<String> unknown = new TreeSet<>();
      for (int id = first; id < size; id++) {
         BlockState state = Block.BLOCK_STATE_REGISTRY.byId(id);
         Block block = state.getBlock();
         if (!REPLACEMENTS.containsKey(BuiltInRegistries.BLOCK.getKey(block).toString())) {
            unknown.add(BuiltInRegistries.BLOCK.getKey(block).toString());
         }
         replacements[id - first] = Block.BLOCK_STATE_REGISTRY.getId(replacement(BuiltInRegistries.BLOCK, block).withPropertiesOf(state));
      }
      ((Numbered)(Object)Block.BLOCK_STATE_REGISTRY).companion$replaceFrom(first, replacements);
      if (!unknown.isEmpty()) {
         Companion.LOGGER.warn("Players without Legacy4J will see stone in place of these blocks: {}", unknown);
      }
   }

   private static <T> T replacement(Registry<T> registry, T entry) {
      String name = REPLACEMENTS.get(registry.getKey(entry).toString());
      if (name == null || !registry.containsKey(Identifier.parse(name))) {
         name = FALLBACKS.get(registry.key().identifier().toString());
      }
      return name == null ? registry.byId(0) : registry.getValue(Identifier.parse(name));
   }

   /** Item stacks in chat and in block data are saved by name instead of by number. */
   public static <T> Codec<T> byName(Registry<T> registry, Codec<T> codec) {
      return Codec.of(codec.comap(entry -> isActive() && isModded(registry, entry) ? replacement(registry, entry) : entry), codec);
   }

   public static <T> Codec<Holder<T>> holderByName(Registry<T> registry, Codec<Holder<T>> codec) {
      return Codec.of(codec.comap(
         holder -> isActive() && isModded(registry, holder.value()) ? registry.wrapAsHolder(replacement(registry, holder.value())) : holder
      ), codec);
   }

   public static <A> Codec<A> uncached(Codec<A> cached, Codec<A> codec) {
      return Codec.of(new Encoder<A>() {
         @Override
         public <T> DataResult<T> encode(A input, DynamicOps<T> ops, T prefix) {
            return (isActive() ? codec : cached).encode(input, ops, prefix);
         }
      }, cached);
   }

   private static <T> boolean isModded(Registry<T> registry, T entry) {
      Identifier key = registry.getKey(entry);
      return key != null && !isVanilla(key);
   }

   /** Modded item data has no counterpart, and a client can't skip data that it doesn't know. */
   public static DataComponentPatch withoutModdedData(DataComponentPatch patch) {
      return isActive() ? patch.forget(type -> isModded(BuiltInRegistries.DATA_COMPONENT_TYPE, type)) : patch;
   }

   public static <B extends ByteBuf> StreamCodec<B, DataComponentPatch> withoutModdedData(StreamCodec<B, DataComponentPatch> codec) {
      return StreamCodec.of((buffer, patch) -> codec.encode(buffer, withoutModdedData(patch)), codec);
   }

   /** Statistics are looked up twice, so replacing one could overwrite the number of a real one. */
   public static Packet<?> withoutModdedStats(Packet<?> packet) {
      if (!(packet instanceof ClientboundAwardStatsPacket stats)) {
         return packet;
      }
      Object2IntMap<Stat<?>> kept = new Object2IntOpenHashMap<>();
      for (Object2IntMap.Entry<Stat<?>> entry : stats.stats().object2IntEntrySet()) {
         if (isVanilla(entry.getKey())) {
            kept.put(entry.getKey(), entry.getIntValue());
         }
      }
      return new ClientboundAwardStatsPacket(kept);
   }

   private static <T> boolean isVanilla(Stat<T> stat) {
      return isVanilla(stat.getType().getRegistry().getKey(stat.getValue())) && isVanilla(BuiltInRegistries.STAT_TYPE.getKey(stat.getType()));
   }
}
