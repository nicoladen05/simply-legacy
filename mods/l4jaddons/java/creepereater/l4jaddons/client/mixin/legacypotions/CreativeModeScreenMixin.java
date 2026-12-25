package creepereater.l4jaddons.client.mixin.legacypotions;

import wily.legacy.client.control.tooltip.ControlTooltipList;
import creepereater.l4jaddons.client.config.L4JAddonsConfig;
import creepereater.l4jaddons.client.features.legacypotions.LegacyPotionCreativeInput;
import creepereater.l4jaddons.client.features.legacypotions.LegacyPotionCreativeInventory;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import wily.legacy.client.control.BindingState;
import wily.legacy.client.screen.CreativeModeScreen;
import wily.legacy.client.screen.TabList;
import wily.legacy.client.screen.CreativeModeScreen.CreativeModeMenu;

@Mixin({CreativeModeScreen.class})
abstract class CreativeModeScreenMixin extends AbstractContainerScreen<CreativeModeMenu> {
   private static final String BREWING_TAB = "legacy.container.tab.brewing";
   @Shadow
   @Final
   protected List<List<ItemStack>> displayListing;
   @Shadow
   @Final
   protected EditBox searchBox;
   @Shadow
   @Final
   protected TabList tabList;

   private CreativeModeScreenMixin(CreativeModeMenu menu, Inventory inventory, Component title) {
      super(menu, inventory, title);
   }

   @Shadow
   public abstract void fillCreativeGrid();

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")}
   )
   private void l4jaddons$collapsePotionVariants(Player player, CallbackInfo ci) {
      if (L4JAddonsConfig.legacyPotionCreativeStorage()) {
         LegacyPotionCreativeInventory.resetCreativeSession();

         for (int i = 0; i < this.displayListing.size(); i++) {
            this.displayListing.set(i, LegacyPotionCreativeInventory.collapsePotionVariants(this.displayListing.get(i)));
         }
      }
   }

   @Inject(
      method = {"getItemsSearchResult"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private static void l4jaddons$collapsePotionSearchResults(Minecraft minecraft, String value, CallbackInfoReturnable<List<ItemStack>> cir) {
      if (L4JAddonsConfig.legacyPotionCreativeStorage()) {
         cir.setReturnValue(LegacyPotionCreativeInventory.collapsePotionVariants((List<ItemStack>)cir.getReturnValue()));
      }
   }

   @Inject(
      method = {"addControlTooltips"},
      at = {@At("TAIL")}
   )
   private void l4jaddons$addPotionCycleTooltip(ControlTooltipList renderer, CallbackInfo ci) {
      if (L4JAddonsConfig.legacyPotionCreativeStorage() && LegacyPotionCreativeInventory.canCyclePotionVariants() && this.l4jaddons$isBrewingTab()) {
         renderer.add(LegacyPotionCreativeInput.CYCLE_POTION_LEVEL, () -> Component.translatable("key.l4jaddons.cycle_potion_level"));
      }
   }

   @Inject(
      method = {"keyPressed"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void l4jaddons$cyclePotionVariantByKey(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
      if (L4JAddonsConfig.legacyPotionCreativeStorage()
         && !this.searchBox.isFocused()
         && this.l4jaddons$isBrewingTab()
         && LegacyPotionCreativeInput.matches(event)) {
         if (this.l4jaddons$cyclePotionVariants()) {
            cir.setReturnValue(true);
         }
      }
   }

   @Inject(
      method = {"bindingStateTick"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void l4jaddons$cyclePotionVariantByController(BindingState state, CallbackInfo ci) {
      if (L4JAddonsConfig.legacyPotionCreativeStorage() && this.l4jaddons$isBrewingTab() && LegacyPotionCreativeInput.matches(state) && state.justPressed) {
         if (this.l4jaddons$cyclePotionVariants()) {
            state.block();
            ci.cancel();
         }
      }
   }

   private boolean l4jaddons$cyclePotionVariants() {
      return LegacyPotionCreativeInventory.cycleAllPotionVariants(this.displayListing, this::fillCreativeGrid);
   }

   private boolean l4jaddons$isBrewingTab() {
      return this.tabList.selected != null
         && this.tabList.selected.getMessage().getContents() instanceof TranslatableContents contents
         && "legacy.container.tab.brewing".equals(contents.getKey());
   }
}
