package dev.lumenmc.ui;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class LangTest {
    private static Set<String> keys(String lang) throws IOException {
        Path file = Path.of("src/main/resources/assets/lumenui/lang/" + lang + ".json");
        return new TreeSet<>(JsonParser.parseString(Files.readString(file)).getAsJsonObject().keySet());
    }

    @Test
    void bothLanguagesHaveTheSameKeys() throws IOException {
        assertEquals(keys("en_us"), keys("es_ar"));
    }

    @Test
    void everyKeyUsedInCodeExists() throws IOException {
        Set<String> known = keys("en_us");
        Pattern key = Pattern.compile("\"(lumenui\\.[a-z_]+\\.[a-z_]+)\"");
        try (Stream<Path> files = Files.walk(Path.of("src/main/java"))) {
            for (Path p : files.filter(f -> f.toString().endsWith(".java")).toList()) {
                Matcher m = key.matcher(Files.readString(p));
                while (m.find()) assertTrue(known.contains(m.group(1)), m.group(1) + " in " + p.getFileName());
            }
        }
    }
}
