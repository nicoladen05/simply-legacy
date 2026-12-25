package creepereater.l4jaddons.client.features.sharedkeyboard;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public record KeyboardLayout(String[][] letters, String[][] symbols, String[][] accents) {
   private static final Gson GSON = new Gson();
   public static final KeyboardLayout PS3 = load("ps3");
   public static final KeyboardLayout XBOX_360 = load("xbox360");

   public KeyboardLayout(String[][] letters, String[][] symbols, String[][] accents) {
      validate("letters", letters);
      validate("symbols", symbols);
      validate("accents", accents);
      if (letters.length != symbols.length || letters.length != accents.length) {
         throw new IllegalArgumentException("Keyboard layouts must have the same row count");
      } else if (letters[0].length == symbols[0].length && letters[0].length == accents[0].length) {
         this.letters = letters;
         this.symbols = symbols;
         this.accents = accents;
      } else {
         throw new IllegalArgumentException("Keyboard layouts must have the same column count");
      }
   }

   public int rows() {
      return this.letters.length;
   }

   public int columns() {
      return this.letters[0].length;
   }

   public String label(KeyboardPage page, boolean caps, int row, int col) {
      String label = this.rows(page)[row][col];
      return caps && page != KeyboardPage.SYMBOLS ? label.toUpperCase(Locale.ROOT) : label;
   }

   private String[][] rows(KeyboardPage page) {
      return switch (page) {
         case LETTERS -> this.letters;
         case SYMBOLS -> this.symbols;
         case ACCENTS -> this.accents;
      };
   }

   private static void validate(String name, String[][] rows) {
      if (rows != null && rows.length != 0 && rows[0] != null && rows[0].length != 0) {
         int columns = rows[0].length;

         for (String[] row : rows) {
            if (row == null || row.length != columns) {
               throw new IllegalArgumentException(name + " layout must be rectangular");
            }
         }
      } else {
         throw new IllegalArgumentException(name + " layout cannot be empty");
      }
   }

   private static KeyboardLayout load(String name) {
      String path = "assets/l4jaddons/keyboard/layouts/" + name + ".json";

      try {
         KeyboardLayout var5;
         try (InputStream stream = KeyboardLayout.class.getClassLoader().getResourceAsStream(path)) {
            if (stream == null) {
               throw new IllegalStateException("Missing keyboard layout: " + path);
            }

            try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
               KeyboardLayout.Data data = (KeyboardLayout.Data)GSON.fromJson(reader, KeyboardLayout.Data.class);
               var5 = new KeyboardLayout(data.letters, data.symbols, data.accents);
            }
         }

         return var5;
      } catch (JsonSyntaxException | IOException var10) {
         throw new IllegalStateException("Failed to load keyboard layout: " + path, var10);
      }
   }

   private static final class Data {
      private String[][] letters;
      private String[][] symbols;
      private String[][] accents;
   }
}
