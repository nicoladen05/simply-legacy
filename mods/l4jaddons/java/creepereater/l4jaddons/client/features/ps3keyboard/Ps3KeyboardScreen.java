package creepereater.l4jaddons.client.features.ps3keyboard;

import com.mojang.blaze3d.platform.InputConstants;
import creepereater.l4jaddons.client.features.sharedkeyboard.KeyboardFrame;
import creepereater.l4jaddons.client.features.sharedkeyboard.KeyboardInput;
import creepereater.l4jaddons.client.features.sharedkeyboard.KeyboardPage;
import creepereater.l4jaddons.client.features.sharedkeyboard.KeyboardPredictor;
import creepereater.l4jaddons.client.features.sharedkeyboard.KeyboardRect;
import creepereater.l4jaddons.client.features.sharedkeyboard.KeyboardSlot;
import java.util.function.Supplier;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

public final class Ps3KeyboardScreen extends Ps3KeyboardSkin {
   private String cachedPredictionText = "";
   private int cachedPredictionCursor = -1;
   private KeyboardPredictor.PredictionSet cachedPredictions = KeyboardPredictor.PredictionSet.EMPTY;
   private boolean predictorReady;
   private int selectedPrediction = -1;
   private static final int SLOT_SYMBOLS = MAIN_ROWS * MAIN_COLS;
   private static final int SLOT_ACCENTS = SLOT_SYMBOLS + 1;
   private static final int SLOT_CAPS = SLOT_ACCENTS + 1;
   private static final int SLOT_BACKSPACE = SLOT_CAPS + 1;
   private static final int SLOT_SPACE = SLOT_BACKSPACE + 1;
   private static final int SLOT_NAV_UP = SLOT_SPACE + 1;
   private static final int SLOT_NAV_DOWN = SLOT_NAV_UP + 1;
   private static final int SLOT_NAV_LEFT = SLOT_NAV_DOWN + 1;
   private static final int SLOT_NAV_RIGHT = SLOT_NAV_LEFT + 1;
   private static final int SLOT_MODE = SLOT_NAV_RIGHT + 1;
   private static final int SLOT_ENTER = SLOT_MODE + 1;
   private static final Ps3KeyboardKey[] UTILITY_ORDER = new Ps3KeyboardKey[]{
      Ps3KeyboardKey.SYMBOLS, Ps3KeyboardKey.ACCENTS, Ps3KeyboardKey.CAPS, Ps3KeyboardKey.BACKSPACE, Ps3KeyboardKey.SPACE
   };
   private static final Ps3KeyboardKey[] NAVIGATION_ORDER = new Ps3KeyboardKey[]{
      Ps3KeyboardKey.NAV_UP, Ps3KeyboardKey.NAV_DOWN, Ps3KeyboardKey.NAV_LEFT, Ps3KeyboardKey.NAV_RIGHT, Ps3KeyboardKey.MODE, Ps3KeyboardKey.ENTER
   };
   private static final int[] UTILITY_SLOTS = new int[]{
      SLOT_SYMBOLS, SLOT_SYMBOLS, SLOT_ACCENTS, SLOT_CAPS, SLOT_BACKSPACE, SLOT_BACKSPACE, SLOT_SPACE, SLOT_SPACE, SLOT_SPACE
   };
   private static final int[] NAVIGATION_SLOTS = new int[]{
      SLOT_NAV_UP, SLOT_NAV_DOWN, SLOT_NAV_LEFT, SLOT_NAV_RIGHT, SLOT_MODE, SLOT_MODE, SLOT_MODE, SLOT_MODE, SLOT_ENTER
   };

   private Ps3KeyboardScreen(Screen parent, Supplier<GuiEventListener> listenerSupplier) {
      super(parent, listenerSupplier);
   }

   public static Ps3KeyboardScreen create(Screen parent, Supplier<GuiEventListener> listenerSupplier) {
      return new Ps3KeyboardScreen(parent, listenerSupplier);
   }

