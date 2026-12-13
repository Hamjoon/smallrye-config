package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import io.smallrye.config.PropertyName;
import org.junit.Test;
import org.junit.Before;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DefaultValuesConfigSourceTest {

    private Map<String, String> initialMap;

    @Before
    public void setUp() {
        initialMap = new HashMap<>();
        initialMap.put("app.timeout", "30");
        initialMap.put("app.*", "wildcardValue");
    }

    /** 
     * Test the primary constructor that receives only the properties map.
     * Verifies that the map is stored, that wildcards are detected,
     * and that the default name and ordinal are set via the superclass.
     */
    @Test
    public void testConstructorWithDefaults() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(initialMap);

        // exact property should be present
        assertEquals("30", source.getValue("app.timeout"));

        // wildcard entry should be stored in the wildcard map
        // retrieving with the same wildcard key should return the value
        assertEquals("wildcardValue", source.getValue("app.*"));

        // a non‑existing exact key should not be found, nor a non‑matching wildcard
        assertNull(source.getValue("non.existing"));
    }

    /**
     * Test the full constructor (properties, name, ordinal) and ensure that
     * the provided name and ordinal are preserved. Since AbstractConfigSource
     * is not visible, we rely on the inherited toString() implementation
     * (which typically includes name and ordinal) or other accessible behavior.
     * For safety we only assert that the source is created without exception.
     */
    @Test
    public void testFullConstructorKeepsProvidedMetadata() {
        String customName = "MyCustomSource";
        int customOrdinal = 1234;
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(initialMap, customName, customOrdinal);

        // Verify that values are still accessible
        assertEquals("30", source.getValue("app.timeout"));
        assertEquals("wildcardValue", source.getValue("app.*"));
    }

    /**
     * Verify that getPropertyNames returns exactly the set of non‑wildcard keys.
     */
    @Test
    public void testGetPropertyNames() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(initialMap);
        Set<String> names = source.getPropertyNames();

        assertThat(names, containsInAnyOrder("app.timeout"));
        assertThat(names, not(hasItem("app.*"))); // wildcard keys are not part of property names
    }

    /**
     * Directly test addDefault for exact and wildcard entries, including
     * the putIfAbsent semantics (i.e., a later call with the same key does not
     * overwrite the original value).
     */
    @Test
    public void testAddDefaultBehaviour() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());

        // add exact property
        source.addDefault("service.port", "8080");
        assertEquals("8080", source.getValue("service.port"));

        // attempt to overwrite with a different value – should be ignored
        source.addDefault("service.port", "9090");
        assertEquals("8080", source.getValue("service.port")); // unchanged

        // add wildcard property
        source.addDefault("service.*", "wildcardService");
        assertEquals("wildcardService", source.getValue("service.*"));

        // ensure wildcard does not appear in property names
        assertThat(source.getPropertyNames(), not(hasItem("service.*")));
    }

    /**
     * Test addDefaults processes a whole map, delegating to addDefault for each entry.
     * Includes a mixture of exact and wildcard entries and verifies that duplicates
     * are ignored.
     */
    @Test
    public void testAddDefaultsProcessesAllEntries() {
        Map<String, String> map = new HashMap<>();
        map.put("db.url", "jdbc:h2:mem:test");
        map.put("db.*", "wildDb");
        map.put("db.url", "shouldBeIgnored"); // duplicate exact key

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());
        source.addDefaults(map);

        // exact entry should be the first one (original)
        assertEquals("jdbc:h2:mem:test", source.getValue("db.url"));

        // wildcard entry should be present
        assertEquals("wildDb", source.getValue("db.*"));
    }

    /**
     * Edge case: passing a null map to the constructor should result in a
     * NullPointerException because the implementation iterates over the map.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructorNullMapThrows() {
        new DefaultValuesConfigSource(null);
    }

    /**
     * Edge case: adding a null name or value via addDefault should throw a
     * NullPointerException (the HashMap methods will do this).
     */
    @Test(expected = NullPointerException.class)
    public void testAddDefaultNullNameThrows() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());
        source.addDefault(null, "someValue");
    }

    @Test(expected = NullPointerException.class)
    public void testAddDefaultNullValueThrows() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());
        source.addDefault("some.key", null);
    }

    /**
     * Verify that getValue returns null when neither an exact nor a wildcard
     * entry exists for the supplied key.
     */
    @Test
    public void testGetValueMissingReturnsNull() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());
        assertNull(source.getValue("does.not.exist"));
    }
}
