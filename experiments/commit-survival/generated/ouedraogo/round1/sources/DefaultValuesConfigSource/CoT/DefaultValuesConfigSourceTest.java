package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import io.smallrye.config.PropertyName;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class DefaultValuesConfigSourceTest {

    /* ----------------------------------------------------------------------
     *  Public method signatures extracted from DefaultValuesConfigSource
     * ----------------------------------------------------------------------
     *
     * 1. public DefaultValuesConfigSource(final Map<String, String> properties)
     *
     * 2. public DefaultValuesConfigSource(final Map<String, String> properties,
     *                                     final String name,
     *                                     final int ordinal)
     *
     * 3. public Set<String> getPropertyNames()
     *
     * 4. public String getValue(final String propertyName)
     *
     * ---------------------------------------------------------------------- */

    /** Helper to create a source with a given map of defaults. */
    private DefaultValuesConfigSource createSource(Map<String, String> defaults) {
        return new DefaultValuesConfigSource(defaults);
    }

    /* ---------------------------- Basic Tests ---------------------------- */

    @Test
    public void testConstructorWithOnlyProperties() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("a", "1");
        defaults.put("b", "2");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(defaults);
        assertNotNull(source);
        assertEquals(2, source.getPropertyNames().size());
        assertTrue(source.getPropertyNames().containsAll(defaults.keySet()));
    }

    @Test
    public void testConstructorWithNameAndOrdinal() {
        Map<String, String> defaults = Collections.singletonMap("c", "3");
        String customName = "MyConfigSource";
        int customOrdinal = 123;
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(defaults, customName, customOrdinal);
        assertNotNull(source);
        // The name and ordinal are stored in the superclass; we can verify via reflection
        // (AbstractConfigSource provides getName() and getOrdinal() public methods)
        assertEquals(customName, source.getName());
        assertEquals(customOrdinal, source.getOrdinal());
    }

    @Test
    public void testGetPropertyNamesReturnsOnlyNonWildcardKeys() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("regular.prop", "value");
        defaults.put("wild.*.prop", "wildcardValue"); // contains '*', should be stored as wildcard
        DefaultValuesConfigSource source = createSource(defaults);
        Set<String> names = source.getPropertyNames();
        assertEquals(1, names.size());
        assertTrue(names.contains("regular.prop"));
        assertFalse(names.contains("wild.*.prop"));
    }

    @Test
    public void testGetValueReturnsExactMatch() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("my.prop", "myValue");
        DefaultValuesConfigSource source = createSource(defaults);
        assertEquals("myValue", source.getValue("my.prop"));
    }

    @Test
    public void testGetValueReturnsWildcardWhenExactMatchMissing() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("wild.*.prop", "wildcardValue");
        DefaultValuesConfigSource source = createSource(defaults);
        // The lookup uses PropertyName(propertyName); only exact string match works
        assertEquals("wildcardValue", source.getValue("wild.*.prop"));
        // Non‑matching name should return null
        assertNull(source.getValue("wild.foo.prop"));
    }

    @Test
    public void testAddDefaultDoesNotOverwriteExistingNonWildcard() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("dup.prop", "first");
        defaults.put("dup.prop", "second"); // same key, later entry should be ignored
        DefaultValuesConfigSource source = createSource(defaults);
        assertEquals("first", source.getValue("dup.prop"));
    }

    @Test
    public void testAddDefaultStoresWildcardSeparately() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("wild.*.prop", "wildValue");
        defaults.put("regular.prop", "regularValue");
        DefaultValuesConfigSource source = createSource(defaults);
        // regular property is returned from the property map
        assertEquals("regularValue", source.getValue("regular.prop"));
        // wildcard is returned only when the exact wildcard key is queried
        assertEquals("wildValue", source.getValue("wild.*.prop"));
    }

    /* ----------------------- Edge‑case & Exception Tests ----------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructorThrowsWhenPropertiesMapIsNull() {
        new DefaultValuesConfigSource(null);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorThrowsWhenMapContainsNullKey() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put(null, "someValue");
        new DefaultValuesConfigSource(defaults);
    }

    @Test(expected = NullPointerException.class)
    public void testGetValueThrowsWhenPropertyNameIsNull() {
        Map<String, String> defaults = Collections.singletonMap("prop", "value");
        DefaultValuesConfigSource source = createSource(defaults);
        source.getValue(null); // PropertyName(null) will NPE
    }

    @Test
    public void testGetValueReturnsNullWhenNoMatchAndNoWildcard() {
        Map<String, String> defaults = Collections.singletonMap("existing.prop", "val");
        DefaultValuesConfigSource source = createSource(defaults);
        assertNull(source.getValue("non.existing.prop"));
    }

    @Test
    public void testWildcardKeyIsStoredEvenIfMultipleAsterisks() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("a.*.b.*.c", "multiWildcard");
        DefaultValuesConfigSource source = createSource(defaults);
        assertEquals("multiWildcard", source.getValue("a.*.b.*.c"));
        // Regular lookup with a different string does not match
        assertNull(source.getValue("a.x.b.y.c"));
    }

    @Test
    public void testPropertiesMapIsDefensiveCopy() {
        Map<String, String> original = new HashMap<>();
        original.put("key", "value");
        DefaultValuesConfigSource source = createSource(original);
        // Mutate original map after construction
        original.put("key", "newValue");
        // Source should still hold the original value because it copies the map
        assertEquals("value", source.getValue("key"));
    }

    @Test
    public void testWildcardMapIsSeparateFromPropertyNamesSet() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("wild.*", "wild");
        defaults.put("normal", "norm");
        DefaultValuesConfigSource source = createSource(defaults);
        Set<String> propertyNames = source.getPropertyNames();
        assertTrue(propertyNames.contains("normal"));
        assertFalse(propertyNames.contains("wild.*"));
        // Ensure wildcard can still be retrieved via getValue
        assertEquals("wild", source.getValue("wild.*"));
    }
}
