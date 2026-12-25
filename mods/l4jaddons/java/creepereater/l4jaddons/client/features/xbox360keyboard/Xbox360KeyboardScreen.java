package creepereater.l4jaddons.client.features.xbox360keyboard;

import com.mojang.blaze3d.platform.InputConstants;
import creepereater.l4jaddons.client.features.sharedkeyboard.KeyboardFrame;
import creepereater.l4jaddons.client.features.sharedkeyboard.KeyboardInput;
import creepereater.l4jaddons.client.features.sharedkeyboard.KeyboardLayout;
import creepereater.l4jaddons.client.features.sharedkeyboard.KeyboardPage;
import creepereater.l4jaddons.client.features.sharedkeyboard.KeyboardPromptResolver;
import creepereater.l4jaddons.client.features.sharedkeyboard.KeyboardRect;
import creepereater.l4jaddons.client.features.sharedkeyboard.KeyboardSlot;
import creepereater.l4jaddons.client.features.sharedkeyboard.KeyboardSoundSet;
import creepereater.l4jaddons.client.features.sharedkeyboard.KeyboardTransition;
import creepereater.l4jaddons.client.features.sharedkeyboard.SkinnedKeyboardScreen;
import creepereater.l4jaddons.client.features.sharedkeyboard.SmoothTextRenderer;
import creepereater.l4jaddons.sound.L4JAddonsSounds;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;
import wily.factoryapi.FactoryAPI;

