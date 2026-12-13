package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class DefaultValuesConfigSourceTest {

    @Test
    public void constructorPopulatesPropertiesAndWildcards() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("app.name", "myapp");          // normal property
        defaults.put("db.*.url", "jdbc:h2:mem");    // wildcard property

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(defaults, "TestSource", 100);

        // normal property should be stored in the properties map
        assertEquals("myapp", source.getValue("app.name"));
        // wildcard property should be stored in the wildcards map
        assertEquals("jdbc:h2:mem", source.getValue("db.*.url"));

        // getPropertyNames returns only the normal property names
        Set<String> names = source.getPropertyNames();
        assertTrue(names.contains("app.name"));
        assertFalse(names.contains("db.*.url"));
        assertEquals(1, names.size());
    }

    @Test
    public void getValueReturnsExactPropertyWhenPresent() {
        Map<String, String> defaults = Collections.singletonMap("server.port", "8080");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(defaults);

        assertEquals("8080", source.getValue("server.port"));
    }

    @Test
    public void getValueFallsBackToWildcardWhenExactNotPresent() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("service.*.timeout", "30s");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(defaults);

        // exact name not present, but same wildcard key should be returned
        assertEquals("30s", source.getValue("service.*.timeout"));
    }

    @Test
    public void getValueReturnsNullWhenNoMatch() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());

        assertNull(source.getValue("non.existent"));
        assertNull(source.getValue("wild.*.none"));
    }

    @Test
    public void addDefaultDoesNotOverwriteExistingNormalProperty() {
        Map<String, String> defaults = Collections.singletonMap("feature.enabled", "true");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(defaults);

        // attempt to overwrite the existing property
        source.addDefault("feature.enabled", "false");
        assertEquals("true", source.getValue("feature.enabled"));
    }

    @Test
    public void addDefaultDoesNotOverwriteExistingWildcard() {
        Map<String, String> defaults = Collections.singletonMap("log.*.level", "INFO");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(defaults);

        // attempt to overwrite the existing wildcard
        source.addDefault("log.*.level", "DEBUG");
        assertEquals("INFO", source.getValue("log.*.level"));
    }

    @Test
    public void addDefaultAddsNewNormalProperty() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());

        source.addDefault("cache.size", "256");
        assertEquals("256", source.getValue("cache.size"));
        assertTrue(source.getPropertyNames().contains("cache.size"));
    }

    @Test
    public void addDefaultAddsNewWildcardProperty() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());

        source.addDefault("metrics.*.enabled", "true");
        assertEquals("true", source.getValue("metrics.*.enabled"));
        // wildcards are not part of the property names set
        assertFalse(source.getPropertyNames().contains("metrics.*.enabled"));
    }

    @Test
    public void addDefaultsAddsMultipleEntriesIncludingWildcards() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());

        Map<String, String> many = new LinkedHashMap<>();
        many.put("a.b.c", "value1");          // normal
        many.put("x.*.y", "value2");          // wildcard
        many.put("z", "value3");              // normal

        source.addDefaults(many);

        // verify normal entries
        assertEquals("value1", source.getValue("a.b.c"));
        assertEquals("value3", source.getValue("z"));
        // verify wildcard entry
        assertEquals("value2", source.getValue("x.*.y"));

        // only normal entries appear in property names
        Set<String> names = source.getPropertyNames();
        assertTrue(names.containsAll(Arrays.asList("a.b.c", "z")));
        assertFalse(names.contains("x.*.y"));
        assertEquals(2, names.size());
    }

    @Test
    public void putIfAbsentBehaviorPreventsLaterOverwrite() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());

        // first insertion
        source.addDefault("dup.key", "first");
        // second insertion with same key should be ignored
        source.addDefault("dup.key", "second");
        assertEquals("first", source.getValue("dup.key"));

        // same for wildcard
        source.addDefault("dup.*.key", "firstWildcard");
        source.addDefault("dup.*.key", "secondWildcard");
        assertEquals("firstWildcard", source.getValue("dup.*.key"));
    }
}
