package com.docorganizer.logic;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Pattern;

public class Categorizer {

    static class Cat {
        public String name;
        public List<String> patterns;
    }

    private static List<Cat> cats;

    static {
        try {
            ObjectMapper m = new ObjectMapper();
            InputStream is = Categorizer.class.getResourceAsStream("/categories.json");
            cats = m.readValue(is, new TypeReference<List<Cat>>(){});
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String categorize(String text, String filename) {
        String lower = (text == null ? "" : text).toLowerCase() + " " + filename.toLowerCase();
        if (cats != null) {
            for (Cat c : cats) {
                for (String p : c.patterns) {
                    Pattern pattern = Pattern.compile(p, Pattern.CASE_INSENSITIVE);
                    if (pattern.matcher(lower).find()) return c.name;
                }
            }
        }
        return "Unknown";
    }

    public static String extractVendor(String text, String filename) {
        // Simple heuristic: first capitalized word sequences in filename or first line in text
        try {
            String[] parts = filename.split("[_\\- ]");
            if (parts.length > 1) return parts[0];
            String firstLine = text.split("\\r?\\n")[0];
            String[] words = firstLine.split(" ");
            String candidate = words.length>0?words[0]:"Unknown";
            return candidate.replaceAll("[^A-Za-z0-9]", "");
        } catch (Exception e) { return "Unknown"; }
    }

    public static String extractDate(String text) {
        // Very simple: find first occurrence of yyyy-mm-dd or dd/mm/yyyy or dd.mm.yyyy 
        String lower = text == null?"":text;
        // yyyy-mm-dd
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d{4}-\\d{2}-\\d{2})").matcher(lower);
        if (m.find()) return m.group(1);
        // dd/mm/yyyy or dd.mm.yyyy
        m = java.util.regex.Pattern.compile("(\\d{2}[\\/.]\\d{2}[\\/.]\\d{4})").matcher(lower);
        if (m.find()) {
            String found = m.group(1).replace('/', '-').replace('.', '-');
            // convert to yyyy-mm-dd if dd-mm-yyyy
            String[] parts = found.split("-");
            if (parts.length==3) {
                return parts[2]+"-"+parts[1]+"-"+parts[0];
            }
            return found;
        }
        return LocalDate.now().format(DateTimeFormatter.ISO_DATE);
    }
}
