package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SysPropConfigSourceTest {

    private static final String TEST_KEY = "syspropconfigsource.test.key";
    private static final String TEST_VALUE = "testValue123";
    private static final String ORDINAL_KEY = "config_ordinal";

    // backup of any system properties we modify during the tests
    private final Map<String, String> originalValues = new HashMap<>();

    private void backupAndClear(String key) {
        String old = System.getProperty(key);
        if (old != null) {
            originalValues.put(key, old);
            System.clearProperty(key);
        }
    }

    private void backupAndSet(String key, String value) {
        String old = System.getProperty(key);
        if (old != null) {
            originalValues.put(key, old);
        }
        System.setProperty(key, value);
    }

    @Before
    public void setUp() {
        // Ensure a clean slate for the properties we will manipulate
        backupAndClear(TEST_KEY);
        backupAndClear(ORDINAL_KEY);
    }

    @After
    public void tearDown() {
        // Restore original values
        for (Map.Entry<String, String> e : originalValues.entrySet()) {
            System.setProperty(e.getKey(), e.getValue());
        }
        // Remove any properties that were added only for the test
        System.clearProperty(TEST_KEY);
        System.clearProperty(ORDINAL_KEY);
        originalValues.clear();
    }

    @Test
    public void testConstructorUsesDefaultOrdinalWhenNoOrdinalProperty() {
        // No "config_ordinal" set – the source should fall back to the default (400)
        SysPropConfigSource source = new SysPropConfigSource();
        assertEquals("SysPropConfigSource", source.getName());
        assertEquals(400, source.getOrdinal());
    }

    @Test
    public void testConstructorUsesSystemPropertyOrdinal() {
        // Set a custom ordinal and verify the source reports it
        backupAndSet(ORDINAL_KEY, "777");
        SysPropConfigSource source = new SysPropConfigSource();
        assertEquals(777, source.getOrdinal());
    }

    @Test
    public void testGetValueReturnsSystemProperty() {
        backupAndSet(TEST_KEY, TEST_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();

        String value = source.getValue(TEST_KEY);
        assertEquals(TEST_VALUE, value);
    }

    @Test
    public void testGetValueReturnsNullWhenPropertyMissing() {
        SysPropConfigSource source = new SysPropConfigSource();
        assertNull("Expected null for a non‑existent property", source.getValue("non.existent.property"));
    }

    @Test
    public void testGetPropertiesReflectsSystemProperties() {
        // Choose a property that is guaranteed to exist in any JVM
        String knownKey = "java.version";
        String expected = System.getProperty(knownKey);

        SysPropConfigSource source = new SysPropConfigSource();
        Map<String, String> props = source.getProperties();

        assertNotNull("Properties map must not be null", props);
        assertTrue("Properties must contain the known key", props.containsKey(knownKey));
        assertEquals("Value of known key must match System.getProperty", expected, props.get(knownKey));
    }

    @Test
    public void testPropertiesMapIsUnmodifiable() {
        SysPropConfigSource source = new SysPropConfigSource();
        Map<String, String> props = source.getProperties();

        try {
            props.put("some.key", "someValue");
            fail("Expected UnsupportedOperationException when modifying the properties map");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }

    @Test
    public void testGetPropertyNamesMatchesKeys() {
        SysPropConfigSource source = new SysPropConfigSource();
        Set<String> names = source.getPropertyNames();
        Map<String, String> props = source.getProperties();

        assertEquals("Property names set must equal the map's key set", props.keySet(), names);
    }

    @Test
    public void testGetPropertiesIsConsistentAcrossCalls() {
        SysPropConfigSource source = new SysPropConfigSource();
        Map<String, String> first = source.getProperties();
        Map<String, String> second = source.getProperties();

        // The returned map should be the same (unmodifiable) instance each time
        assertSame("Subsequent calls to getProperties should return the same map instance", first, second);
        assertEquals(first, second);
    }
}
