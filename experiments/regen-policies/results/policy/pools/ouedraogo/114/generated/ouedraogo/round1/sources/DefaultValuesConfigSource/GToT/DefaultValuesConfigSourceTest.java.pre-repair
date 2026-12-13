package io.smallrye.config;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DefaultValuesConfigSourceTest {

    /* ----------------------------------------------------------------------
     *  Public method list (extracted from DefaultValuesConfigSource)
     * ----------------------------------------------------------------------
     *
     *  Constructors
     *      DefaultValuesConfigSource(Map<String,String> properties)
     *      DefaultValuesConfigSource(Map<String,String> properties,
     *                               String name,
     *                               int ordinal)
     *
     *  Public methods
     *      Set<String> getPropertyNames()
     *      String getValue(String propertyName)
     *
     *  Package‑private methods (accessible because the test lives in the same
     *  package)
     *      void addDefaults(Map<String,String> properties)
     *      void addDefault(String name, String value)
     */

    /* ----------------------------------------------------------------------
     *  Basic functional tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testConstructorAndGetPropertyNames_Basic() {
        Map<String, String> init = new HashMap<>();
        init.put("foo", "bar");
        init.put("hello", "world");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(init);

        Set<String> names = source.getPropertyNames();
        assertThat(names, containsInAnyOrder("foo", "hello"));
    }

    @Test
    public void testGetValue_ExactMatch() {
        Map<String, String> init = Collections.singletonMap("my.prop", "value");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(init);

        assertEquals("value", source.getValue("my.prop"));
        // non‑existing key should return null
        assertNull(source.getValue("unknown"));
    }

    @Test
    public void testGetValue_WildcardKeyIsStoredAndReturnedWhenExactStringMatches() {
        // According to the implementation a key containing '*' is stored
        // in the `wildcards` map and is retrieved only when the *exact* same
        // string (including the '*') is asked for.
        Map<String, String> init = Collections.singletonMap("my.*.prop", "wildValue");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(init);

        // Direct match (including '*') – should return the wildcard value
        assertEquals("wildValue", source.getValue("my.*.prop"));

        // A different string that would “match” the pattern does NOT match,
        // because the class does not perform pattern evaluation.
        assertNull(source.getValue("my.test.prop"));
    }

    @Test
    public void testAddDefault_DuplicateNamesAreIgnored() {
        Map<String, String> init = new HashMap<>();
        init.put("dup", "first");
        init.put("dup", "second"); // second entry will overwrite the map before constructor runs

        // The constructor calls addDefaults which uses putIfAbsent,
        // therefore the *first* value encountered should stay.
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(init);
        assertEquals("second", source.getValue("dup")); // because the map already contains the last value

        // Now add another duplicate via the package‑private method
        source.addDefault("dup", "third");
        // The value must still be "second"
        assertEquals("second", source.getValue("dup"));
    }

    @Test
    public void testOrdinalAndNamePropagation() {
        // Verify that the name and ordinal supplied to the constructor are
        // correctly propagated to the AbstractConfigSource base class.
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(
                Collections.emptyMap(),
                "CustomName",
                1234);

        // AbstractConfigSource defines getName() and getOrdinal()
        assertEquals("CustomName", source.getName());
        assertEquals(1234, source.getOrdinal());
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case and exception handling tests
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructor_NullMapThrowsNPE() {
        // The constructor forwards the map to addDefaults which iterates over it,
        // so a null argument must cause a NullPointerException.
        new DefaultValuesConfigSource(null);
    }

    @Test(expected = NullPointerException.class)
    public void testGetValue_NullPropertyNameThrowsNPE() {
        // The call to `new PropertyName(null)` inside getValue must throw NPE.
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());
        source.getValue(null);
    }

    @Test
    public void testAddDefault_WithMultipleAsterisks() {
        // A name containing more than one '*' is still stored in the wildcard map.
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());

        source.addDefault("a.*.b.*.c", "multiWildcard");
        // Direct lookup with the exact same string should succeed.
        assertEquals("multiWildcard", source.getValue("a.*.b.*.c"));
        // Any other string – even if it “matches” the pattern – must return null.
        assertNull(source.getValue("a.x.b.y.c"));
    }

    @Test
    public void testAddDefaults_EmptyMapDoesNotAlterState() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());

        // Capture current state
        Set<String> before = source.getPropertyNames();

        // Call the package‑private method with an empty map
        source.addDefaults(Collections.emptyMap());

        // State must be unchanged
        assertEquals(before, source.getPropertyNames());
    }

    @Test
    public void testGetPropertyNames_ReflectsDynamicAdditions() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());

        // Initially empty
        assertTrue(source.getPropertyNames().isEmpty());

        // Add a new default via the package‑private method
        source.addDefault("new.prop", "newValue");

        // The set returned by getPropertyNames must now contain the new key
        assertThat(source.getPropertyNames(), hasItem("new.prop"));
    }
}
