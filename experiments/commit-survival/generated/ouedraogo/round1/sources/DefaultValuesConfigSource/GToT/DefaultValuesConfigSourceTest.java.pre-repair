package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class DefaultValuesConfigSourceTest {

    /* ----------------------------------------------------------------------
     * Helper method to create a DefaultValuesConfigSource with the given map.
     * ---------------------------------------------------------------------- */
    private DefaultValuesConfigSource createSource(Map<String, String> map) {
        return new DefaultValuesConfigSource(map);
    }

    /* ----------------------------------------------------------------------
     * 1. Test constructors and getPropertyNames()
     * ---------------------------------------------------------------------- */
    @Test
    public void testConstructorAndGetPropertyNames() {
        Map<String, String> input = new HashMap<>();
        input.put("alpha", "1");
        input.put("beta", "2");
        DefaultValuesConfigSource source = createSource(input);

        Set<String> names = source.getPropertyNames();
        assertEquals("Should contain exactly two property names", 2, names.size());
        assertTrue(names.contains("alpha"));
        assertTrue(names.contains("beta"));
    }

    /* ----------------------------------------------------------------------
     * 2. Test getValue() for an exact (non‑wildcard) property
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetValueExactMatch() {
        Map<String, String> input = new HashMap<>();
        input.put("app.port", "8080");
        DefaultValuesConfigSource source = createSource(input);

        assertEquals("8080", source.getValue("app.port"));
    }

    /* ----------------------------------------------------------------------
     * 3. Test getValue() when the property is not present – should return null
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetValueMissingReturnsNull() {
        Map<String, String> input = new HashMap<>();
        input.put("existing", "value");
        DefaultValuesConfigSource source = createSource(input);

        assertNull("Missing property should return null", source.getValue("non.existing"));
    }

    /* ----------------------------------------------------------------------
     * 4. Test wildcard handling – a property name containing '*' is stored in
     *    the wildcards map and is used when an exact match is missing.
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetValueWildcardMatch() {
        Map<String, String> input = new HashMap<>();
        input.put("db.*", "default-db");
        DefaultValuesConfigSource source = createSource(input);

        // The exact name is not in the properties map, but should be resolved via wildcard
        assertEquals("Wildcard value should be returned", "default-db", source.getValue("db.mysql"));
        assertEquals("Wildcard value should be returned", "default-db", source.getValue("db.postgres"));
    }

    /* ----------------------------------------------------------------------
     * 5. Verify that wildcard entries are *not* part of the property names set
     * ---------------------------------------------------------------------- */
    @Test
    public void testWildcardNamesNotInPropertyNames() {
        Map<String, String> input = new HashMap<>();
        input.put("service.*", "default-service");
        input.put("service.timeout", "30");
        DefaultValuesConfigSource source = createSource(input);

        Set<String> names = source.getPropertyNames();
        assertTrue("Exact property should be present", names.contains("service.timeout"));
        assertFalse("Wildcard key must not appear in property names", names.contains("service.*"));
    }

    /* ----------------------------------------------------------------------
     * 6. Ensure that duplicate exact property names are ignored (first wins)
     * ---------------------------------------------------------------------- */
    @Test
    public void testAddDefaultDuplicateExactPropertyIsIgnored() {
        // Use the package‑private addDefault method directly (test class is in same package)
        Map<String, String> empty = new HashMap<>();
        DefaultValuesConfigSource source = createSource(empty);

        source.addDefault("dup.key", "first");
        source.addDefault("dup.key", "second"); // should be ignored

        assertEquals("First value must win", "first", source.getValue("dup.key"));
    }

    /* ----------------------------------------------------------------------
     * 7. Ensure that duplicate wildcard entries are overridden (last wins)
     * ---------------------------------------------------------------------- */
    @Test
    public void testAddDefaultDuplicateWildcardOverrides() {
        Map<String, String> empty = new HashMap<>();
        DefaultValuesConfigSource source = createSource(empty);

        source.addDefault("cache.*", "first");
        source.addDefault("cache.*", "second"); // wildcard map uses put, so second wins

        assertEquals("Second wildcard value should be used", "second", source.getValue("cache.redis"));
    }

    /* ----------------------------------------------------------------------
     * 8. Null argument handling for getValue – should throw NullPointerException
     * ---------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testGetValueNullArgumentThrowsNPE() {
        Map<String, String> input = new HashMap<>();
        input.put("some.prop", "value");
        DefaultValuesConfigSource source = createSource(input);

        source.getValue(null); // triggers NPE in PropertyName constructor
    }

    /* ----------------------------------------------------------------------
     * 9. Null map passed to constructor – should throw NullPointerException
     * ---------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testConstructorNullMapThrowsNPE() {
        new DefaultValuesConfigSource(null);
    }
}
