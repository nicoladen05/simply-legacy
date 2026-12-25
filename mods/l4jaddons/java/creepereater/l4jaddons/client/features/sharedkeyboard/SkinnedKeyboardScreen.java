package creepereater.l4jaddons.client.features.sharedkeyboard;

import wily.legacy.client.control.tooltip.ControlTooltipList;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import wily.legacy.client.LegacyResourceManager;
import wily.legacy.client.control.BindingState;
import wily.legacy.client.control.ControllerBinding;
import wily.legacy.client.control.ControllerManager;
import wily.legacy.client.control.BindingState.Axis;
import wily.legacy.client.screen.KeyboardScreen;
import wily.legacy.client.screen.LegacyScreen;
import wily.legacy.util.client.LegacySoundUtil;

public abstract class SkinnedKeyboardScreen<T> extends LegacyScreen {
   private static final double PAN_SPEED = 220.0;
   private static final double PAN_LIMIT_X = 500.0;
   private static final double PAN_LIMIT_Y = 320.0;
   protected final List<KeyboardSlot<T>> slots = new ArrayList<>();
   protected final SmoothTextRenderer text;
   protected final SmoothIconRenderer icons = new SmoothIconRenderer();
   protected final KeyboardInput input;
   protected final KeyboardLayout keyLayout;
   protected KeyboardPage page = KeyboardPage.LETTERS;
   protected boolean caps;
   protected int selected;
   protected long openedAt;
   protected long closingAt = -1L;
   protected boolean finishingClose;
   private double panX;
   private double panY;
   private long lastPanNanos;
   private final long openDuration;
   private final long closeDuration;
   private final double baseWidth;
   private final double baseHeight;
   private final KeyboardSoundSet sounds;

   protected SkinnedKeyboardScreen(
      Screen parent,
      Supplier<GuiEventListener> listenerSupplier,
      KeyboardLayout keyLayout,
      SmoothTextRenderer text,
      KeyboardSoundSet sounds,
      long openDuration,
      long closeDuration,
      double baseWidth,
      double baseHeight
   ) {
      super(parent, KeyboardScreen.KEYBOARD);
      this.input = new KeyboardInput(listenerSupplier, () -> this.parent);
      this.keyLayout = keyLayout;
      this.text = text;
      this.sounds = sounds;
      this.openDuration = openDuration;
      this.closeDuration = closeDuration;
      this.baseWidth = baseWidth;
      this.baseHeight = baseHeight;
   }

   protected void init() {
      super.init();
      this.beforeBuildSlots();
      boolean firstOpen = this.openedAt == 0L;
      this.slots.clear();
      this.buildSlots();
      this.selected = Math.max(0, Math.min(this.selected, this.slots.size() - 1));
      this.afterBuildSlots();
      if (firstOpen) {
         this.preloadStaticAssets();
         this.openedAt = System.currentTimeMillis();
      }
   }

   protected void beforeBuildSlots() {
   }

   protected void afterBuildSlots() {
   }

   protected void preloadStaticAssets() {
   }

   protected abstract void buildSlots();

   protected abstract boolean moveSelection(int var1, int var2);

   public void tick() {
      super.tick();
      if (this.isClosing() && System.currentTimeMillis() - this.closingAt >= this.closeDuration) {
         this.finishClose();
      }
   }

   public boolean charTyped(CharacterEvent event) {
      if (!this.canInteract()) {
         return true;
      } else if (event.codepointAsString().isEmpty()) {
         return super.charTyped(event);
      } else {
         this.typeText(event.codepointAsString());
         return true;
      }
   }

