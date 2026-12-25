package creepereater.l4jaddons.client.features.sharedkeyboard;

import creepereater.l4jaddons.L4JAddons;
import io.github.mightguy.spellcheck.symspell.common.DictionaryItem;
import io.github.mightguy.spellcheck.symspell.common.Murmur3HashFunction;
import io.github.mightguy.spellcheck.symspell.common.QwertyDistance;
import io.github.mightguy.spellcheck.symspell.common.SpellCheckSettings;
import io.github.mightguy.spellcheck.symspell.common.SuggestionItem;
import io.github.mightguy.spellcheck.symspell.common.Verbosity;
import io.github.mightguy.spellcheck.symspell.common.WeightedDamerauLevenshteinDistance;
import io.github.mightguy.spellcheck.symspell.exception.SpellCheckException;
import io.github.mightguy.spellcheck.symspell.impl.InMemoryDataHolder;
import io.github.mightguy.spellcheck.symspell.impl.SymSpellCheck;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public final class KeyboardPredictor {
   private static final int LIMIT = 5;
   private static final int PREFIX_SIZE = 6;
   private static final int BUCKET_SIZE = 24;
   private static final String DICTIONARY_PATH = "assets/l4jaddons/keyboard/frequency_dictionary_en_82_765.txt";
   private static final AtomicBoolean STARTED = new AtomicBoolean();
   private static final AtomicReference<KeyboardPredictor.Model> MODEL = new AtomicReference<>();

   private KeyboardPredictor() {
   }

   public static void warm() {
      start();
   }

   public static boolean ready() {
      return MODEL.get() != null;
   }

   public static KeyboardPredictor.PredictionSet suggest(String text, int cursor) {
      start();
      KeyboardPredictor.Model model = MODEL.get();
      return model == null ? KeyboardPredictor.PredictionSet.EMPTY : model.suggest(text, cursor);
   }

   private static void start() {
      if (STARTED.compareAndSet(false, true)) {
         Thread thread = new Thread(() -> {
            try {
               MODEL.set(load());
            } catch (RuntimeException var1) {
               L4JAddons.LOGGER.error("Failed to load keyboard predictor", var1);
            }
         }, "l4jaddons-keyboard-predictor");
         thread.setDaemon(true);
         thread.start();
      }
   }

   private static KeyboardPredictor.Model load() {
      SpellCheckSettings settings = SpellCheckSettings.builder()
         .verbosity(Verbosity.ALL)
         .topK(24)
         .lowerCaseTerms(true)
         .maxEditDistance(2.0)
         .prefixLength(7)
         .ignoreUnknown(true)
         .build();
      InMemoryDataHolder holder = new InMemoryDataHolder(settings, new Murmur3HashFunction());
      Map<String, List<KeyboardPredictor.RankedWord>> buckets = new HashMap<>();
      int maxLength = 0;

      try (InputStream stream = KeyboardPredictor.class.getClassLoader().getResourceAsStream("assets/l4jaddons/keyboard/frequency_dictionary_en_82_765.txt")) {
         if (stream == null) {
            throw new IllegalStateException("Missing keyboard dictionary: assets/l4jaddons/keyboard/frequency_dictionary_en_82_765.txt");
         }

         String line;
         try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            while ((line = reader.readLine()) != null) {
               int split = line.indexOf(32);
               if (split > 0) {
                  String term = line.substring(0, split).trim().toLowerCase(Locale.ROOT);
                  if (isDictionaryWord(term)) {
                     double count = Double.parseDouble(line.substring(split + 1).trim());
                     maxLength = Math.max(maxLength, term.length());
                     addBuckets(buckets, term, count);

                     try {
                        holder.addItem(new DictionaryItem(term, count, 0.0));
                     } catch (SpellCheckException var14) {
                        throw new IllegalStateException("Failed to load keyboard dictionary entry: " + term, var14);
                     }
                  }
               }
            }
         }
      } catch (IOException var17) {
         throw new IllegalStateException("Failed to read keyboard dictionary", var17);
      }

      settings.setMaxLength(maxLength);
      WeightedDamerauLevenshteinDistance distance = new WeightedDamerauLevenshteinDistance(
         settings.getDeletionWeight(), settings.getInsertionWeight(), settings.getReplaceWeight(), settings.getTranspositionWeight(), new QwertyDistance()
      );
      return new KeyboardPredictor.Model(new SymSpellCheck(holder, distance, settings), buckets);
   }

   private static void addBuckets(Map<String, List<KeyboardPredictor.RankedWord>> buckets, String term, double count) {
      int length = Math.min(6, term.length());

      for (int i = 1; i <= length; i++) {
         String prefix = term.substring(0, i);
         List<KeyboardPredictor.RankedWord> words = buckets.computeIfAbsent(prefix, key -> new ArrayList<>());
         insert(words, new KeyboardPredictor.RankedWord(term, count));
      }
   }

   private static void insert(List<KeyboardPredictor.RankedWord> words, KeyboardPredictor.RankedWord word) {
      int index;
      for (index = 0; index < words.size(); index++) {
         KeyboardPredictor.RankedWord current = words.get(index);
         if (word.count() > current.count() || word.count() == current.count() && word.term().compareTo(current.term()) < 0) {
            break;
         }
      }

      if (index < 24) {
         words.add(index, word);
         if (words.size() > 24) {
            words.remove(words.size() - 1);
         }
      }
   }

   private static boolean isDictionaryWord(String term) {
      if (term.isEmpty()) {
         return false;
      } else {
         for (int i = 0; i < term.length(); i++) {
            if (!Character.isLetter(term.charAt(i))) {
               return false;
            }
         }

         return true;
      }
   }

   private static boolean isWordChar(char value) {
      return Character.isLetter(value);
   }

   private static final class Model {
      private final SymSpellCheck checker;
      private final Map<String, List<KeyboardPredictor.RankedWord>> buckets;

      private Model(SymSpellCheck checker, Map<String, List<KeyboardPredictor.RankedWord>> buckets) {
         this.checker = checker;
         this.buckets = buckets;
      }

      private KeyboardPredictor.PredictionSet suggest(String text, int cursor) {
         KeyboardPredictor.Query query = this.query(text, cursor);
         if (query == null) {
            return KeyboardPredictor.PredictionSet.EMPTY;
         } else {
            List<String> suggestions = new ArrayList<>(5);
            List<KeyboardPredictor.RankedWord> words = this.buckets.get(query.bucket());
            if (words != null) {
               for (KeyboardPredictor.RankedWord word : words) {
                  if (word.term().startsWith(query.token()) && !word.term().equals(query.token())) {
                     suggestions.add(word.term());
                     if (suggestions.size() == 5) {
                        break;
                     }
                  }
               }
            }

            if (suggestions.size() < 5 && query.token().length() >= 3) {
               try {
                  for (SuggestionItem match : this.checker.lookup(query.token(), Verbosity.ALL, 2.0)) {
                     String term = match.getTerm().toLowerCase(Locale.ROOT);
                     if (!term.equals(query.token()) && !suggestions.contains(term)) {
                        suggestions.add(term);
                        if (suggestions.size() == 5) {
                           break;
                        }
                     }
                  }
               } catch (SpellCheckException var10) {
               }
            }

            return suggestions.isEmpty()
               ? KeyboardPredictor.PredictionSet.EMPTY
               : new KeyboardPredictor.PredictionSet(query.text(), query.start(), query.cursor(), query.token(), List.copyOf(suggestions));
         }
      }

      private KeyboardPredictor.Query query(String text, int cursor) {
         String value = text == null ? "" : text;
         int end = Math.max(0, Math.min(cursor, value.length()));
         if (end < value.length() && KeyboardPredictor.isWordChar(value.charAt(end))) {
            return null;
         } else {
            int start = end;

            while (start > 0 && KeyboardPredictor.isWordChar(value.charAt(start - 1))) {
               start--;
            }

            if (start == end) {
               return null;
            } else {
               String token = value.substring(start, end).toLowerCase(Locale.ROOT);
               return !KeyboardPredictor.isDictionaryWord(token)
                  ? null
                  : new KeyboardPredictor.Query(value, start, end, token, token.substring(0, Math.min(6, token.length())));
            }
         }
      }
   }

   public record PredictionSet(String text, int start, int cursor, String token, List<String> suggestions) {
      public static final KeyboardPredictor.PredictionSet EMPTY = new KeyboardPredictor.PredictionSet("", 0, 0, "", List.of());

      public boolean isEmpty() {
         return this.suggestions.isEmpty();
      }
   }

   private record Query(String text, int start, int cursor, String token, String bucket) {
   }

   private record RankedWord(String term, double count) {
   }
}