public final class Xbox360KeyboardScreen extends SkinnedKeyboardScreen<Xbox360KeyboardScreen.Kind> {
   private static final int DARK_TEXT = -16777216;
   private static final long OPEN_DURATION = 260L;
   private static final long CLOSE_DURATION = 190L;
   private static final long BUTTON_FLASH_DURATION = 140L;
   private static final Identifier ICON_X = id("textures/gui/keyboard/xbox360/x_button.png");
   private static final Identifier ICON_Y = id("textures/gui/keyboard/xbox360/y_button.png");
   private static final Identifier ICON_B = id("textures/gui/keyboard/xbox360/b_button.png");
   private static final Identifier ICON_LB = id("textures/gui/keyboard/xbox360/lb_text.png");
   private static final Identifier ICON_RB = id("textures/gui/keyboard/xbox360/rb.png");
   private static final Identifier ICON_LT = id("textures/gui/keyboard/xbox360/lt_text.png");
   private static final Identifier ICON_RT = id("textures/gui/keyboard/xbox360/rt.png");
   private static final Identifier ICON_CAPS = id("textures/gui/keyboard/xbox360/caps.png");
   private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT);
   private static final double BASE_WIDTH = 1280.0;
   private static final double BASE_HEIGHT = 720.0;
   private static final double PANEL_X = 200.0;
   private static final double PANEL_Y = 104.5;
   private static final double PANEL_WIDTH = 880.0;
   private static final double PANEL_HEIGHT = 480.0;
   private static final double GROUP_X = 232.0;
   private static final double GROUP_Y = 309.5;
   private static final double MAIN_START_X = 381.0;
   private static final double MAIN_START_Y = 309.5;
   private static final double MAIN_STEP_X = 52.0;
   private static final double MAIN_STEP_Y = 41.0;
   private static final double MAIN_WIDTH = 49.0;
   private static final double MAIN_HEIGHT = 38.0;
   private static final double INPUT_X = 232.0;
   private static final double INPUT_Y = 222.5;
   private static final double INPUT_WIDTH = 781.0;
   private static final double INPUT_TEXT_Y_OFFSET = 2.0;
   private static final double TALL_ICON_SIZE = 36.0;
   private static final double FOOTER_ICON_SIZE = 32.0;
   private static final int ICON_SOURCE_SIZE = 40;
   private static final KeyboardLayout KEY_LAYOUT = KeyboardLayout.XBOX_360;
   private static final KeyboardSoundSet SOUNDS = new KeyboardSoundSet(
      L4JAddonsSounds.XBOX360_KEYBOARD_FOCUS,
      L4JAddonsSounds.XBOX360_KEYBOARD_SELECT,
      L4JAddonsSounds.XBOX360_KEYBOARD_BACK,
      L4JAddonsSounds.XBOX360_KEYBOARD_TOGGLE
   );
   private static final int MAIN_ROWS = KEY_LAYOUT.rows();
   private static final int MAIN_COLS = KEY_LAYOUT.columns();
   private static final int SLOT_CURSOR_LEFT = MAIN_ROWS * MAIN_COLS;
   private static final int SLOT_SYMBOLS = SLOT_CURSOR_LEFT + 1;
   private static final int SLOT_CAPS = SLOT_SYMBOLS + 1;
   private static final int SLOT_CURSOR_RIGHT = SLOT_CAPS + 1;
   private static final int SLOT_ACCENTS = SLOT_CURSOR_RIGHT + 1;
   private static final int SLOT_DONE = SLOT_ACCENTS + 1;
   private static final int SLOT_BACKSPACE = SLOT_DONE + 1;
   private static final int SLOT_SPACE = SLOT_BACKSPACE + 1;
   private long flashUntil;
   private Xbox360KeyboardScreen.Kind flashKind;

   private Xbox360KeyboardScreen(Screen parent, Supplier<GuiEventListener> listenerSupplier) {
      super(parent, listenerSupplier, KeyboardLayout.XBOX_360, new SmoothTextRenderer(), SOUNDS, 260L, 190L, 1280.0, 720.0);
   }

   public static Xbox360KeyboardScreen create(Screen parent, Supplier<GuiEventListener> listenerSupplier) {
      return new Xbox360KeyboardScreen(parent, listenerSupplier);
   }

   private static Identifier id(String path) {
      return FactoryAPI.createLocation("l4jaddons", path);
   }

   @Override
   protected void buildSlots() {
      this.buildMainKeys();
      this.slots.add(new KeyboardSlot<>(232.0, 309.5, 140.0, 79.0, Xbox360KeyboardScreen.Kind.CURSOR_LEFT, -1, -1));
      this.slots.add(new KeyboardSlot<>(232.0, 391.5, 140.0, 79.0, Xbox360KeyboardScreen.Kind.SYMBOLS, -1, -1));
      this.slots.add(new KeyboardSlot<>(232.0, 473.5, 140.0, 79.0, Xbox360KeyboardScreen.Kind.CAPS, -1, -1));
      this.slots.add(new KeyboardSlot<>(907.0, 309.5, 140.0, 79.0, Xbox360KeyboardScreen.Kind.CURSOR_RIGHT, -1, -1));
      this.slots.add(new KeyboardSlot<>(907.0, 391.5, 140.0, 79.0, Xbox360KeyboardScreen.Kind.ACCENTS, -1, -1));
      this.slots.add(new KeyboardSlot<>(907.0, 473.5, 140.0, 79.0, Xbox360KeyboardScreen.Kind.DONE, -1, -1));
      this.slots.add(new KeyboardSlot<>(381.0, 309.5 + 41.0 * MAIN_ROWS, 205.0, 38.0, Xbox360KeyboardScreen.Kind.BACKSPACE, -1, -1));
      this.slots.add(new KeyboardSlot<>(589.0, 309.5 + 41.0 * MAIN_ROWS, 205.0, 38.0, Xbox360KeyboardScreen.Kind.SPACE, -1, -1));
   }

   private void buildMainKeys() {
      for (int row = 0; row < MAIN_ROWS; row++) {
         for (int col = 0; col < MAIN_COLS; col++) {
            this.slots.add(new KeyboardSlot<>(381.0 + col * 52.0, 309.5 + row * 41.0, 49.0, 38.0, Xbox360KeyboardScreen.Kind.CHAR, row, col));
         }
      }
   }

   @Override
   protected void preloadStaticAssets() {
      this.preloadIcon(ICON_X);
      this.preloadIcon(ICON_Y);
      this.preloadIcon(ICON_B);
      this.preloadIcon(ICON_LB);
      this.preloadIcon(ICON_RB);
      this.preloadIcon(ICON_LT);
      this.preloadIcon(ICON_RT);
      this.preloadIcon(ICON_CAPS);
   }

   public void renderBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
      this.renderDefaultBackground(graphics, mouseX, mouseY, delta);
   }

   public void renderDefaultBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
      if (this.parent != null) {
         graphics.nextStratum();
         this.parent.extractBackground(graphics, 0, 0, delta);
      }

      this.extractTransparentBackground(graphics);
   }

   public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
      this.renderBackground(graphics, mouseX, mouseY, delta);
      KeyboardFrame layout = this.layout();
      KeyboardTransition transition = this.transition();
      if (transition.overlayAlpha() > 0.01F) {
         this.renderTransitionBox(graphics, layout, transition);
      }

      if (transition.uiAlpha() > 0.01F) {
         this.renderPanel(graphics, layout, transition.uiAlpha());
         this.renderTopInfo(graphics, layout, transition.uiAlpha());
         this.renderText(graphics, layout, transition.uiAlpha());
         this.renderKeys(graphics, layout, transition.uiAlpha());
      }

      super.extractRenderState(graphics, mouseX, mouseY, delta);
   }

   private void renderTopInfo(GuiGraphicsExtractor graphics, KeyboardFrame layout, float alpha) {
      int timeSize = Math.max(14, this.scaleHeight(layout, 16.0));
      String time = LocalTime.now().format(TIME_FORMAT);
      int timeX = this.scaleX(layout, 1072.0) - this.textWidth(time, timeSize);
      int timeY = this.scaleY(layout, 60.5);
      this.drawText(graphics, time, timeX, timeY, -1, timeSize, alpha);
      KeyboardPromptResolver.Prompt prompt = KeyboardPromptResolver.resolve(this.parent, this.target());
      int titleSize = Math.max(14, this.scaleHeight(layout, 16.0));
      int descSize = Math.max(11, this.scaleHeight(layout, 13.0));
      int promptX = this.scaleX(layout, 206.0);
      int promptMaxWidth = this.scaleWidth(layout, 388.0);
      String title = this.trimEnd(prompt.title(), promptMaxWidth, titleSize);
      String desc = this.trimEnd(prompt.description(), promptMaxWidth, descSize);
      int descY = this.scaleY(layout, 118.5);
      this.drawText(graphics, title, promptX, timeY, -1, titleSize, alpha);
      this.drawText(graphics, desc, promptX, descY, -1381654, descSize, alpha);
      PlayerSkin skin = this.playerSkin();
      if (skin != null) {
         KeyboardRect outer = this.scale(layout, 622.0, 50.5, 36.0, 36.0);
         this.fillRect(graphics, outer, -6051410, alpha);
         KeyboardRect inner = this.inset(outer, 1);
         this.fillRect(graphics, inner, -723724, alpha);
         graphics.fill(inner.x, inner.y, inner.x + inner.width, inner.y + 1, this.withAlpha(-1, alpha));
         graphics.fill(inner.x, inner.y, inner.x + 1, inner.y + inner.height, this.withAlpha(-1, alpha));
         if (alpha >= 0.9F) {
            PlayerFaceExtractor.extractRenderState(graphics, skin, inner.x + 1, inner.y + 1, inner.width - 2);
         }
      }
   }

   private PlayerSkin playerSkin() {
      if (this.minecraft.player != null) {
         return this.minecraft.player.getSkin();
      } else {
         try {
            return (PlayerSkin)this.minecraft.getSkinManager().createLookup(this.minecraft.getGameProfile(), true).get();
         } catch (RuntimeException var2) {
            return null;
         }
      }
   }

   private void renderPanel(GuiGraphicsExtractor graphics, KeyboardFrame layout, float alpha) {
      KeyboardRect panel = this.scale(layout, 200.0, 104.5, 880.0, 480.0);
      KeyboardRect header = this.scale(layout, 200.0, 104.5, 880.0, 173.0);
      KeyboardRect input = this.scale(layout, 232.0, 222.5, 781.0, 39.0);
      this.fillRect(graphics, panel, -1315861, alpha);
      this.fillVerticalGradient(graphics, header, -6840927, -9867661, alpha);
      this.renderInsetBox(graphics, input, alpha);
   }

   private void renderText(GuiGraphicsExtractor graphics, KeyboardFrame layout, float alpha) {
      int size = this.inputTextSize(layout);
      KeyboardRect input = this.scale(layout, 232.0, 222.5, 781.0, 39.0);
      KeyboardInput.InputView view = this.stableInputView(input.width - this.scaleWidth(layout, 24.0), size);
      int x = input.x + this.scaleWidth(layout, 12.0);
      int y = this.inputTextY(layout, input, size);
      this.drawStableText(graphics, view.text(), x, y, -16777216, size, alpha);
      this.renderCaret(graphics, layout, input, x, view, size, alpha);
   }

   private void renderKeys(GuiGraphicsExtractor graphics, KeyboardFrame layout, float alpha) {
      int keySize = this.keyTextSize(layout);

      for (int i = 0; i < this.slots.size(); i++) {
         KeyboardSlot<Xbox360KeyboardScreen.Kind> slot = this.slots.get(i);
         KeyboardRect rect = this.scale(layout, slot);
         if (slot.kind == Xbox360KeyboardScreen.Kind.CHAR) {
            this.renderCharButton(graphics, rect, i == this.selected, alpha);
            String label = this.keyLabel(slot.row, slot.col);
            int color = i == this.selected ? -1 : -16777216;
            int x = rect.x + (rect.width - this.textWidth(label, keySize)) / 2;
            int y = rect.y + (rect.height - this.textHeight(label, keySize)) / 2;
            this.drawText(graphics, label, x, y, color, keySize, alpha);
         } else if (slot.kind != Xbox360KeyboardScreen.Kind.BACKSPACE && slot.kind != Xbox360KeyboardScreen.Kind.SPACE) {
            this.renderTallButton(graphics, layout, rect, slot.kind, i == this.selected, this.isActive(slot.kind), alpha);
         } else {
            this.renderWideButton(graphics, layout, rect, slot.kind, i == this.selected, alpha);
         }
      }
   }

   public boolean keyPressed(KeyEvent keyEvent) {
      return !this.canInteract() ? true : this.handleCommonKeyPressed(keyEvent) || super.keyPressed(keyEvent);
   }

   public boolean mouseClicked(MouseButtonEvent event, boolean bl) {
      if (!this.canInteract()) {
         return true;
      } else if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
         this.closeKeyboard();
         return true;
      } else if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) {
         return super.mouseClicked(event, bl);
      } else {
         int index = this.slotAt(event.x(), event.y());
         if (index < 0) {
            return super.mouseClicked(event, bl);
         } else {
            this.selected = index;
            this.activate(this.slots.get(index));
            return true;
         }
      }
   }

   @Override
   protected boolean moveSelection(int dx, int dy) {
      int next = this.selected;
      if (dx < 0) {
         next = this.moveLeft();
      } else if (dx > 0) {
         next = this.moveRight();
      } else if (dy < 0) {
         next = this.moveUp();
      } else if (dy > 0) {
         next = this.moveDown();
      }

      if (next >= 0 && next != this.selected) {
         this.selected = next;
         this.playFocus();
         return true;
      } else {
         return true;
      }
   }

   private int moveLeft() {
      KeyboardSlot<Xbox360KeyboardScreen.Kind> slot = this.slots.get(this.selected);

      return switch ((Xbox360KeyboardScreen.Kind)slot.kind) {
         case CHAR -> slot.col > 0 ? this.mainIndex(slot.row, slot.col - 1) : this.leftMainSlot(slot.row);
         case CURSOR_LEFT, SYMBOLS, CAPS -> this.selected;
         case CURSOR_RIGHT -> this.mainIndex(0, MAIN_COLS - 1);
         case ACCENTS -> this.mainIndex(2, MAIN_COLS - 1);
         case BACKSPACE -> SLOT_CAPS;
         case SPACE -> SLOT_BACKSPACE;
         case DONE -> SLOT_SPACE;
      };
   }

   private int moveRight() {
      KeyboardSlot<Xbox360KeyboardScreen.Kind> slot = this.slots.get(this.selected);

      return switch ((Xbox360KeyboardScreen.Kind)slot.kind) {
         case CHAR -> slot.col < MAIN_COLS - 1 ? this.mainIndex(slot.row, slot.col + 1) : this.rightMainSlot(slot.row);
         case CURSOR_LEFT -> this.mainIndex(0, 0);
         case CURSOR_RIGHT, ACCENTS, DONE -> this.selected;
         case SYMBOLS -> this.mainIndex(2, 0);
         case CAPS -> SLOT_BACKSPACE;
         case BACKSPACE -> SLOT_SPACE;
         case SPACE -> SLOT_DONE;
      };
   }

   private int moveUp() {
      KeyboardSlot<Xbox360KeyboardScreen.Kind> slot = this.slots.get(this.selected);

      return switch ((Xbox360KeyboardScreen.Kind)slot.kind) {
         case CHAR -> slot.row > 0 ? this.mainIndex(slot.row - 1, slot.col) : this.selected;
         case CURSOR_LEFT, CURSOR_RIGHT -> this.selected;
         case SYMBOLS -> SLOT_CURSOR_LEFT;
         case ACCENTS -> SLOT_CURSOR_RIGHT;
         case CAPS -> SLOT_SYMBOLS;
         case BACKSPACE -> this.mainIndex(MAIN_ROWS - 1, 2);
         case SPACE -> this.mainIndex(MAIN_ROWS - 1, 7);
         case DONE -> SLOT_ACCENTS;
      };
   }

   private int moveDown() {
      KeyboardSlot<Xbox360KeyboardScreen.Kind> slot = this.slots.get(this.selected);

      return switch ((Xbox360KeyboardScreen.Kind)slot.kind) {
         case CHAR -> slot.row < MAIN_ROWS - 1 ? this.mainIndex(slot.row + 1, slot.col) : this.footerSlot(slot.col);
         case CURSOR_LEFT -> SLOT_SYMBOLS;
         case CURSOR_RIGHT -> SLOT_ACCENTS;
         case SYMBOLS -> SLOT_CAPS;
         case ACCENTS -> SLOT_DONE;
         case CAPS, BACKSPACE, SPACE, DONE -> this.selected;
      };
   }

   private int mainIndex(int row, int col) {
      return row * MAIN_COLS + col;
   }

   private int leftMainSlot(int row) {
      return row < 2 ? SLOT_CURSOR_LEFT : SLOT_SYMBOLS;
   }

   private int rightMainSlot(int row) {
      return row < 2 ? SLOT_CURSOR_RIGHT : SLOT_ACCENTS;
   }

   private int footerSlot(int col) {
      return col < MAIN_COLS / 2 ? SLOT_BACKSPACE : SLOT_SPACE;
   }

   @Override
   protected boolean activateSelected() {
      this.activate(this.slots.get(this.selected));
      return true;
   }

   private void activate(KeyboardSlot<Xbox360KeyboardScreen.Kind> slot) {
      switch ((Xbox360KeyboardScreen.Kind)slot.kind) {
         case CHAR:
            this.typeText(this.keyLabel(slot.row, slot.col));
            break;
         case CURSOR_LEFT:
            this.moveCursor(InputConstants.KEY_LEFT);
            break;
         case CURSOR_RIGHT:
            this.moveCursor(InputConstants.KEY_RIGHT);
            break;
         case SYMBOLS:
            this.togglePage(KeyboardPage.SYMBOLS);
            break;
         case ACCENTS:
            this.togglePage(KeyboardPage.ACCENTS);
            break;
         case CAPS:
            this.toggleCaps();
            break;
         case BACKSPACE:
            this.backspace();
            break;
         case SPACE:
            this.typeText(" ");
            break;
         case DONE:
            this.closeKeyboard();
      }
   }

   private boolean moveCursor(int key) {
      if (this.input.sendKey(key)) {
         this.flash(key == InputConstants.KEY_LEFT ? Xbox360KeyboardScreen.Kind.CURSOR_LEFT : Xbox360KeyboardScreen.Kind.CURSOR_RIGHT);
         this.playAction();
      }

      return true;
   }

   @Override
   protected void leftBumper() {
      this.moveCursor(InputConstants.KEY_LEFT);
   }

   @Override
   protected void rightBumper() {
      this.moveCursor(InputConstants.KEY_RIGHT);
   }

   private void flash(Xbox360KeyboardScreen.Kind kind) {
      this.flashKind = kind;
      this.flashUntil = System.currentTimeMillis() + 140L;
   }

   private boolean isFlashing(Xbox360KeyboardScreen.Kind kind) {
      return this.flashKind == kind && System.currentTimeMillis() < this.flashUntil;
   }

   private void renderCaret(
      GuiGraphicsExtractor graphics, KeyboardFrame layout, KeyboardRect input, int textX, KeyboardInput.InputView view, int size, float alpha
   ) {
      if (System.currentTimeMillis() / 500L % 2L == 0L) {
         int cursor = Math.max(0, Math.min(view.cursor(), view.text().length()));
         int caretX = textX + this.stableTextAdvance(view.text().substring(0, cursor), size);
         int maxX = input.x + input.width - this.scaleWidth(layout, 12.0);
         int width = Math.max(2, this.scaleWidth(layout, 2.0));
         int height = Math.max(this.textHeight("Ag", size) + this.scaleHeight(layout, 2.0), this.scaleHeight(layout, 18.0));
         int top = input.y + Math.max(0, (input.height - height) / 2) + this.scaleHeight(layout, 2.0);
         graphics.fill(Math.min(caretX, maxX), top, Math.min(caretX, maxX) + width, top + height, this.withAlpha(-9853681, alpha));
      }
   }

   private boolean isActive(Xbox360KeyboardScreen.Kind kind) {
      return switch (kind) {
         case SYMBOLS -> this.page == KeyboardPage.SYMBOLS;
         case ACCENTS -> this.page == KeyboardPage.ACCENTS;
         case CAPS -> this.caps;
         default -> false;
      };
   }

   private void renderInsetBox(GuiGraphicsExtractor graphics, KeyboardRect rect, float alpha) {
      this.fillRect(graphics, rect, -3552823, alpha);
      KeyboardRect inner = this.inset(rect, 1);
      this.fillRect(graphics, inner, -460552, alpha);
      graphics.fill(inner.x, inner.y, inner.x + inner.width, inner.y + 1, this.withAlpha(-1, alpha));
      graphics.fill(inner.x, inner.y, inner.x + 1, inner.y + inner.height, this.withAlpha(-1, alpha));
   }

   private void renderTallButton(
      GuiGraphicsExtractor graphics, KeyboardFrame layout, KeyboardRect rect, Xbox360KeyboardScreen.Kind kind, boolean selected, boolean active, float alpha
   ) {
      boolean highlighted = selected || this.isFlashing(kind);
      this.renderButtonBase(graphics, rect, highlighted, active, alpha);
      Identifier icon = this.icon(kind);
      if (icon != null && alpha >= 0.85F) {
         KeyboardRect iconRect = this.tallIconRect(layout, rect);
         this.drawIcon(graphics, icon, iconRect.x, iconRect.y, iconRect.width, iconRect.height);
      }

      KeyboardRect labelRect = new KeyboardRect(rect.x, rect.y + this.scaleHeight(layout, 43.0), rect.width, this.scaleHeight(layout, 26.0));

      String label = switch (kind) {
         case CURSOR_LEFT, CURSOR_RIGHT -> "Cursor";
         case SYMBOLS -> "Symbols";
         case ACCENTS -> "Accents";
         case CAPS -> "Caps";
         default -> "";
         case DONE -> "Done";
      };
      this.drawCentered(graphics, label, labelRect, this.textColor(highlighted, alpha), this.keyTextSize(layout), alpha);
   }

   private Identifier icon(Xbox360KeyboardScreen.Kind kind) {
      return switch (kind) {
         case CURSOR_LEFT -> ICON_LB;
         case CURSOR_RIGHT -> ICON_RB;
         case SYMBOLS -> ICON_LT;
         case ACCENTS -> ICON_RT;
         case CAPS -> ICON_CAPS;
         default -> null;
         case DONE -> ICON_B;
      };
   }

   private KeyboardRect tallIconRect(KeyboardFrame layout, KeyboardRect rect) {
      int size = this.scaleWidth(layout, 36.0);
      return new KeyboardRect(rect.x + (rect.width - size) / 2, rect.y + this.scaleHeight(layout, 5.0), size, size);
   }

   private void renderWideButton(
      GuiGraphicsExtractor graphics, KeyboardFrame layout, KeyboardRect rect, Xbox360KeyboardScreen.Kind kind, boolean selected, float alpha
   ) {
      this.renderButtonBase(graphics, rect, selected, false, alpha);
      Identifier icon = kind == Xbox360KeyboardScreen.Kind.BACKSPACE ? ICON_X : ICON_Y;
      if (alpha >= 0.85F) {
         int iconSize = this.scaleWidth(layout, 32.0);
         KeyboardRect iconRect = new KeyboardRect(rect.x + this.scaleWidth(layout, 6.0), rect.y + (rect.height - iconSize) / 2, iconSize, iconSize);
         this.drawIcon(graphics, icon, iconRect.x, iconRect.y, iconRect.width, iconRect.height);
      }

      String label = kind == Xbox360KeyboardScreen.Kind.BACKSPACE ? "Backspace" : "Space";
      int textX = rect.x + this.scaleWidth(layout, 44.0);
      int size = this.keyTextSize(layout);
      int textY = rect.y + (rect.height - this.textHeight(label, size)) / 2;
      this.drawText(graphics, label, textX, textY, this.textColor(selected, alpha), size, alpha);
   }

   private void renderCharButton(GuiGraphicsExtractor graphics, KeyboardRect rect, boolean selected, float alpha) {
      this.fillRect(graphics, rect, -4802374, alpha);
      KeyboardRect inner = this.inset(rect, 1);
      this.fillRect(graphics, inner, selected ? -8996593 : -723724, alpha);
      if (!selected) {
         graphics.fill(inner.x, inner.y, inner.x + inner.width, inner.y + 1, this.withAlpha(-1, alpha));
         graphics.fill(inner.x, inner.y, inner.x + 1, inner.y + inner.height, this.withAlpha(-1, alpha));
      }
   }

   private void renderButtonBase(GuiGraphicsExtractor graphics, KeyboardRect rect, boolean selected, boolean active, float alpha) {
      this.fillRect(graphics, rect, -4802374, alpha);
      KeyboardRect inner = this.inset(rect, 1);
      this.fillRect(graphics, inner, -723724, alpha);
      if (!selected && !active) {
         graphics.fill(inner.x, inner.y, inner.x + inner.width, inner.y + 1, this.withAlpha(-1, alpha));
         graphics.fill(inner.x, inner.y, inner.x + 1, inner.y + inner.height, this.withAlpha(-1, alpha));
      } else {
         this.fillRect(graphics, inner, selected ? -8996593 : 1148631311, alpha);
      }
   }

   private int inputTextSize(KeyboardFrame layout) {
      return Math.max(13, this.scaleHeight(layout, 16.0));
   }

   private int inputTextY(KeyboardFrame layout, KeyboardRect input, int size) {
      return this.centeredTextY(input, size) + this.scaleHeight(layout, 2.0);
   }

   private int keyTextSize(KeyboardFrame layout) {
      return Math.max(11, this.scaleHeight(layout, 13.0));
   }

   private int textColor(boolean selected, float alpha) {
      return this.withAlpha(selected ? -1 : -16777216, alpha);
   }

   private void renderTransitionBox(GuiGraphicsExtractor graphics, KeyboardFrame layout, KeyboardTransition transition) {
      KeyboardRect panel = this.scale(layout, 200.0, 104.5, 880.0, 480.0);
      KeyboardRect box = this.scaleCentered(panel, transition.boxScale());
      this.fillRect(graphics, box, -4538172, transition.overlayAlpha());
      KeyboardRect inner = this.inset(box, 1);
      this.fillVerticalGradient(graphics, inner, -591880, -2499104, transition.overlayAlpha());
   }

   static enum Kind {
      CHAR,
      CURSOR_LEFT,
      CURSOR_RIGHT,
      SYMBOLS,
      ACCENTS,
      CAPS,
      BACKSPACE,
      SPACE,
      DONE;
   }
}
