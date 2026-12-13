package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SysPropConfigSourceTest {

    private static final String TEST_KEY = "sysprop.test.key";
    private static final String TEST_VALUE = "testValue";

    private static final String ORDINAL_KEY = "config_ordinal";
    private static final String CUSTOM_ORDINAL = "1234";

    private String originalValue;
    private String originalOrdinal;

    @Before
    public void setUp() {
        // Preserve any existing values so that we can restore them after the test
        originalValue = System.getProperty(TEST_KEY);
        originalOrdinal = System.getProperty(ORDINAL_KEY);
        // Ensure a clean state for the properties we will manipulate
        System.clearProperty(TEST_KEY);
        System.clearProperty(ORDINAL_KEY);
    }

    @After
    public void tearDown() {
        // Restore original values (if any) to avoid side‑effects on other tests
        if (originalValue != null) {
            System.setProperty(TEST_KEY, originalValue);
        } else {
            System.clearProperty(TEST_KEY);
        }

        if (originalOrdinal != null) {
            System.setProperty(ORDINAL_KEY, originalOrdinal);
        } else {
            System.clearProperty(ORDINAL_KEY);
        }
    }

    /**
     * Verify that the constructor picks up the default ordinal when no
     * {@code config_ordinal} property is defined.
     */
    @Test
    public void testDefaultOrdinal() {
        // No {@code config_ordinal} set – the source should use the default (400)
        SysPropConfigSource source = new SysPropConfigSource();
        assertEquals("Default ordinal should be 400", 400, source.getOrdinal());
    }

    /**
     * Verify that a defined {@code config_ordinal} property overrides the default.
     */
    @Test
    public void testCustomOrdinal() {
        System.setProperty(ORDINAL_KEY, CUSTOM_ORDINAL);
        SysPropConfigSource source = new SysPropConfigSource();
        assertEquals("Custom ordinal should be read from system properties",
                Integer.parseInt(CUSTOM_ORDINAL), source.getOrdinal());
    }

    /**
     * Ensure that {@code getValue} returns the exact value stored in the
     * system properties and that it returns {@code null} for an unknown key.
     */
    @Test
    public void testGetValue() {
        System.setProperty(TEST_KEY, TEST_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();

        // Existing key
        assertEquals("The value returned by getValue must match the system property",
                TEST_VALUE, source.getValue(TEST_KEY));

        // Non‑existing key
        assertNull("getValue should return null for unknown keys", source.getValue("non.existing.key"));
    }

    /**
     * {@code getProperties} must return a snapshot of the current system
     * properties as an unmodifiable map.
     */
    @Test
    public void testGetPropertiesUnmodifiable() {
        System.setProperty(TEST_KEY, TEST_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();

        Map<String, String> props = source.getProperties();

        // The map must contain the property we just set
        assertTrue("Returned properties must contain the test key", props.containsKey(TEST_KEY));
        assertEquals("Returned properties must contain the correct value", TEST_VALUE, props.get(TEST_KEY));

        // The map must be unmodifiable
        try {
            props.put("some.other.key", "value");
            fail("Map returned by getProperties() should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    /**
     * {@code getPropertyNames} must return the same set as the keySet of
     * {@code getProperties()}.
     */
    @Test
    public void testGetPropertyNames() {
        System.setProperty(TEST_KEY, TEST_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();

        Set<String> names = source.getPropertyNames();
        Map<String, String> props = source.getProperties();

        assertEquals("Property names set must be equal to the key set of the properties map",
                props.keySet(), names);
        assertTrue("Property names must contain the test key", names.contains(TEST_KEY));
    }

    /**
     * Verify that changes to system properties after a source instance has been
     * created are reflected in subsequent calls to {@code getProperties()}.
     */
    @Test
    public void testDynamicSystemPropertiesReflection() {
        SysPropConfigSource source = new SysPropConfigSource();

        // Initially the property should not be present
        assertNull("Initially the test property must be absent", source.getValue(TEST_KEY));

        // Add the property after the source has been constructed
        System.setProperty(TEST_KEY, TEST_VALUE);

        // Subsequent calls must see the new value
        assertEquals("After adding, getValue must return the new value", TEST_VALUE, source.getValue(TEST_KEY));

        // The properties map must also contain the newly added entry
        assertTrue("Properties map must contain the newly added key",
                source.getProperties().containsKey(TEST_KEY));
        assertEquals("Properties map must contain the correct value for the new key",
                TEST_VALUE, source.getProperties().get(TEST_KEY));
    }
}
