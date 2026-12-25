package creepereater.l4jaddons.client.features.legacypotions;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import wily.legacy.client.screen.CreativeModeScreen;

public final class LegacyPotionCreativeInventory {
   private static final int[] GLOBAL_LEVEL_STEPS = new int[]{1, 2, 3};
   private static final Map<String, LegacyPotionCreativeInventory.PotionGroup> GROUPS = new LinkedHashMap<>();
   private static int globalLevelStep;
   private static boolean hasCycled;
   private static long lastCycleAt;

   private LegacyPotionCreativeInventory() {
   }

   public static void resetCreativeSession() {
      GROUPS.clear();
      globalLevelStep = 0;
      hasCycled = false;
      lastCycleAt = 0L;
   }

   public static List<ItemStack> collapsePotionVariants(List<ItemStack> original) {
      List<LegacyPotionCreativeInventory.CollapsedEntry> collapsed = new ArrayList<>();
      Set<String> seenPotionGroups = new HashSet<>();

      for (ItemStack stack : original) {
         String key = groupKey(stack);
         if (key == null) {
            collapsed.add(new LegacyPotionCreativeInventory.CollapsedEntry(null, stack));
         } else {
            LegacyPotionCreativeInventory.PotionGroup group = GROUPS.computeIfAbsent(key, unused -> new LegacyPotionCreativeInventory.PotionGroup());
            group.add(stack);
            if (seenPotionGroups.add(key)) {
               collapsed.add(new LegacyPotionCreativeInventory.CollapsedEntry(key, stack));
            }
         }
      }

      List<ItemStack> result = new ArrayList<>();

      for (LegacyPotionCreativeInventory.CollapsedEntry entry : collapsed) {
         LegacyPotionCreativeInventory.PotionGroup group = entry.key() == null ? null : GROUPS.get(entry.key());
         result.add(group == null ? entry.stack() : group.selected(entry.stack()));
      }

      return result;
   }

   public static boolean cycleAllPotionVariants(List<List<ItemStack>> displayListing, Runnable refillGrid) {
      if (!canCyclePotionVariants()) {
         return false;
      } else {
         long now = System.currentTimeMillis();
         if (now - lastCycleAt < 180L) {
            return false;
         } else {
            lastCycleAt = now;
            globalLevelStep = (globalLevelStep + 1) % GLOBAL_LEVEL_STEPS.length;
            hasCycled = true;

            for (Entry<String, LegacyPotionCreativeInventory.PotionGroup> entry : GROUPS.entrySet()) {
               ItemStack selected = entry.getValue().selected(ItemStack.EMPTY);
               replaceInDisplayListings(displayListing, entry.getKey(), selected);
               replaceInGrid(CreativeModeScreen.creativeModeGrid, entry.getKey(), selected);
            }

            refillGrid.run();
            return true;
         }
      }
   }

   public static boolean canCyclePotionVariants() {
      return GROUPS.values().stream().anyMatch(LegacyPotionCreativeInventory.PotionGroup::canCycle);
   }

   private static void replaceInDisplayListings(List<List<ItemStack>> displayListing, String key, ItemStack selected) {
      for (List<ItemStack> list : displayListing) {
         for (int i = 0; i < list.size(); i++) {
            if (key.equals(groupKey(list.get(i)))) {
               list.set(i, selected.copy());
            }
         }
      }
   }

   private static void replaceInGrid(Container grid, String key, ItemStack selected) {
      for (int i = 0; i < grid.getContainerSize(); i++) {
         if (key.equals(groupKey(grid.getItem(i)))) {
            grid.setItem(i, selected.copy());
         }
      }
   }

   private static String groupKey(ItemStack stack) {
      if (!isPotionStack(stack)) {
         return null;
      } else {
         PotionContents contents = (PotionContents)stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
         Holder<Potion> potion = (Holder<Potion>)contents.potion().orElse(null);
         if (potion instanceof Reference<Potion> reference) {
            Identifier itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
            Identifier potionId = reference.key().identifier();
            return itemId + "|" + potionId.getNamespace() + ":" + basePotionPath(potionId.getPath());
         } else {
            return null;
         }
      }
   }

   private static boolean isPotionStack(ItemStack stack) {
      Item item = stack.getItem();
      return item == Items.POTION || item == Items.SPLASH_POTION || item == Items.LINGERING_POTION || item == Items.TIPPED_ARROW;
   }

   private static String basePotionPath(String path) {
      if (path.startsWith("strong_")) {
         return path.substring("strong_".length());
      } else {
         return path.startsWith("long_") ? path.substring("long_".length()) : path;
      }
   }

   private static int potionLevel(ItemStack stack) {
      PotionContents contents = (PotionContents)stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
      Holder<Potion> potion = (Holder<Potion>)contents.potion().orElse(null);
      if (potion instanceof Reference<Potion> reference) {
         String path = reference.key().identifier().getPath();
         if (path.startsWith("strong_")) {
            return 2;
         } else if (path.startsWith("long_")) {
            return 3;
         } else {
            return ((Potion)potion.value()).getEffects().isEmpty() ? 0 : 1;
         }
      } else {
         return 0;
      }
   }

   private record CollapsedEntry(String key, ItemStack stack) {
   }

   private static final class PotionGroup {
      private final List<ItemStack> variants = new ArrayList<>();

      private boolean canCycle() {
         return this.variants.size() > 1;
      }

      private void add(ItemStack stack) {
         if (!this.variants.stream().anyMatch(variant -> ItemStack.isSameItemSameComponents(variant, stack))) {
            this.variants.add(stack.copy());
            this.variants.sort(Comparator.comparingInt(LegacyPotionCreativeInventory::potionLevel));
         }
      }

      private ItemStack selected(ItemStack representative) {
         if (!LegacyPotionCreativeInventory.hasCycled && !representative.isEmpty()) {
            return representative.copy();
         } else {
            int targetLevel = LegacyPotionCreativeInventory.GLOBAL_LEVEL_STEPS[LegacyPotionCreativeInventory.globalLevelStep];
            return this.variants
               .stream()
               .filter(variant -> LegacyPotionCreativeInventory.potionLevel(variant) == targetLevel)
               .findFirst()
               .orElseGet(() -> this.closest(targetLevel, representative))
               .copy();
         }
      }

      private ItemStack closest(int targetLevel, ItemStack representative) {
         ItemStack selected = ItemStack.EMPTY;
         int selectedLevel = Integer.MIN_VALUE;

         for (ItemStack variant : this.variants) {
            int level = LegacyPotionCreativeInventory.potionLevel(variant);
            if (level <= targetLevel && level > selectedLevel) {
               selected = variant;
               selectedLevel = level;
            }
         }

         return !selected.isEmpty()
            ? selected
            : this.variants.stream().min(Comparator.comparingInt(LegacyPotionCreativeInventory::potionLevel)).orElse(representative);
      }
   }
}
