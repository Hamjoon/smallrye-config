package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import io.smallrye.config.PropertyName;
import org.junit.Test;
import java.util.*;

import static org.junit.Assert.*;

public class DefaultValuesConfigSourceTest {

    /* -----------------------------------------------------------------------
     * List of public methods (including constructors) in DefaultValuesConfigSource
     * -----------------------------------------------------------------------
     * 1. public DefaultValuesConfigSource(final Map<String, String> properties)
     * 2. public DefaultValuesConfigSource(final Map<String, String> properties,
     *                                      final String name,
     *                                      final int ordinal)
     * 3. public Set<String> getPropertyNames()
     * 4. public String getValue(final String propertyName)
     * ----------------------------------------------------------------------- */

    /*** Basic test for constructor that takes only a properties map ***/
    @Test
    public void testConstructorSingleArgCopiesMap() {
        Map<String, String> original = new HashMap<>();
        original.put("key1", "value1");
        original.put("key2", "value2");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(original);

        // The source must contain the same entries initially
        assertEquals(2, source.getPropertyNames().size());
        assertEquals("value1", source.getValue("key1"));
        assertEquals("value2", source.getValue("key2"));

        // Modifying the original map must NOT affect the source (defensive copy)
        original.put("key3", "value3");
        assertNull(source.getValue("key3"));
        assertEquals(2, source.getPropertyNames().size());
    }

    /*** Basic test for the three‑argument constructor ***/
    @Test
    public void testConstructorThreeArgsKeepsNameAndOrdinal() {
        Map<String, String> props = Collections.singletonMap("a", "b");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(props, "MySource", 123);

        // The name and ordinal are stored in the superclass (AbstractConfigSource).
        // They are accessible via the inherited methods getName() and getOrdinal().
        assertEquals("MySource", source.getName());
        assertEquals(123, source.getOrdinal());
    }

    /*** Test getPropertyNames on an empty source ***/
    @Test
    public void testGetPropertyNamesEmpty() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());
        assertTrue(source.getPropertyNames().isEmpty());
    }

    /*** Test getValue returns the exact property value ***/
    @Test
    public void testGetValueExactMatch() {
        Map<String, String> map = new HashMap<>();
        map.put("my.prop", "myValue");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(map);

        assertEquals("myValue", source.getValue("my.prop"));
    }

    /*** Test getValue returns a wildcard value when the exact name is not present ***/
    @Test
    public void testGetValueWildcardMatch() {
        // The wildcard is stored with a '*', but retrieval uses the same string as key.
        Map<String, String> map = new HashMap<>();
        map.put("wild.*.prop", "wildValue");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(map);

        // Because getValue looks up a PropertyName created from the exact argument,
        // only an exact identical string will match the wildcard entry.
        assertEquals("wildValue", source.getValue("wild.*.prop"));
        // A different string does NOT match the wildcard entry.
        assertNull(source.getValue("wild.foo.prop"));
    }

    /*** Test getValue returns null when nothing matches ***/
    @Test
    public void testGetValueNoMatchReturnsNull() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());
        assertNull(source.getValue("non.existent"));
    }

    /*** Edge case: passing null to the constructor should throw NPE ***/
    @Test(expected = NullPointerException.class)
    public void testConstructorNullMapThrowsNPE() {
        new DefaultValuesConfigSource(null);
    }

    /*** Edge case: getValue(null) should throw NPE (PropertyName does not accept null) ***/
    @Test(expected = NullPointerException.class)
    public void testGetValueNullArgumentThrowsNPE() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());
        source.getValue(null);
    }

    /*** Package‑private addDefault – ensure putIfAbsent semantics ***/
    @Test
    public void testAddDefaultPutIfAbsent() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());

        // First addition should succeed
        source.addDefault("dup.key", "first");
        assertEquals("first", source.getValue("dup.key"));

        // Second addition with same name must NOT overwrite the first one
        source.addDefault("dup.key", "second");
        assertEquals("first", source.getValue("dup.key"));
    }

    /*** Package‑private addDefault for wildcards – ensure putIfAbsent semantics ***/
    @Test
    public void testAddWildcardPutIfAbsent() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());

        source.addDefault("wild.*.key", "firstWildcard");
        assertEquals("firstWildcard", source.getValue("wild.*.key"));

        // Attempt to add the same wildcard again with a different value
        source.addDefault("wild.*.key", "secondWildcard");
        assertEquals("firstWildcard", source.getValue("wild.*.key"));
    }

    /*** Verify that getPropertyNames does NOT include wildcard entries ***/
    @Test
    public void testGetPropertyNamesExcludesWildcards() {
        Map<String, String> map = new HashMap<>();
        map.put("regular.prop", "val1");
        map.put("wild.*.prop", "valWildcard");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(map);

        Set<String> names = source.getPropertyNames();
        assertTrue(names.contains("regular.prop"));
        assertFalse(names.contains("wild.*.prop"));
        assertEquals(1, names.size());
    }

    /*** Verify that the internal maps are truly independent (defensive copy) ***/
    @Test
    public void testDefensiveCopyIsolation() {
        Map<String, String> mutable = new HashMap<>();
        mutable.put("a", "1");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(mutable);

        // Change the original map after construction
        mutable.put("b", "2");
        mutable.put("a", "changed");

        // Source must still see the original values only
        assertEquals("1", source.getValue("a"));
        assertNull(source.getValue("b"));
    }
}
