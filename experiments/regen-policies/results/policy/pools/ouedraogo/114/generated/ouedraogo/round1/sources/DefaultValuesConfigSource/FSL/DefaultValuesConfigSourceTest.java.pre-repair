package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import io.smallrye.config.PropertyName;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class DefaultValuesConfigSourceTest {

    @Test
    public void testConstructorPopulatesPropertiesAndNames() {
        Map<String, String> init = new HashMap<>();
        init.put("first", "1");
        init.put("second", "2");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(init);
        Set<String> names = source.getPropertyNames();

        assertEquals("Should contain exactly two property names", 2, names.size());
        assertTrue("Should contain 'first'", names.contains("first"));
        assertTrue("Should contain 'second'", names.contains("second"));
        assertEquals("Exact value for 'first' must be returned", "1", source.getValue("first"));
        assertEquals("Exact value for 'second' must be returned", "2", source.getValue("second"));
    }

    @Test
    public void testGetValueReturnsNullWhenAbsent() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());

        assertNull("Non‑existent key should return null", source.getValue("nonexistent"));
    }

    @Test
    public void testWildcardIsStoredSeparatelyAndRetrievedByExactMatch() {
        Map<String, String> init = new HashMap<>();
        init.put("plain.key", "plain");
        init.put("wild.*", "wildcardValue"); // contains '*', should go to wildcards map

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(init);

        // regular property works as before
        assertEquals("plain", source.getValue("plain.key"));

        // wildcard key is not part of getPropertyNames (only concrete properties are)
        assertFalse("Wildcard entry must not appear in property names",
                source.getPropertyNames().contains("wild.*"));

        // Retrieval works only when the exact wildcard pattern string is used
        assertEquals("wildcardValue", source.getValue("wild.*"));
        // A different key that would match the pattern does NOT resolve (no pattern matching logic here)
        assertNull("Different key should not match wildcard entry", source.getValue("wild.something"));
    }

    @Test
    public void testAddDefaultDoesNotOverwriteExistingProperty() {
        Map<String, String> init = new HashMap<>();
        init.put("dup", "original");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(init);

        // Attempt to add the same property with a different value
        source.addDefault("dup", "newValue");

        // Value must stay the original one because putIfAbsent is used
        assertEquals("original", source.getValue("dup"));
    }

    @Test
    public void testAddDefaultDoesNotOverwriteExistingWildcard() {
        Map<String, String> init = new HashMap<>();
        init.put("pattern.*", "firstWildcard");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(init);

        // Attempt to add the same wildcard with a different value
        source.addDefault("pattern.*", "secondWildcard");

        // Value must stay the first one because putIfAbsent is used
        assertEquals("firstWildcard", source.getValue("pattern.*"));
    }

    @Test
    public void testAddDefaultsHandlesMixedEntries() {
        Map<String, String> mixed = new HashMap<>();
        mixed.put("alpha", "A");
        mixed.put("beta.*", "B");
        mixed.put("gamma", "C");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());

        // Use the package‑private addDefaults method (test class is in the same package)
        source.addDefaults(mixed);

        // Verify concrete properties
        assertEquals("A", source.getValue("alpha"));
        assertEquals("C", source.getValue("gamma"));
        assertTrue(source.getPropertyNames().contains("alpha"));
        assertTrue(source.getPropertyNames().contains("gamma"));
        assertFalse(source.getPropertyNames().contains("beta.*")); // wildcard should not be in the set

        // Verify wildcard entry
        assertEquals("B", source.getValue("beta.*"));
        assertNull(source.getValue("beta.something")); // no pattern matching, only exact match
    }

    @Test
    public void testOrdinalAndNameAreInheritedCorrectly() {
        // The AbstractConfigSource constructor stores name and ordinal; we can verify via getters.
        // Those getters are defined in AbstractConfigSource (not shown), but they are public.
        // Since we cannot import AbstractConfigSource directly here, we rely on the inherited methods.
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>(), "MySource", 123);
        assertEquals("MySource", source.getName());
        assertEquals(123, source.getOrdinal());
    }
}
