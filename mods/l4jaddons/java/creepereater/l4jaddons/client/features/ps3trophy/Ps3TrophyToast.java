package creepereater.l4jaddons.client.features.ps3trophy;

import creepereater.l4jaddons.client.features.sharedkeyboard.SmoothIconRenderer;
import creepereater.l4jaddons.client.features.sharedkeyboard.SmoothTextRenderer;
import creepereater.l4jaddons.client.features.toasts.SmoothToastShapes;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import wily.factoryapi.base.client.FactoryGuiGraphics;
import wily.legacy.client.LegacyOptions;
import wily.legacy.util.LegacySprites;

public final class Ps3TrophyToast {
   public static final int HEIGHT = 38;
   private static final int MIN_WIDTH = 232;
   private static final int MAX_WIDTH = 312;
   private static final int RIGHT_MARGIN = 12;
   private static final int TEXT_X = 47;
   private static final int TEXT_RIGHT_PADDING = 16;
   private static final int TITLE_SIZE = 10;
   private static final int BODY_SIZE = 10;
   private static final int ICON_SIZE = 28;
   private static final int ICON_X = 10;
   private static final int ICON_Y = 5;
   private static final int GRADE_ICON_SIZE = 12;
   private static final int BODY_TEXT_GAP = 4;
   private static final int OUTER_RADIUS = 9;
   private static final int INNER_RADIUS = 8;
   private static final int GLOW_RADIUS = 7;
   private static final SmoothTextRenderer TEXT = new SmoothTextRenderer();
   private static final SmoothIconRenderer ICONS = new SmoothIconRenderer(16);
   private static final SmoothToastShapes SHAPES = new SmoothToastShapes();
   private static final Component TITLE = Component.translatable("l4jaddons.toast.trophy.earned");
   private static final Identifier BRONZE = Identifier.fromNamespaceAndPath("l4jaddons", "textures/gui/toasts/ps3_trophy_bronze.png");
   private static final Identifier SILVER = Identifier.fromNamespaceAndPath("l4jaddons", "textures/gui/toasts/ps3_trophy_silver.png");
   private static final Identifier GOLD = Identifier.fromNamespaceAndPath("l4jaddons", "textures/gui/toasts/ps3_trophy_gold.png");
   private static final Identifier PLATINUM = Identifier.fromNamespaceAndPath("l4jaddons", "textures/gui/toasts/ps3_trophy_platinum.png");

   private Ps3TrophyToast() {
   }

   public static int width(DisplayInfo display) {
      int bodyWidth = 16 + TEXT.width(body(display), 10);
      int textWidth = Math.max(TEXT.width(TITLE.getString(), 10), bodyWidth);
      return clamp(47 + textWidth + 16, 232, 312);
   }

   public static float x(int screenWidth, int width, float visiblePortion) {
      float progress = ease(visiblePortion);
      return screenWidth - 12 - width + (width + 12) * (1.0F - progress);
   }

   public static float y(int firstSlotIndex) {
      return (LegacyOptions.getUIMode().isSD() ? 12.0F : 30.0F) + firstSlotIndex * 30.0F;
   }

   public static void render(GuiGraphicsExtractor graphics, DisplayInfo display, Identifier advancementId, int width, float visiblePortion) {
      float progress = ease(visiblePortion);
      if (!(progress <= 0.0F)) {
         Identifier gradeIcon = gradeIcon(advancementId, display);
         SHAPES.roundRect(graphics, 0, 0, width, 38, 9, fade(-1459617793, progress));
         SHAPES.roundRect(graphics, 1, 1, width - 2, 36, 8, fade(-535028706, progress));
         SHAPES.roundRect(graphics, 2, 2, width - 4, 13, 7, fade(809122366, progress));
         drawAdvancementIcon(graphics, display);
         drawText(graphics, display, gradeIcon, width, progress);
      }
   }

   private static void drawText(GuiGraphicsExtractor graphics, DisplayInfo display, Identifier gradeIcon, int width, float progress) {
      int alpha = Math.round(clamp((progress - 0.25F) / 0.25F, 0.0F, 1.0F) * 255.0F);
      if (alpha > 0) {
         int color = alpha << 24 | 16777215;
         int bodyColor = alpha << 24 | 14211288;
         int maxWidth = width - 47 - 16;
         graphics.pose().pushMatrix();
         graphics.pose().translate(47.0F, 6.0F);
         TEXT.draw(graphics, TITLE.getString(), 0, 0, color, 10);
         ICONS.draw(graphics, gradeIcon, 0, 14, 12, 12);
         TEXT.draw(graphics, fit(body(display), maxWidth - 12 - 4, 10), 16, 14, bodyColor, 10);
         graphics.pose().popMatrix();
      }
   }

   private static void drawAdvancementIcon(GuiGraphicsExtractor graphics, DisplayInfo display) {
      ItemStack icon = display.icon().create();
      FactoryGuiGraphics.of(graphics).blitSprite(LegacySprites.SMALL_PANEL, 10, 5, 28, 28);
      graphics.item(icon, 16, 11);
   }

   private static Identifier gradeIcon(Identifier advancementId, DisplayInfo display) {
      int roll = Math.floorMod(seed(advancementId, display), 100);
      if (roll < 2) {
         return PLATINUM;
      } else if (roll < 10) {
         return GOLD;
      } else {
         return roll < 30 ? SILVER : BRONZE;
      }
   }

   private static int seed(Identifier advancementId, DisplayInfo display) {
      return advancementId != null ? advancementId.toString().hashCode() : body(display).hashCode();
   }

   private static String body(DisplayInfo display) {
      return display.title().getString();
   }

   private static String fit(String text, int maxWidth, int size) {
      if (TEXT.width(text, size) <= maxWidth) {
         return text;
      } else {
         String ellipsis = "...";
         String value = text;

         while (!value.isEmpty() && TEXT.width(value + ellipsis, size) > maxWidth) {
            int end = value.offsetByCodePoints(value.length(), -1);
            value = value.substring(0, end);
         }

         return value + ellipsis;
      }
   }

   private static int fade(int color, float progress) {
      int alpha = Math.round((color >>> 24 & 0xFF) * clamp(progress, 0.0F, 1.0F));
      return alpha << 24 | color & 16777215;
   }

   private static int clamp(int value, int min, int max) {
      return Math.max(min, Math.min(max, value));
   }

   private static float clamp(float value, float min, float max) {
      return Math.max(min, Math.min(max, value));
   }

   private static float ease(float value) {
      float clamped = clamp(value, 0.0F, 1.0F);
      float inverse = 1.0F - clamped;
      return 1.0F - inverse * inverse * inverse;
   }
}
