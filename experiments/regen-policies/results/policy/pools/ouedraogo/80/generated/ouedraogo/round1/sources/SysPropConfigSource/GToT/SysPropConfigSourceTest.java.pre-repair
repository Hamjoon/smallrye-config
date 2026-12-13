package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SysPropConfigSourceTest {

    private static final String TEST_KEY = "syspropconfigsource.test.key";
    private static final String TEST_VALUE = "testValue";

    private static final String ORDINAL_KEY = "config_ordinal";
    private static final String CUSTOM_ORDINAL = "1234";

    private String originalTestValue;
    private String originalOrdinalValue;

    private SysPropConfigSource source;

    @Before
    public void setUp() {
        // Preserve any existing values so we can restore them later
        originalTestValue = System.getProperty(TEST_KEY);
        originalOrdinalValue = System.getProperty(ORDINAL_KEY);

        // Ensure a clean state for the default‑ordinal tests
        System.clearProperty(ORDINAL_KEY);
        System.setProperty(TEST_KEY, TEST_VALUE);

        source = new SysPropConfigSource();
    }

    @After
    public void tearDown() {
        // Restore original system properties
        if (originalTestValue != null) {
            System.setProperty(TEST_KEY, originalTestValue);
        } else {
            System.clearProperty(TEST_KEY);
        }

        if (originalOrdinalValue != null) {
            System.setProperty(ORDINAL_KEY, originalOrdinalValue);
        } else {
            System.clearProperty(ORDINAL_KEY);
        }
    }

    /* ---------- basic functionality tests ---------- */

    @Test
    public void testGetValue_existingProperty() {
        assertEquals("Should return the value that was set as a system property",
                TEST_VALUE, source.getValue(TEST_KEY));
    }

    @Test
    public void testGetValue_missingProperty() {
        assertNull("Missing property must yield null", source.getValue("non.existing.key"));
    }

    @Test(expected = NullPointerException.class)
    public void testGetValue_nullKey() {
        // System.getProperty(null) throws NPE, which we expect to propagate
        source.getValue(null);
    }

    @Test
    public void testGetValue_emptyKey() {
        // No property with empty name is expected → null
        assertNull("Empty key should return null", source.getValue(""));
    }

    @Test
    public void testGetProperties_containsTestKey() {
        Map<String, String> props = source.getProperties();
        assertTrue("Properties map must contain the test key", props.containsKey(TEST_KEY));
        assertEquals("Value in properties map must match the system property value",
                TEST_VALUE, props.get(TEST_KEY));
    }

    @Test
    public void testGetProperties_isUnmodifiable() {
        Map<String, String> props = source.getProperties();
        try {
            props.put("new.key", "value");
            fail("Map should be unmodifiable and throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetPropertyNames_containsTestKey() {
        Set<String> names = source.getPropertyNames();
        assertTrue("Property names set must contain the test key", names.contains(TEST_KEY));
    }

    @Test
    public void testGetPropertyNames_isUnmodifiable() {
        Set<String> names = source.getPropertyNames();
        try {
            names.add("new.key");
            fail("Set should be unmodifiable and throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    /* ---------- ordinal handling tests (inherited from AbstractConfigSource) ---------- */

    @Test
    public void testDefaultOrdinal_whenNoOrdinalProperty() {
        // The constructor reads the ordinal at creation time; we cleared ORDINAL_KEY in setUp()
        int ordinal = source.getOrdinal(); // method provided by AbstractConfigSource
        assertEquals("When no ordinal system property is present, default should be used",
                400, ordinal);
    }

    @Test
    public void testCustomOrdinal_whenOrdinalPropertySet() {
        // Set a custom ordinal before creating a new source instance
        System.setProperty(ORDINAL_KEY, CUSTOM_ORDINAL);
        SysPropConfigSource customSource = new SysPropConfigSource();

        int ordinal = customSource.getOrdinal();
        assertEquals("Ordinal should be read from system property when present",
                Integer.parseInt(CUSTOM_ORDINAL), ordinal);
    }
}