   public boolean keyPressed(KeyEvent keyEvent) {
      if (!this.canInteract()) {
         return true;
      } else {
         return keyEvent.key() == InputConstants.KEY_TAB
            ? this.acceptPrediction(this.selectedPrediction >= 0 ? this.selectedPrediction : 0)
            : this.handleCommonKeyPressed(keyEvent) || super.keyPressed(keyEvent);
      }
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
         int prediction = this.predictionAt(event.x(), event.y());
         if (prediction >= 0) {
            this.selectedPrediction = prediction;
            return this.acceptPrediction(prediction);
         } else {
            int index = this.slotAt(event.x(), event.y());
            if (index < 0) {
               return super.mouseClicked(event, bl);
            } else {
               this.selected = index;
               this.selectedPrediction = -1;
               this.activate(this.slots.get(index));
               return true;
            }
         }
      }
   }

   @Override
   protected boolean moveSelection(int dx, int dy) {
      this.normalizeSelection();
      if (this.selectedPrediction >= 0) {
         return this.movePredictionSelection(dx, dy);
      } else if (dx != 0) {
         return this.moveKeyHorizontal(dx);
      } else {
         return dy != 0 ? this.moveKeyVertical(dy) : true;
      }
   }

   private boolean movePredictionSelection(int dx, int dy) {
      int count = this.visiblePredictionCount();
      if (count == 0) {
         this.selectedPrediction = -1;
         return this.moveSelection(dx, dy);
      } else if (dy < 0) {
         return this.focusPrediction(this.selectedPrediction - 1);
      } else if (dy > 0) {
         return this.focusPrediction(this.selectedPrediction + 1);
      } else {
         return dx < 0 ? this.focusSlot(this.nearestSlotForPrediction(this.selectedPrediction)) : true;
      }
   }

   private boolean moveKeyHorizontal(int step) {
      KeyboardSlot<Ps3KeyboardKey> slot = this.slots.get(this.selected);
      if (slot.kind == Ps3KeyboardKey.CHAR) {
         if (step < 0) {
            return slot.col > 0 ? this.focusSlot(this.charIndex(slot.row, slot.col - 1)) : true;
         } else {
            return slot.col < MAIN_COLS - 1 ? this.focusSlot(this.charIndex(slot.row, slot.col + 1)) : this.focusPredictionNear(slot);
         }
      } else if (slot.kind.isUtility()) {
         return step > 0 && slot.kind == Ps3KeyboardKey.SPACE ? this.focusPredictionNear(slot) : this.focusKind(this.stepKind(slot.kind, UTILITY_ORDER, step));
      } else if (step < 0 && slot.kind == Ps3KeyboardKey.NAV_UP) {
         return true;
      } else {
         return step > 0 && slot.kind == Ps3KeyboardKey.ENTER ? true : this.focusKind(this.stepKind(slot.kind, NAVIGATION_ORDER, step));
      }
   }

   private boolean moveKeyVertical(int step) {
      KeyboardSlot<Ps3KeyboardKey> slot = this.slots.get(this.selected);
      if (slot.kind == Ps3KeyboardKey.CHAR) {
         if (step < 0) {
            return slot.row > 0 ? this.focusSlot(this.charIndex(slot.row - 1, slot.col)) : true;
         } else {
            return slot.row < MAIN_ROWS - 1 ? this.focusSlot(this.charIndex(slot.row + 1, slot.col)) : this.focusSlot(UTILITY_SLOTS[slot.col]);
         }
      } else if (step < 0) {
         return slot.kind.isUtility()
            ? this.focusSlot(this.charIndex(MAIN_ROWS - 1, slot.kind.utilityColumn()))
            : this.focusSlot(UTILITY_SLOTS[slot.kind.navigationColumn()]);
      } else {
         return slot.kind.isUtility() ? this.focusSlot(NAVIGATION_SLOTS[slot.kind.utilityColumn()]) : true;
      }
   }

   @Override
   protected boolean activateSelected() {
      this.normalizeSelection();
      if (this.selectedPrediction >= 0) {
         return this.acceptPrediction(this.selectedPrediction);
      } else {
         this.activate(this.slots.get(this.selected));
         return true;
      }
   }

   private boolean acceptPrediction(int index) {
      KeyboardPredictor.PredictionSet predictions = this.currentPredictions();
      if (!predictions.isEmpty() && index >= 0 && index < predictions.suggestions().size()) {
         GuiEventListener target = this.target();
         if (target == null) {
            return true;
         } else {
            String current = predictions.text().substring(predictions.start(), predictions.cursor());
            String suggestion = this.matchSuggestionCase(current, predictions.suggestions().get(index));
            if (suggestion.equals(current)) {
               return true;
            } else {
               this.input.focusTarget(target);
               int length = predictions.cursor() - predictions.start();

               for (int i = 0; i < length; i++) {
                  target.keyPressed(new KeyEvent(InputConstants.KEY_BACKSPACE, 0, 0));
               }

               this.input
                  .setShadow(
                     new KeyboardInput.InputState(
                        predictions.text().substring(0, predictions.start()) + predictions.text().substring(predictions.cursor()), predictions.start()
                     )
                  );
               return this.typeText(suggestion);
            }
         }
      } else {
         return true;
      }
   }

   private void activate(KeyboardSlot<Ps3KeyboardKey> slot) {
      switch ((Ps3KeyboardKey)slot.kind) {
         case CHAR:
            this.typeText(this.keyLabel(slot.row, slot.col));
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
         case NAV_UP:
            this.sendKey(InputConstants.KEY_UP);
            break;
         case NAV_DOWN:
            this.sendKey(InputConstants.KEY_DOWN);
            break;
         case NAV_LEFT:
            this.sendKey(InputConstants.KEY_LEFT);
            break;
         case NAV_RIGHT:
            this.sendKey(InputConstants.KEY_RIGHT);
            break;
         case MODE:
            this.cyclePage();
            break;
         case ENTER:
            this.closeKeyboard();
      }
   }

   @Override
   protected KeyboardPredictor.PredictionSet currentPredictions() {
      KeyboardInput.InputState state = this.input.read();
      boolean ready = KeyboardPredictor.ready();
      if (!ready) {
         this.predictorReady = false;
         this.cachedPredictions = KeyboardPredictor.PredictionSet.EMPTY;
         return this.cachedPredictions;
      } else {
         if (!this.predictorReady || this.cachedPredictionCursor != state.cursor() || !this.cachedPredictionText.equals(state.text())) {
            this.predictorReady = true;
            this.cachedPredictionText = state.text();
            this.cachedPredictionCursor = state.cursor();
            this.cachedPredictions = KeyboardPredictor.suggest(state.text(), state.cursor());
         }

         return this.cachedPredictions;
      }
   }

   @Override
   protected void normalizeSelection() {
      this.selected = Math.max(0, Math.min(this.selected, this.slots.size() - 1));
      int count = this.visiblePredictionCount();
      if (count == 0) {
         this.selectedPrediction = -1;
      } else if (this.selectedPrediction >= count) {
         this.selectedPrediction = count - 1;
      }
   }

   @Override
   protected int selectedPrediction() {
      return this.selectedPrediction;
   }

   private boolean focusSlot(int index) {
      if (index >= 0 && index < this.slots.size()) {
         boolean changed = this.selectedPrediction >= 0 || this.selected != index;
         this.selected = index;
         this.selectedPrediction = -1;
         if (changed) {
            this.playFocus();
         }

         return true;
      } else {
         return true;
      }
   }

   private boolean focusPrediction(int index) {
      int count = this.visiblePredictionCount();
      if (count == 0) {
         this.selectedPrediction = -1;
         return true;
      } else {
         int next = Math.max(0, Math.min(index, count - 1));
         boolean changed = this.selectedPrediction != next;
         this.selectedPrediction = next;
         if (changed) {
            this.playFocus();
         }

         return true;
      }
   }

   private boolean focusPredictionNear(KeyboardSlot<Ps3KeyboardKey> from) {
      KeyboardPredictor.PredictionSet predictions = this.currentPredictions();
      if (predictions.isEmpty()) {
         return true;
      } else {
         KeyboardFrame layout = this.layout();
         KeyboardRect window = this.scale(layout, 846.0, 201.0, 154.0, 212.0);
         KeyboardRect rect = this.scale(layout, from);
         int fromCenterY = rect.y + rect.height / 2;
         int size = this.predictionTextSize(layout);
         int count = this.visiblePredictionCount(layout, window, predictions.suggestions().size(), size);
         if (count == 0) {
            return true;
         } else {
            int best = 0;
            int bestDistance = Integer.MAX_VALUE;

            for (int i = 0; i < count; i++) {
               KeyboardRect row = this.predictionRow(layout, window, i, size);
               int distance = Math.abs(row.y + row.height / 2 - fromCenterY);
               if (distance < bestDistance) {
                  bestDistance = distance;
                  best = i;
               }
            }

            return this.focusPrediction(best);
         }
      }
   }

   private int visiblePredictionCount() {
      KeyboardPredictor.PredictionSet predictions = this.currentPredictions();
      if (predictions.isEmpty()) {
         return 0;
      } else {
         KeyboardFrame layout = this.layout();
         KeyboardRect window = this.scale(layout, 846.0, 201.0, 154.0, 212.0);
         int size = this.predictionTextSize(layout);
         return this.visiblePredictionCount(layout, window, predictions.suggestions().size(), size);
      }
   }

   private int nearestSlotForPrediction(int prediction) {
      KeyboardFrame layout = this.layout();
      KeyboardRect window = this.scale(layout, 846.0, 201.0, 154.0, 212.0);
      int size = this.predictionTextSize(layout);
      KeyboardRect row = this.predictionRow(layout, window, prediction, size);
      int rowCenterY = row.y + row.height / 2;
      double bestScore = Double.MAX_VALUE;
      int best = this.selected;

      for (int i = 0; i < this.slots.size(); i++) {
         KeyboardRect rect = this.scale(layout, this.slots.get(i));
         if (rect.x < row.x) {
            int centerX = rect.x + rect.width / 2;
            int centerY = rect.y + rect.height / 2;
            double score = Math.abs(centerY - rowCenterY) * 1000.0 + Math.abs(centerX - row.x);
            if (score < bestScore) {
               bestScore = score;
               best = i;
            }
         }
      }

      return best;
   }

   private int charIndex(int row, int col) {
      return row * MAIN_COLS + col;
   }

   private boolean focusKind(Ps3KeyboardKey kind) {
      return this.focusSlot(this.slotIndex(kind));
   }

   private int slotIndex(Ps3KeyboardKey kind) {
      return switch (kind) {
         case SYMBOLS -> SLOT_SYMBOLS;
         case ACCENTS -> SLOT_ACCENTS;
         case CAPS -> SLOT_CAPS;
         case BACKSPACE -> SLOT_BACKSPACE;
         case SPACE -> SLOT_SPACE;
         case NAV_UP -> SLOT_NAV_UP;
         case NAV_DOWN -> SLOT_NAV_DOWN;
         case NAV_LEFT -> SLOT_NAV_LEFT;
         case NAV_RIGHT -> SLOT_NAV_RIGHT;
         case MODE -> SLOT_MODE;
         case ENTER -> SLOT_ENTER;
         default -> this.selected;
      };
   }

   private Ps3KeyboardKey stepKind(Ps3KeyboardKey current, Ps3KeyboardKey[] order, int step) {
      int delta = Integer.signum(step);

      for (int i = 0; i < order.length; i++) {
         if (order[i] == current) {
            return order[Math.max(0, Math.min(i + delta, order.length - 1))];
         }
      }

      return current;
   }
}
