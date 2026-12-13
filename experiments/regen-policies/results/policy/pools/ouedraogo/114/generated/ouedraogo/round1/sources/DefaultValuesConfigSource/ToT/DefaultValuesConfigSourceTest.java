package io.smallrye.config;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefaultValuesConfigSourceTest {

    /**
     * Verify that the constructor correctly populates the internal {@code properties}
     * map and that {@link DefaultValuesConfigSource#getPropertyNames()} returns the
     * expected set of keys (wildcard entries must NOT appear here).
     */
    @Test
    public void testConstructorAndGetPropertyNames() {
        Map<String, String> init = new HashMap<>();
        init.put("simple.key", "value1");
        init.put("another.key", "value2");
        init.put("wild.*", "wildcardValue"); // wildcard – should not be in property names

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(init);

        Set<String> names = source.getPropertyNames();

        // only the non‑wildcard keys should be present
        assertEquals(2, names.size());
        assertTrue(names.contains("simple.key"));
        assertTrue(names.contains("another.key"));
        assertFalse(names.contains("wild.*"));
    }

    /**
     * Verify {@link DefaultValuesConfigSource#getValue(String)} returns the exact
     * property value when present, falls back to the wildcard map when the exact
     * name matches a stored wildcard, and returns {@code null} otherwise.
     */
    @Test
    public void testGetValueExactAndWildcardMatches() {
        Map<String, String> init = new HashMap<>();
        init.put("foo.bar", "exact");
        init.put("foo.*", "wildcard");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(init);

        // exact match – should come from the normal properties map
        assertEquals("exact", source.getValue("foo.bar"));

        // request the literal wildcard name – should be resolved from the wildcards map
        assertEquals("wildcard", source.getValue("foo.*"));

        // a non‑existing key that does NOT equal a stored wildcard must return null
        assertNull(source.getValue("foo.baz"));
    }

    /**
     * Ensure that {@code addDefault} respects {@code putIfAbsent} semantics:
     * a previously stored value is never overwritten, both for normal and
     * wildcard entries.
     */
    @Test
    public void testAddDefaultPutIfAbsentBehaviour() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());

        // first insertion
        source.addDefault("dup.key", "first");
        // attempt to overwrite – should be ignored
        source.addDefault("dup.key", "second");
        assertEquals("first", source.getValue("dup.key"));

        // wildcard first insertion
        source.addDefault("wild.*", "wildFirst");
        // second insertion with same wildcard – should be ignored
        source.addDefault("wild.*", "wildSecond");
        assertEquals("wildFirst", source.getValue("wild.*"));
    }

    /**
     * Verify that {@link DefaultValuesConfigSource#addDefaults(java.util.Map)} correctly
     * iterates over the supplied map and delegates to {@code addDefault} for each
     * entry, handling a mix of normal and wildcard keys.
     */
    @Test
    public void testAddDefaultsMixedEntries() {
        Map<String, String> mixed = new HashMap<>();
        mixed.put("normal.one", "one");
        mixed.put("normal.two", "two");
        mixed.put("wildcard.*", "wild");
        mixed.put("another.*", "anotherWild");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());
        // manually invoke the package‑private method (same package, so accessible)
        source.addDefaults(mixed);

        // normal entries should be present in property names
        Set<String> names = source.getPropertyNames();
        assertThat(names, containsInAnyOrder("normal.one", "normal.two"));

        // values for normal keys
        assertEquals("one", source.getValue("normal.one"));
        assertEquals("two", source.getValue("normal.two"));

        // wildcard values can be retrieved only by the exact wildcard key
        assertEquals("wild", source.getValue("wildcard.*"));
        assertEquals("anotherWild", source.getValue("another.*"));
    }

    /**
     * The constructor does not guard against a {@code null} map; attempting to
     * instantiate with {@code null} must throw a {@link NullPointerException}
     * when the implementation tries to iterate over the entries.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructorNullMapThrowsNPE() {
        new DefaultValuesConfigSource(null);
    }

    /**
     * Edge case: property names containing multiple asterisks are treated as
     * wildcards (the whole string is stored as a key in the wildcard map). The
     * lookup must match the literal string.
     */
    @Test
    public void testMultipleAsterisksInNameAreHandledAsWildcardKey() {
        Map<String, String> init = new HashMap<>();
        init.put("a*b*c", "multiWild");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(init);

        // property names set must be empty because the entry is a wildcard
        assertTrue(source.getPropertyNames().isEmpty());

        // lookup using the exact same string should return the wildcard value
        assertEquals("multiWild", source.getValue("a*b*c"));

        // a different string, even if it matches a pattern, must not return the value
        assertNull(source.getValue("aXbYc"));
    }
}
