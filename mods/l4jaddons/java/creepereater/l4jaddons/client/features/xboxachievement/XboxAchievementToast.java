package creepereater.l4jaddons.client.features.xboxachievement;

import creepereater.l4jaddons.client.features.sharedkeyboard.SmoothIconRenderer;
import creepereater.l4jaddons.client.features.sharedkeyboard.SmoothTextRenderer;
import creepereater.l4jaddons.client.features.toasts.SmoothToastShapes;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import wily.legacy.client.LegacyOptions;

public final class XboxAchievementToast {
   public static final int HEIGHT = 46;
   private static final int MIN_WIDTH = 238;
   private static final int MAX_WIDTH = 330;
   private static final int TEXT_X = 50;
   private static final int TEXT_RIGHT_PADDING = 18;
   private static final int TEXT_SIZE = 11;
   private static final int ICON_CENTER_X = 23;
   private static final int ICON_CENTER_Y = 23;
   private static final int QUADRANT_SIZE = 34;
   private static final int LOGO_SIZE = 24;
   private static final int BADGE_SIZE = 28;
   private static final int GLOW_RADIUS = 9;
   private static final long FIRST_SWITCH_TIME = 900L;
   private static final long ICON_PHASE_TIME = 2200L;
   private static final long PULSE_TIME = 280L;
   private static final SmoothTextRenderer TEXT = new SmoothTextRenderer();
   private static final SmoothIconRenderer ICONS = new SmoothIconRenderer(16);
   private static final SmoothToastShapes SHAPES = new SmoothToastShapes();
   private static final Component TITLE = Component.translatable("l4jaddons.toast.achievement.unlocked").withStyle(ChatFormatting.BOLD);
   private static final Identifier TROPHY_BADGE = Identifier.fromNamespaceAndPath("l4jaddons", "textures/gui/toasts/xbox360_trophy_badge.png");
   private static final Identifier LOGO = Identifier.fromNamespaceAndPath("l4jaddons", "textures/gui/toasts/xbox360_logo.png");
   private static final Identifier QUADRANTS = Identifier.fromNamespaceAndPath("l4jaddons", "textures/gui/toasts/xbox360_quadrants.png");

   private XboxAchievementToast() {
   }

   public static int width(Font font, DisplayInfo display) {
      int textWidth = Math.max(TEXT.width(TITLE.getString(), 11), TEXT.width(body(display), 11));
      return clamp(50 + textWidth + 18, 238, 330);
   }

   public static float y(int firstSlotIndex) {
      return (LegacyOptions.getUIMode().isSD() ? 20.0F : 50.0F) + firstSlotIndex * 32.0F;
   }

   public static void render(GuiGraphicsExtractor graphics, Font font, DisplayInfo display, int width, long time, float visiblePortion) {
      float progress = ease(visiblePortion);
      int currentWidth = Math.round(width * progress);
      if (currentWidth > 0) {
         graphics.enableScissor(0, 0, currentWidth, 46);
         SHAPES.capsule(graphics, 0, 0, currentWidth, 46, -1193746465);
         SHAPES.capsule(graphics, 1, 1, currentWidth - 2, 44, -535093986);
         SHAPES.roundRect(graphics, 3, 3, currentWidth - 6, 18, 9, 809123647);
         drawIcon(graphics, progress, time);
         drawText(graphics, display, width, progress);
         graphics.disableScissor();
      }
   }

   private static void drawIcon(GuiGraphicsExtractor graphics, float progress, long time) {
      float pulse = 1.0F + pulse(time) * 0.12F;
      graphics.pose().pushMatrix();
      graphics.pose().translate(23.0F, 23.0F);
      graphics.pose().scale(pulse, pulse);
      graphics.pose().translate(-23.0F, -23.0F);
      int quadrantX = 6;
      int quadrantY = 6;
      ICONS.draw(graphics, QUADRANTS, quadrantX, quadrantY, 34, 34);
      if (showLogo(progress, time)) {
         int logoX = 11;
         int logoY = 11;
         ICONS.draw(graphics, LOGO, logoX, logoY, 24, 24);
         graphics.pose().popMatrix();
      } else {
         int badgeX = 9;
         int badgeY = 9;
         ICONS.draw(graphics, TROPHY_BADGE, badgeX, badgeY, 28, 28);
         graphics.pose().popMatrix();
      }
   }

   private static void drawText(GuiGraphicsExtractor graphics, DisplayInfo display, int width, float progress) {
      int alpha = Math.round((float)clamp((int)((progress - 0.35F) / 0.25F * 255.0F), 0, 255));
      if (alpha > 0) {
         int color = alpha << 24 | 16777215;
         int maxWidth = width - 50 - 18;
         graphics.pose().pushMatrix();
         graphics.pose().translate(50.0F, 9.0F);
         TEXT.draw(graphics, TITLE.getString(), 0, 0, color, 11);
         TEXT.draw(graphics, fit(body(display), maxWidth, 11), 0, 14, color, 11);
         graphics.pose().popMatrix();
      }
   }

   private static String body(DisplayInfo display) {
      return score(display) + "G - " + display.title().getString();
   }

   private static int score(DisplayInfo display) {
      AdvancementType type = display.type();
      if (type == AdvancementType.CHALLENGE) {
         return 30;
      } else {
         return type == AdvancementType.GOAL ? 20 : 10;
      }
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

   private static int clamp(int value, int min, int max) {
      return Math.max(min, Math.min(max, value));
   }

   private static float ease(float value) {
      float clamped = Math.max(0.0F, Math.min(1.0F, value));
      float inverse = 1.0F - clamped;
      return 1.0F - inverse * inverse * inverse;
   }

   private static boolean showLogo(float progress, long time) {
      if (!(progress < 1.0F) && time >= 900L) {
         long cycle = (time - 900L) / 2200L;
         return cycle % 2L == 1L;
      } else {
         return true;
      }
   }

   private static float pulse(long time) {
      if (time < 900L) {
         return 0.0F;
      } else {
         long phaseTime = (time - 900L) % 2200L;
         return phaseTime >= 280L ? 0.0F : (float)Math.sin(Math.PI * phaseTime / 280.0);
      }
   }
}
