package io.smallrye.config;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultValuesConfigSourceTest {

    /* --------------------------------------------------------------------- */
    /* 1. Constructor tests                                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructorWithOnlyMap_setsDefaultNameAndOrdinal() {
        Map<String, String> map = Collections.singletonMap("foo", "bar");
        DefaultValuesConfigSource src = new DefaultValuesConfigSource(map);
        assertEquals("DefaultValuesConfigSource", src.getName());
        assertEquals(Integer.MIN_VALUE, src.getOrdinal());
    }

    @Test
    public void constructorWithAllArgs_keepsProvidedNameAndOrdinal() {
        Map<String, String> map = Collections.emptyMap();
        DefaultValuesConfigSource src = new DefaultValuesConfigSource(map, "mySource", 123);
        assertEquals("mySource", src.getName());
        assertEquals(123, src.getOrdinal());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_nullMap_throwsNPE() {
        new DefaultValuesConfigSource(null);
    }

    /* --------------------------------------------------------------------- */
    /* 2. getPropertyNames()                                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void getPropertyNames_returnsOnlyExactNames() {
        Map<String, String> map = new HashMap<>();
        map.put("a.b", "v1");
        map.put("c.*", "wild");
        DefaultValuesConfigSource src = new DefaultValuesConfigSource(map);
        Set<String> names = src.getPropertyNames();
        assertTrue(names.contains("a.b"));
        assertFalse(names.contains("c.*")); // wildcard entries must be excluded
    }

    @Test
    public void getPropertyNames_emptyMap_returnsEmptySet() {
        DefaultValuesConfigSource src = new DefaultValuesConfigSource(Collections.emptyMap());
        assertTrue(src.getPropertyNames().isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /* 3. getValue()                                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void getValue_returnsExactValue_whenPresent() {
        Map<String, String> map = Collections.singletonMap("my.prop", "value");
        DefaultValuesConfigSource src = new DefaultValuesConfigSource(map);
        assertEquals("value", src.getValue("my.prop"));
    }

    @Test
    public void getValue_returnsWildcardValue_whenExactMissing() {
        Map<String, String> map = Collections.singletonMap("my.*", "wildValue");
        DefaultValuesConfigSource src = new DefaultValuesConfigSource(map);
        // The lookup must use the **literal** key that contains the '*'
        assertEquals("wildValue", src.getValue("my.*"));
        // Any other key (even one that would match the pattern) returns null
        assertNull(src.getValue("my.other"));
    }

    @Test
    public void getValue_nullName_throwsNPE() {
        DefaultValuesConfigSource src = new DefaultValuesConfigSource(Collections.emptyMap());
        try {
            src.getValue(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
            // expected
        }
    }

    @Test
    public void wildcardDoesNotActAsPattern() {
        Map<String, String> map = Collections.singletonMap("prefix.*", "wild");
        DefaultValuesConfigSource src = new DefaultValuesConfigSource(map);
        // Lookup with a name that would match the pattern should return null
        assertNull(src.getValue("prefix.suffix"));
    }

    /* --------------------------------------------------------------------- */
    /* 4. addDefault / duplicate handling (package‑private methods)          */
    /* --------------------------------------------------------------------- */

    @Test
    public void duplicateExactNames_firstValueWins() {
        Map<String, String> map = new HashMap<>();
        map.put("dup", "first");
        map.put("dup", "second"); // later entry in the map – will be ignored by putIfAbsent
        DefaultValuesConfigSource src = new DefaultValuesConfigSource(map);
        // Attempt to add another default with the same exact name
        src.addDefault("dup", "third");
        assertEquals("first", src.getValue("dup"));
    }

    @Test
    public void duplicateWildcardNames_firstValueWins() {
        Map<String, String> map = new HashMap<>();
        map.put("wild.*", "first");
        map.put("wild.*", "second"); // same wildcard key, later value ignored
        DefaultValuesConfigSource src = new DefaultValuesConfigSource(map);
        // Add another wildcard with the same pattern
        src.addDefault("wild.*", "third");
        assertEquals("first", src.getValue("wild.*"));
    }

    /* --------------------------------------------------------------------- */
    /* 5. Miscellaneous edge cases                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void emptyMap_behaviourIsNeutral() {
        DefaultValuesConfigSource src = new DefaultValuesConfigSource(Collections.emptyMap());
        assertTrue(src.getPropertyNames().isEmpty());
        assertNull(src.getValue("anything"));
    }
}
