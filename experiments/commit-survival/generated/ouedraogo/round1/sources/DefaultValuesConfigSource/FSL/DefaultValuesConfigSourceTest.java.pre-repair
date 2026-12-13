package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class DefaultValuesConfigSourceTest {

    @Test
    public void testConstructorCopiesPropertiesAndProvidesValues() {
        Map<String, String> input = new HashMap<>();
        input.put("app.name", "demo");
        input.put("app.version", "1.0");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(input, "TestSource", 100);

        // Verify that the source reports the correct property names
        Set<String> names = source.getPropertyNames();
        assertEquals(2, names.size());
        assertTrue(names.contains("app.name"));
        assertTrue(names.contains("app.version"));

        // Verify that getValue returns the values supplied at construction time
        assertEquals("demo", source.getValue("app.name"));
        assertEquals("1.0", source.getValue("app.version"));

        // Changing the original map after construction must NOT affect the source
        input.put("app.name", "changed");
        assertEquals("demo", source.getValue("app.name"));
    }

    @Test
    public void testAddDefaultSimplePropertyIsStoredAndNotOverwritten() {
        Map<String, String> empty = new HashMap<>();
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(empty);

        // First insertion
        source.addDefault("simple.key", "first");
        assertEquals("first", source.getValue("simple.key"));

        // Attempt to overwrite with a second value – should be ignored because of putIfAbsent
        source.addDefault("simple.key", "second");
        assertEquals("first", source.getValue("simple.key"));
    }

    @Test
    public void testAddDefaultWildcardIsStoredSeparately() {
        Map<String, String> empty = new HashMap<>();
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(empty);

        // Add a wildcard entry
        source.addDefault("db.*.url", "jdbc:h2:mem");

        // The wildcard key itself should be retrievable via getValue (PropertyName equality is based on the raw string)
        assertEquals("jdbc:h2:mem", source.getValue("db.*.url"));

        // A non‑matching key should not return the wildcard value
        assertNull(source.getValue("db.production.url"));
    }

    @Test
    public void testAddDefaultsBulkInsertionHandlesMixedKeys() {
        Map<String, String> mixed = new HashMap<>();
        mixed.put("service.timeout", "30");
        mixed.put("service.*.endpoint", "http://default");
        mixed.put("feature.enabled", "true");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(mixed);

        // Simple keys
        assertEquals("30", source.getValue("service.timeout"));
        assertEquals("true", source.getValue("feature.enabled"));

        // Wildcard key
        assertEquals("http://default", source.getValue("service.*.endpoint"));

        // Verify that the property names set only contains the non‑wildcard keys
        Set<String> names = source.getPropertyNames();
        assertEquals(2, names.size());
        assertTrue(names.contains("service.timeout"));
        assertTrue(names.contains("feature.enabled"));
        assertFalse(names.contains("service.*.endpoint"));
    }

    @Test
    public void testGetValueReturnsNullWhenNoMatch() {
        Map<String, String> empty = new HashMap<>();
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(empty);

        assertNull(source.getValue("non.existent"));
    }

    @Test
    public void testOrdinalAndNameArePreservedFromSuperclass() {
        Map<String, String> empty = new HashMap<>();
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(empty, "MySource", 42);

        // AbstractConfigSource provides getName() and getOrdinal()
        assertEquals("MySource", source.getName());
        assertEquals(42, source.getOrdinal());
    }
}