   protected final boolean handleCommonKeyPressed(KeyEvent keyEvent) {
      return switch (keyEvent.key()) {
         case InputConstants.KEY_SPACE -> this.typeText(" ");
         case InputConstants.KEY_LBRACKET -> this.togglePage(KeyboardPage.SYMBOLS);
         case InputConstants.KEY_RBRACKET -> this.togglePage(KeyboardPage.ACCENTS);
         case InputConstants.KEY_ESCAPE -> this.closeKeyboard();
         case InputConstants.KEY_RETURN, InputConstants.KEY_NUMPADENTER -> this.activateSelected();
         case InputConstants.KEY_BACKSPACE -> this.backspace();
         case InputConstants.KEY_RIGHT -> this.moveSelection(1, 0);
         case InputConstants.KEY_LEFT -> this.moveSelection(-1, 0);
         case InputConstants.KEY_DOWN -> this.moveSelection(0, 1);
         case InputConstants.KEY_UP -> this.moveSelection(0, -1);
         case InputConstants.KEY_LSHIFT, InputConstants.KEY_RSHIFT -> this.toggleCaps();
         default -> false;
      };
   }

   public void bindingStateTick(BindingState state) {
      if (this.canInteract()) {
         if (LegacyResourceManager.shiftBinding != null && state.is(LegacyResourceManager.shiftBinding) && state.canClick()) {
            this.toggleCaps();
         } else if (state.is(ControllerBinding.LEFT_BUMPER) && state.canClick()) {
            this.leftBumper();
         } else if (state.is(ControllerBinding.RIGHT_BUMPER) && state.canClick()) {
            this.rightBumper();
         } else if (state.is(ControllerBinding.START) && state.canClick()) {
            this.closeKeyboard();
         }
      }
   }

   private void panWithRightStick() {
      long now = System.nanoTime();
      double seconds = this.lastPanNanos == 0L ? 0.0 : Math.min(0.05, (now - this.lastPanNanos) / 1.0E9);
      this.lastPanNanos = now;
      Axis stick = (Axis)ControllerBinding.RIGHT_STICK.state();
      if (this.canInteract() && stick.pressed) {
         double dx = stick.x * 220.0 * seconds;
         double dy = stick.y * 220.0 * seconds;
         if (dx != 0.0 || dy != 0.0) {
            this.panX = this.clamp(this.panX + dx, -500.0, 500.0);
            this.panY = this.clamp(this.panY + dy, -320.0, 320.0);
            stick.block();
         }
      }
   }

   protected void leftBumper() {
      this.sendKey(InputConstants.KEY_LEFT);
   }

   protected void rightBumper() {
      this.sendKey(InputConstants.KEY_RIGHT);
   }

   public boolean onceClickBindings(BindingState state) {
      return true;
   }

   public void simulateKeyAction(ControllerManager manager, BindingState state) {
      if (this.canInteract()) {
         if (state.is(ControllerBinding.DOWN_BUTTON) && state.canClick()) {
            this.activateSelected();
         } else if (state.is(ControllerBinding.RIGHT_BUTTON) && state.canClick()) {
            this.closeKeyboard();
         } else if (state.is(ControllerBinding.LEFT_BUTTON) && state.canClick()) {
            this.backspace();
         } else if (state.is(ControllerBinding.UP_BUTTON) && state.canClick()) {
            this.typeText(" ");
         } else if (state.is(ControllerBinding.LEFT_TRIGGER) && state.canClick()) {
            this.togglePage(KeyboardPage.SYMBOLS);
         } else if (state.is(ControllerBinding.RIGHT_TRIGGER) && state.canClick()) {
            this.togglePage(KeyboardPage.ACCENTS);
         }
      }
   }

   public void resize(Minecraft minecraft, int width, int height) {
      this.onClose();
   }

   public void onClose() {
      if (this.finishingClose) {
         super.onClose();
      } else if (!this.isClosing()) {
         this.closingAt = System.currentTimeMillis();
      }
   }

   public void removed() {
      this.icons.close();
      super.removed();
   }

   public boolean isPauseScreen() {
      return this.parent == null || this.parent.isPauseScreen();
   }

   public void addControlTooltips(ControlTooltipList renderer) {
      renderer.clear();
   }

   protected abstract boolean activateSelected();

   protected void setPage(KeyboardPage page) {
      if (this.page != page) {
         this.page = page;
         this.playAction();
      }
   }

