/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.render.text;

import dev.dio.client.ClientContext;
import dev.dio.client.modules.client.UIModule;
import dev.dio.client.settings.NamedEntry;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import net.minecraft.ChatFormatting;
import org.apache.commons.io.IOUtils;

public final class LanguageTable {
   private final Map<String, String> translations = new HashMap<>();

   public LanguageTable() {
      InputStream languageInput = UIModule.LanguageChoice.ENGLISH.openStream();
      this.load(languageInput);
   }

   public void load(InputStream input) {
      try {
         Map<String, String> targetTranslations = this.translations;
         Charset encoding = StandardCharsets.UTF_8;
         parseInto(targetTranslations, IOUtils.toString(input, encoding));
      } catch (Throwable ignoredFailure) {
      }
   }

   private static void parseInto(Map<String, String> table, String languageText) {
      table.clear();
      String sectionPrefix = "";
      for (String line : languageText.split("\n")) {
         line = line.trim();
         if (line.isEmpty()) {
            continue;
         }
         if (line.charAt(0) == '#') {
            continue;
         }
         if (line.charAt(0) == ';') {
            continue;
         }
         if (line.charAt(0) == '['
            && line.charAt(line.length() - 1) == ']'
            && line.length() > 2) {
            int sectionNameEnd = line.length() - 1;
            sectionPrefix = line.substring(1, sectionNameEnd) + ".";
            continue;
         }

         int separatorIndex = line.indexOf('=');
         if (separatorIndex == -1) {
            continue;
         }
         String untrimmedKey = line.substring(0, separatorIndex);
         String trimmedKey = untrimmedKey.trim();
         String key = (sectionPrefix + "\u0001")
            .replaceFirst("\u0001", Matcher.quoteReplacement(trimmedKey));
         String untrimmedValue = line.substring(separatorIndex + 1);
         String value = untrimmedValue.trim();
         if (value.length() >= 2
            && value.startsWith("\"")
            && value.endsWith("\"")) {
            value = value.substring(1, value.length() - 1);
         }
         value = value.replace("\\n", "\n");
         value = value.replace("<red>", ChatFormatting.RED.toString());
         value = value.replace("<yellow>", ChatFormatting.YELLOW.toString());
         table.put(key, value);
      }
   }

   public String getTranslation(String key) {
      return this.translations.get(key);
   }

   public String getTranslationOrDefault(String key, String fallback) {
      return this.translations.getOrDefault(key, fallback);
   }

   public static String translate(String key, String fallback) {
      LanguageTable table = ClientContext.languageTable;
      if (table == null) {
         return fallback;
      }
      String translation = table.getTranslation(key);
      return translation == null ? fallback : translation;
   }

   public static String displayName(String keyPrefix, String name) {
      if (name == null) {
         return "";
      }
      return translate(keyPrefix + name, name);
   }

   public static String displayValue(NamedEntry entry) {
      if (entry == null) {
         return "";
      }
      String name = entry.getName();
      return translate("names.values." + name, name);
   }
}
