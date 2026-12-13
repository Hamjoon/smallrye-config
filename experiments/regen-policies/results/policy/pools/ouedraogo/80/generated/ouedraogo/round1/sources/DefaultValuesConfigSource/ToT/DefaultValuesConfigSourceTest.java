package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Comprehensive JUnit‑4 test suite for {@link DefaultValuesConfigSource}.
 *
 * <p>Each test method focuses on a single public or package‑private behaviour
 * (as would be produced by three independent experts each proposing one test
 * case per method).  The suite covers typical usage, edge cases and the
 * interaction between the {@code properties} and {@code wildcards} maps.</p>
 */
public class DefaultValuesConfigSourceTest {

    /**
     * Verify that the constructor correctly stores the supplied defaults,
     * that {@code getPropertyNames()} reflects the stored keys and that the
     * source can be instantiated with a custom name/ordinal without throwing.
     */
    @Test
    public void testConstructorAndGetPropertyNames() {
        Map<String, String> initial = new HashMap<>();
        initial.put("app.name", "smallrye");
        initial.put("app.version", "1.0");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(initial, "MySource", 100);

        // The property names set should contain exactly the supplied keys
        Set<String> names = source.getPropertyNames();
        assertEquals(2, names.size());
        assertTrue(names.containsAll(initial.keySet()));
    }

    /**
     * Adding a non‑wildcard default should populate the {@code properties} map.
     * Subsequent addition of the same key must NOT replace the original value
     * (because {@code putIfAbsent} is used).
     */
    @Test
    public void testAddDefaultNonWildcard() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());

        // First insertion
        source.addDefault("db.url", "jdbc:h2:mem:test");
        assertEquals("jdbc:h2:mem:test", source.getValue("db.url"));

        // Attempt to override – should be ignored
        source.addDefault("db.url", "jdbc:postgresql://localhost");
        assertEquals("jdbc:h2:mem:test", source.getValue("db.url"));
    }

    /**
     * Adding a wildcard default should store the entry in the {@code wildcards}
     * map.  Retrieval uses {@link PropertyName} equality, so the test checks that
     * a matching property name resolves via the wildcard entry.
     */
    @Test
    public void testAddDefaultWildcardAndGetValue() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());

        // Store a wildcard default
        source.addDefault("service.*.timeout", "30s");

        // Direct match should return the wildcard value
        assertEquals("30s", source.getValue("service.http.timeout"));
        assertEquals("30s", source.getValue("service.ftp.timeout"));

        // A non‑matching name should return null
        assertNull(source.getValue("service.timeout"));
    }

    /**
     * {@code getValue} should first look into the exact properties map and only
     * fall back to the wildcard map when no exact entry exists.
     */
    @Test
    public void testGetValueExactOverridesWildcard() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("cache.size", "256");
        defaults.put("cache.*.size", "128"); // wildcard entry

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(defaults);

        // Exact key takes precedence over wildcard
        assertEquals("256", source.getValue("cache.size"));

        // Wildcard is used for other matching keys
        assertEquals("128", source.getValue("cache.redis.size"));
    }

    /**
     * Edge case: a default with a {@code null} value should be stored and
     * retrieved as {@code null}.  Also verify that an empty initial map does
     * not cause any failures.
     */
    @Test
    public void testNullAndEmptyDefaults() {
        Map<String, String> empty = Collections.emptyMap();
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(empty);

        // Adding a null value
        source.addDefault("feature.enabled", null);
        assertNull(source.getValue("feature.enabled"));

        // Ensure property name set reflects the null‑valued entry
        assertThat(source.getPropertyNames(), hasItem("feature.enabled"));
    }

    /**
     * The package‑private {@code addDefaults} method should iterate over the
     * supplied map and delegate to {@code addDefault}.  This test confirms that
     * a bulk addition behaves identically to multiple individual calls.
     */
    @Test
    public void testAddDefaultsBulkInsertion() {
        Map<String, String> bulk = new HashMap<>();
        bulk.put("a", "1");
        bulk.put("b", "2");
        bulk.put("c.*", "wild");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());
        source.addDefaults(bulk);

        // Verify each entry
        assertEquals("1", source.getValue("a"));
        assertEquals("2", source.getValue("b"));
        assertEquals("wild", source.getValue("c.x"));
        assertNull(source.getValue("c")); // not matched by wildcard
    }
}