   protected boolean togglePage(KeyboardPage target) {
      this.setPage(this.page == target ? KeyboardPage.LETTERS : target);
      return true;
   }

   protected boolean cyclePage() {
      this.page = switch (this.page) {
         case LETTERS -> KeyboardPage.SYMBOLS;
         case SYMBOLS -> KeyboardPage.ACCENTS;
         case ACCENTS -> KeyboardPage.LETTERS;
      };
      this.playAction();
      return true;
   }

   protected boolean toggleCaps() {
      this.caps = !this.caps;
      if (this.caps) {
         this.playKeyboardSound(this.sounds.toggle(), 0.28F);
      } else {
         this.playKeyboardSound(this.sounds.toggle(), 0.24F);
      }

      return true;
   }

   protected boolean backspace() {
      if (this.input.sendTargetKey(InputConstants.KEY_BACKSPACE)) {
         this.playKeyboardSound(this.sounds.back(), 0.26F);
      }

      return true;
   }

   protected boolean sendKey(int key) {
      if (this.input.sendKey(key)) {
         this.playAction();
      }

      return true;
   }

   protected boolean typeText(String text) {
      if (this.input.type(text)) {
         if (" ".equals(text)) {
            this.playKeyboardSound(this.sounds.select(), 0.22F);
         } else {
            this.playKeyboardSound(this.sounds.select(), 0.18F);
         }
      }

      return true;
   }

   protected boolean closeKeyboard() {
      this.onClose();
      return true;
   }

   protected void finishClose() {
      if (!this.finishingClose) {
         this.finishingClose = true;
         super.onClose();
      }
   }

   protected GuiEventListener target() {
      return this.input.target();
   }

   protected KeyboardInput.InputView inputView(int maxWidth, int size) {
      return this.input.view(maxWidth, size, this::textAdvance);
   }

   protected KeyboardInput.InputView stableInputView(int maxWidth, int size) {
      return this.input.view(maxWidth, size, this::stableTextAdvance);
   }

   protected String keyLabel(int row, int col) {
      return this.keyLayout.label(this.page, this.caps, row, col);
   }

   protected KeyboardFrame layout() {
      return this.layout(true);
   }

   protected KeyboardFrame fixedLayout() {
      return this.layout(false);
   }

   private KeyboardFrame layout(boolean movable) {
      if (movable) {
         this.panWithRightStick();
      }

      double scale = Math.min(this.width / this.baseWidth, this.height / this.baseHeight);
      int drawWidth = (int)Math.round(this.baseWidth * scale);
      int drawHeight = (int)Math.round(this.baseHeight * scale);
      int left = (this.width - drawWidth) / 2 + (movable ? (int)Math.round(this.panX * scale) : 0);
      int top = (this.height - drawHeight) / 2 + (movable ? (int)Math.round(this.panY * scale) : 0);
      return new KeyboardFrame(left, top, drawWidth, drawHeight, scale);
   }

   protected KeyboardRect scale(KeyboardFrame frame, KeyboardSlot<T> slot) {
      return this.scale(frame, slot.x, slot.y, slot.width, slot.height);
   }

   protected KeyboardRect scale(KeyboardFrame frame, double x, double y, double width, double height) {
      return new KeyboardRect(this.scaleX(frame, x), this.scaleY(frame, y), this.scaleWidth(frame, width), this.scaleHeight(frame, height));
   }

   protected KeyboardRect inset(KeyboardRect rect, int amount) {
      return new KeyboardRect(rect.x + amount, rect.y + amount, rect.width - amount * 2, rect.height - amount * 2);
   }

   protected int scaleX(KeyboardFrame frame, double value) {
      return frame.left + (int)Math.round(value * frame.scale);
   }

   protected int scaleY(KeyboardFrame frame, double value) {
      return frame.top + (int)Math.round(value * frame.scale);
   }

   protected int scaleWidth(KeyboardFrame frame, double value) {
      return (int)Math.round(value * frame.scale);
   }

   protected int scaleHeight(KeyboardFrame frame, double value) {
      return (int)Math.round(value * frame.scale);
   }

