package io.smallrye.config;

// ---------- Imports ----------
import io.smallrye.config.DefaultValuesConfigSource;
import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

// ---------- Test Class ----------
public class DefaultValuesConfigSourceTest {

    // -----------------------------------------------------------------
    // 1. Public API extraction (for documentation / sanity‑check purpose)
    // -----------------------------------------------------------------
    //   public DefaultValuesConfigSource(Map<String,String> properties)
    //   public DefaultValuesConfigSource(Map<String,String> properties,
    //                                   String name,
    //                                   int ordinal)
    //   public Set<String> getPropertyNames()
    //   public String getValue(String propertyName)
    // -----------------------------------------------------------------

    // -----------------------------------------------------------------
    // Helper to create a source with given entries (normal & wildcard)
    // -----------------------------------------------------------------
    private DefaultValuesConfigSource createSource(Map<String, String> entries) {
        return new DefaultValuesConfigSource(entries);
    }

    // -----------------------------------------------------------------
    // Test 1 – Constructor with only properties map (basic usage)
    // -----------------------------------------------------------------
    @Test
    public void testConstructorSingleArgCreatesSourceWithDefaults() {
        Map<String, String> init = new HashMap<>();
        init.put("app.name", "demo");
        init.put("app.port", "8080");

        DefaultValuesConfigSource src = new DefaultValuesConfigSource(init);

        // verify that the values are stored and retrievable
        assertEquals("demo", src.getValue("app.name"));
        assertEquals("8080", src.getValue("app.port"));
        // property names set reflects the keys we added (no wildcards)
        assertTrue(src.getPropertyNames().containsAll(Arrays.asList("app.name", "app.port")));
        assertEquals(2, src.getPropertyNames().size());
    }

    // -----------------------------------------------------------------
    // Test 2 – Constructor with name & ordinal (delegates to super)
    // -----------------------------------------------------------------
    @Test
    public void testConstructorWithNameAndOrdinalDoesNotThrow() {
        Map<String, String> init = Collections.singletonMap("foo", "bar");
        // name and ordinal are just passed to AbstractConfigSource; we only check no exception
        DefaultValuesConfigSource src = new DefaultValuesConfigSource(init, "MySource", 123);
        assertEquals("bar", src.getValue("foo"));
    }

    // -----------------------------------------------------------------
    // Test 3 – getValue for exact (non‑wildcard) property
    // -----------------------------------------------------------------
    @Test
    public void testGetValueExactMatch() {
        Map<String, String> init = Collections.singletonMap("db.url", "jdbc:h2:mem:test");
        DefaultValuesConfigSource src = createSource(init);
        assertEquals("jdbc:h2:mem:test", src.getValue("db.url"));
    }

    // -----------------------------------------------------------------
    // Test 4 – getValue returns null when property is unknown and no wildcard matches
    // -----------------------------------------------------------------
    @Test
    public void testGetValueUnknownReturnsNull() {
        DefaultValuesConfigSource src = createSource(Collections.emptyMap());
        assertNull(src.getValue("non.existing"));
    }

    // -----------------------------------------------------------------
    // Test 5 – Wildcard handling (the class stores wildcard entries but looks them up
    //           with an *exact* PropertyName instance – therefore only a literal match works)
    // -----------------------------------------------------------------
    @Test
    public void testWildcardEntryIsReturnedOnlyWhenExactKeyMatches() {
        Map<String, String> init = new HashMap<>();
        init.put("service.*.url", "http://default");
        init.put("service.prod.url", "http://prod");
        DefaultValuesConfigSource src = createSource(init);

        // exact match on the wildcard pattern itself returns the wildcard value
        assertEquals("http://default", src.getValue("service.*.url"));

        // a concrete name that would normally match the pattern does NOT get wildcard value
        assertEquals("http://prod", src.getValue("service.prod.url"));
        assertNull(src.getValue("service.dev.url")); // no entry, wildcard not applied
    }

    // -----------------------------------------------------------------
    // Test 6 – Duplicate keys: first one wins because putIfAbsent is used
    // -----------------------------------------------------------------
    @Test
    public void testDuplicateKeysFirstValueWins() {
        Map<String, String> init = new LinkedHashMap<>(); // preserve insertion order
        init.put("key", "first");
        init.put("key", "second"); // same key, later entry should be ignored by putIfAbsent
        DefaultValuesConfigSource src = createSource(init);
        assertEquals("first", src.getValue("key"));
    }

    // -----------------------------------------------------------------
    // Test 7 – Duplicate wildcard keys: first value wins as well
    // -----------------------------------------------------------------
    @Test
    public void testDuplicateWildcardKeysFirstValueWins() {
        Map<String, String> init = new LinkedHashMap<>();
        init.put("log.*.level", "INFO");
        init.put("log.*.level", "DEBUG"); // duplicate wildcard entry
        DefaultValuesConfigSource src = createSource(init);
        // only the first stored value should be returned when the exact wildcard key is queried
        assertEquals("INFO", src.getValue("log.*.level"));
    }

    // -----------------------------------------------------------------
    // Test 8 – getPropertyNames does NOT expose wildcard entries
    // -----------------------------------------------------------------
    @Test
    public void testGetPropertyNamesExcludesWildcards() {
        Map<String, String> init = new HashMap<>();
        init.put("regular.prop", "value");
        init.put("wild.*.prop", "wildValue");
        DefaultValuesConfigSource src = createSource(init);

        Set<String> names = src.getPropertyNames();
        assertTrue(names.contains("regular.prop"));
        assertFalse(names.contains("wild.*.prop")); // wildcard keys are stored separately
    }

    // -----------------------------------------------------------------
    // Test 9 – Constructor throws NPE when null map is supplied (addDefaults iterates)
    // -----------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testConstructorNullMapThrowsNPE() {
        new DefaultValuesConfigSource(null);
    }

    // -----------------------------------------------------------------
    // Test 10 – Empty map yields empty property name set and null for any query
    // -----------------------------------------------------------------
    @Test
    public void testEmptyMapBehaviour() {
        DefaultValuesConfigSource src = createSource(Collections.emptyMap());
        assertTrue(src.getPropertyNames().isEmpty());
        assertNull(src.getValue("any"));
    }

    // -----------------------------------------------------------------
    // Test 11 – Property names set reflects live view (modifying source after creation)
    // -----------------------------------------------------------------
    @Test
    public void testPropertyNamesReflectsUnderlyingMapChanges() {
        Map<String, String> init = new HashMap<>();
        init.put("a", "1");
        DefaultValuesConfigSource src = createSource(init);
        Set<String> names = src.getPropertyNames();

        // modify the underlying map via the source's internal map (not directly accessible)
        // Since the internal map is a copy, external changes should NOT affect it.
        init.put("b", "2"); // this should NOT appear in src
        assertFalse(names.contains("b"));
        assertEquals(1, names.size());
    }

    // -----------------------------------------------------------------
    // Test 12 – Verify that getValue prefers exact property over wildcard when both exist
    // -----------------------------------------------------------------
    @Test
    public void testExactPropertyOverridesWildcardWhenBothPresent() {
        Map<String, String> init = new HashMap<>();
        init.put("config.*.value", "wild");
        init.put("config.specific.value", "exact");
        DefaultValuesConfigSource src = createSource(init);

        // exact key should be returned, not the wildcard entry
        assertEquals("exact", src.getValue("config.specific.value"));
    }
}
