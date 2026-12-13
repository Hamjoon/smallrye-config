package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Map;
import java.util.Set;
import java.util.Properties;

import static org.junit.Assert.*;

public class SysPropConfigSourceTest {

    private static final String TEST_KEY = "sysprop.test.key";
    private static final String TEST_VALUE = "testValue";

    // The configuration ordinal key used by SysPropConfigSource (defined in ConfigSourceUtil)
    // The actual constant is not visible here, but its documented name is "config_ordinal".
    private static final String CONFIG_ORDINAL_KEY = "config_ordinal";

    private String originalTestValue;
    private String originalOrdinalValue;

    @Before
    public void setUp() {
        // Preserve any existing values so we can restore them after each test
        originalTestValue = System.getProperty(TEST_KEY);
        originalOrdinalValue = System.getProperty(CONFIG_ORDINAL_KEY);
        // Ensure a clean start for the test key
        System.clearProperty(TEST_KEY);
        System.clearProperty(CONFIG_ORDINAL_KEY);
    }

    @After
    public void tearDown() {
        // Restore original values (or clear if they were not set)
        if (originalTestValue != null) {
            System.setProperty(TEST_KEY, originalTestValue);
        } else {
            System.clearProperty(TEST_KEY);
        }

        if (originalOrdinalValue != null) {
            System.setProperty(CONFIG_ORDINAL_KEY, originalOrdinalValue);
        } else {
            System.clearProperty(CONFIG_ORDINAL_KEY);
        }
    }

    /**
     * Verify that the constructor correctly initialises the config source name
     * and ordinal (default 400 when the config_ordinal property is not set).
     */
    @Test
    public void constructorSetsNameAndDefaultOrdinal() {
        SysPropConfigSource source = new SysPropConfigSource();
        assertEquals(SysPropConfigSource.NAME, source.getName());
        // The default ordinal is 400 (SysPropConfigSource.ORDINAL)
        assertEquals(SysPropConfigSource.ORDINAL, source.getOrdinal());
    }

    /**
     * When the system property {@code config_ordinal} is defined, the source should
     * use that value as its ordinal.
     */
    @Test
    public void constructorUsesSystemOrdinalWhenDefined() {
        System.setProperty(CONFIG_ORDINAL_KEY, "500");
        SysPropConfigSource source = new SysPropConfigSource();
        assertEquals(500, source.getOrdinal());
    }

    /**
     * getProperties() must return an unmodifiable map that reflects the current
     * system properties.
     */
    @Test
    public void getPropertiesReturnsUnmodifiableMapContainingSystemProperties() {
        System.setProperty(TEST_KEY, TEST_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();

        Map<String, String> props = source.getProperties();
        assertNotNull(props);
        assertEquals(TEST_VALUE, props.get(TEST_KEY));

        // The map must be unmodifiable
        try {
            props.put("new.key", "value");
            fail("Expected UnsupportedOperationException when modifying the properties map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    /**
     * getPropertyNames() must return a set containing the names of all system
     * properties.
     */
    @Test
    public void getPropertyNamesReturnsAllSystemPropertyNames() {
        System.setProperty(TEST_KEY, TEST_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();

        Set<String> names = source.getPropertyNames();
        assertNotNull(names);
        assertTrue(names.contains(TEST_KEY));
    }

    /**
     * getValue(String) should return the system property value for a normal key.
     */
    @Test
    public void getValueReturnsSystemPropertyForNormalKey() {
        System.setProperty(TEST_KEY, TEST_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();

        String value = source.getValue(TEST_KEY);
        assertEquals(TEST_VALUE, value);
    }

    /**
     * When the property name starts with '%' and the source does not have a
     * profiled name, getValue must return {@code null}.
     */
    @Test
    public void getValueFiltersProfiledNamesWhenNotSupported() {
        SysPropConfigSource source = new SysPropConfigSource();

        // Property name starting with '%' should be filtered out
        String filtered = source.getValue("%profiled.key");
        assertNull(filtered);

        // Normal property names are not filtered
        System.setProperty(TEST_KEY, TEST_VALUE);
        assertEquals(TEST_VALUE, source.getValue(TEST_KEY));
    }

    /**
     * An empty property name should simply delegate to System.getProperty("") which
     * returns {@code null} in a normal JVM.
     */
    @Test
    public void getValueWithEmptyStringReturnsNull() {
        SysPropConfigSource source = new SysPropConfigSource();
        assertNull(source.getValue(""));
    }

    /**
     * Verify that getValue correctly handles a property that does not exist.
     */
    @Test
    public void getValueForMissingPropertyReturnsNull() {
        SysPropConfigSource source = new SysPropConfigSource();
        assertNull(source.getValue("non.existing.property"));
    }

    /**
     * Ensure that changes to system properties after the source has been created
     * are reflected in subsequent calls to getProperties() and getValue().
     */
    @Test
    public void dynamicSystemPropertyChangesAreVisible() {
        SysPropConfigSource source = new SysPropConfigSource();

        // Initially the property is not present
        assertNull(source.getValue(TEST_KEY));

        // Add the property at runtime
        System.setProperty(TEST_KEY, TEST_VALUE);
        assertEquals(TEST_VALUE, source.getValue(TEST_KEY));

        // Verify the map also reflects the change
        Map<String, String> props = source.getProperties();
        assertEquals(TEST_VALUE, props.get(TEST_KEY));
    }
}