   protected int scaleScreenY(double value) {
      return Math.round((float)(value * this.height / this.baseHeight));
   }

   protected int scaleScreenHeight(double value) {
      return Math.max(1, Math.round((float)(value * this.height / this.baseHeight)));
   }

   protected int slotAt(double mouseX, double mouseY) {
      KeyboardFrame frame = this.layout();

      for (int i = 0; i < this.slots.size(); i++) {
         KeyboardRect rect = this.scale(frame, this.slots.get(i));
         if (mouseX >= rect.x && mouseX < rect.x + rect.width && mouseY >= rect.y && mouseY < rect.y + rect.height) {
            return i;
         }
      }

      return -1;
   }

   protected void blit(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, int width, int height, int sourceWidth, int sourceHeight) {
      graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0.0F, 0.0F, width, height, sourceWidth, sourceHeight, sourceWidth, sourceHeight);
   }

   protected void fillRect(GuiGraphicsExtractor graphics, KeyboardRect rect, int color) {
      graphics.fill(rect.x, rect.y, rect.x + rect.width, rect.y + rect.height, color);
   }

   protected void fillRect(GuiGraphicsExtractor graphics, KeyboardRect rect, int color, float alpha) {
      this.fillRect(graphics, rect, this.withAlpha(color, alpha));
   }

   protected void fillVerticalGradient(GuiGraphicsExtractor graphics, KeyboardRect rect, int topColor, int bottomColor, float alpha) {
      int height = Math.max(1, rect.height);

      for (int i = 0; i < height; i++) {
         float t = height == 1 ? 0.0F : (float)i / (height - 1);
         graphics.fill(rect.x, rect.y + i, rect.x + rect.width, rect.y + i + 1, this.withAlpha(this.mix(topColor, bottomColor, t), alpha));
      }
   }

   protected void drawOutline(GuiGraphicsExtractor graphics, KeyboardRect rect, int color, int thickness) {
      int right = rect.x + rect.width;
      int bottom = rect.y + rect.height;
      graphics.fill(rect.x, rect.y, right, rect.y + thickness, color);
      graphics.fill(rect.x, bottom - thickness, right, bottom, color);
      graphics.fill(rect.x, rect.y, rect.x + thickness, bottom, color);
      graphics.fill(right - thickness, rect.y, right, bottom, color);
   }

   protected int mix(int from, int to, float t) {
      int a = this.mixChannel(from >> 24 & 0xFF, to >> 24 & 0xFF, t);
      int r = this.mixChannel(from >> 16 & 0xFF, to >> 16 & 0xFF, t);
      int g = this.mixChannel(from >> 8 & 0xFF, to >> 8 & 0xFF, t);
      int b = this.mixChannel(from & 0xFF, to & 0xFF, t);
      return a << 24 | r << 16 | g << 8 | b;
   }

   protected int mixChannel(int from, int to, float t) {
      return Math.round(from + (to - from) * t);
   }

   protected void drawCentered(GuiGraphicsExtractor graphics, String text, KeyboardRect rect, int color, int size, float alpha) {
      int x = rect.x + (rect.width - this.textWidth(text, size)) / 2;
      int y = rect.y + (rect.height - this.textHeight(text, size)) / 2;
      this.drawText(graphics, text, x, y, color, size, alpha);
   }

   protected void drawText(GuiGraphicsExtractor graphics, String value, int x, int y, int color, int size) {
      this.text.draw(graphics, value, x, y, color, size);
   }

   protected void drawText(GuiGraphicsExtractor graphics, String value, int x, int y, int color, int size, float alpha) {
      if (alpha >= 0.92F) {
         this.drawText(graphics, value, x, y, color, size);
      }
   }

   protected void drawStableText(GuiGraphicsExtractor graphics, String value, int x, int y, int color, int size, float alpha) {
      if (alpha >= 0.92F) {
         this.text.drawStable(graphics, value, x, y, color, size);
      }
   }

   protected void preloadIcon(Identifier texture) {
      this.icons.preload(texture);
   }

   protected void drawIcon(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, int width, int height) {
      this.icons.draw(graphics, texture, x, y, width, height);
   }

   protected int textWidth(String value, int size) {
      return this.text.width(value, size);
   }

   protected int textAdvance(String value, int size) {
      return this.text.advance(value, size);
   }

   protected int stableTextAdvance(String value, int size) {
      return this.text.stableAdvance(value, size);
   }

   protected int textHeight(String value, int size) {
      return this.text.height(value, size);
   }

   protected int centeredTextY(KeyboardRect rect, int size) {
      return rect.y + Math.max(0, (rect.height - this.textHeight("Ag", size)) / 2);
   }

   protected int fitTextSize(String text, int maxWidth, int size, int minSize) {
      int value = size;

      while (value > minSize && this.textWidth(text, value) > maxWidth) {
         value--;
      }

      return value;
   }

   protected String trimStart(String text, int maxWidth, int size) {
      String value = text.replace('\n', ' ');

      while (!value.isEmpty() && this.textWidth(value, size) > maxWidth) {
         value = value.substring(1);
      }

      return value;
   }

   protected String trimEnd(String text, int maxWidth, int size) {
      String value = text.replace('\n', ' ');

      while (!value.isEmpty() && this.textWidth(value, size) > maxWidth) {
         value = value.substring(0, value.length() - 1);
      }

      return value;
   }

   protected KeyboardTransition transition() {
      long now = System.currentTimeMillis();
      if (this.isClosing()) {
         float progress = this.clamp((float)(now - this.closingAt) / (float)this.closeDuration);
         float eased = this.ease(progress);
         float uiAlpha = 1.0F - this.smooth(this.clamp(progress / 0.6F));
         float overlayAlpha = this.smooth(this.clamp((progress - 0.1F) / 0.9F));
         float boxScale = 1.0F - 0.5F * eased;
         return new KeyboardTransition(boxScale, overlayAlpha, uiAlpha);
      } else {
         float progress = this.clamp((float)(now - this.openedAt) / (float)this.openDuration);
         float eased = this.ease(progress);
         float uiAlpha = this.smooth(this.clamp((progress - 0.25F) / 0.75F));
         float overlayAlpha = 1.0F - this.smooth(this.clamp((progress - 0.35F) / 0.65F));
         float boxScale = 0.5F + 0.5F * eased;
         return new KeyboardTransition(boxScale, overlayAlpha, uiAlpha);
      }
   }

   protected KeyboardRect scaleCentered(KeyboardRect rect, float scale) {
      int width = Math.max(1, Math.round(rect.width * scale));
      int height = Math.max(1, Math.round(rect.height * scale));
      int x = rect.x + (rect.width - width) / 2;
      int y = rect.y + (rect.height - height) / 2;
      return new KeyboardRect(x, y, width, height);
   }

   protected boolean canInteract() {
      return !this.isClosing() && this.transition().uiAlpha() >= 0.98F;
   }

   protected boolean isClosing() {
      return this.closingAt >= 0L;
   }

   protected float clamp(float value) {
      return Math.max(0.0F, Math.min(1.0F, value));
   }

   protected double clamp(double value, double min, double max) {
      return Math.max(min, Math.min(max, value));
   }

   protected float smooth(float value) {
      return value * value * (3.0F - 2.0F * value);
   }

   protected float ease(float value) {
      return 1.0F - (float)Math.pow(1.0F - value, 3.0);
   }

   protected int withAlpha(int color, float alpha) {
      int baseAlpha = color >>> 24 & 0xFF;
      int value = Math.round(baseAlpha * this.clamp(alpha));
      return color & 16777215 | value << 24;
   }

   protected void playAction() {
      this.playKeyboardSound(this.sounds.select(), 0.24F);
   }

   protected void playFocus() {
      this.playKeyboardSound(this.sounds.focus(), 0.16F);
   }

   private void playKeyboardSound(SoundEvent sound, float volume) {
      LegacySoundUtil.playSimpleUISound(sound, volume);
   }
}
