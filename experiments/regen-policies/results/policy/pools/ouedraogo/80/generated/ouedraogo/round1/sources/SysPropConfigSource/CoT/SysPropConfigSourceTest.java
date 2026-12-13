package io.smallrye.config;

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

    private String originalTestValue;
    private String originalOrdinalValue;

    @Before
    public void setUp() {
        // Preserve any existing values so we can restore them later
        originalTestValue = System.getProperty(TEST_KEY);
        originalOrdinalValue = System.getProperty(ORDINAL_KEY);
        // Ensure a clean state for each test
        System.clearProperty(TEST_KEY);
        System.clearProperty(ORDINAL_KEY);
    }

    @After
    public void tearDown() {
        // Restore original values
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

    /**
     * Verify that the constructor correctly sets the name and that the ordinal
     * defaults to {@code 400} when no {@code config_ordinal} property is present.
     */
    @Test
    public void testConstructorNameAndDefaultOrdinal() {
        SysPropConfigSource source = new SysPropConfigSource();
        assertEquals("SysPropConfigSource", source.getName());

        // The default ordinal defined in the class is 400.
        // When no explicit config_ordinal property is set, the source should use this default.
        assertEquals(400, source.getOrdinal());
    }

    /**
     * Verify that an explicit {@code config_ordinal} system property influences the
     * ordinal returned by the config source.
     */
    @Test
    public void testConstructorWithExplicitOrdinal() {
        System.setProperty(ORDINAL_KEY, "123");
        SysPropConfigSource source = new SysPropConfigSource();
        assertEquals(123, source.getOrdinal());
    }

    /**
     * Ensure that {@link SysPropConfigSource#getProperties()} returns a map that
     * contains a property that was set on {@code System}.
     */
    @Test
    public void testGetPropertiesContainsSetProperty() {
        System.setProperty(TEST_KEY, TEST_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();

        Map<String, String> props = source.getProperties();
        assertNotNull(props);
        assertEquals(TEST_VALUE, props.get(TEST_KEY));
    }

    /**
     * The map returned by {@code getProperties()} must be unmodifiable.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetPropertiesIsUnmodifiable() {
        System.setProperty(TEST_KEY, TEST_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();

        Map<String, String> props = source.getProperties();
        // This should throw UnsupportedOperationException because the map is wrapped
        // with Collections.unmodifiableMap.
        props.put("some.other.key", "value");
    }

    /**
     * Verify that {@link SysPropConfigSource#getPropertyNames()} returns the
     * same keys as the map returned by {@code getProperties()}.
     */
    @Test
    public void testGetPropertyNamesMatchesKeys() {
        System.setProperty(TEST_KEY, TEST_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();

        Set<String> names = source.getPropertyNames();
        assertNotNull(names);
        assertTrue(names.contains(TEST_KEY));
    }

    /**
     * {@link SysPropConfigSource#getValue(String)} should return the system
     * property value for an existing key.
     */
    @Test
    public void testGetValueExistingKey() {
        System.setProperty(TEST_KEY, TEST_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();

        String value = source.getValue(TEST_KEY);
        assertEquals(TEST_VALUE, value);
    }

    /**
     * When the requested key does not exist, {@code getValue} must return {@code null}.
     */
    @Test
    public void testGetValueMissingKey() {
        SysPropConfigSource source = new SysPropConfigSource();

        assertNull(source.getValue("non.existent.key"));
    }

    /**
     * Passing {@code null} as the key to {@code getValue} should propagate the
     * {@link NullPointerException} thrown by {@code System.getProperty(null)}.
     */
    @Test(expected = NullPointerException.class)
    public void testGetValueNullKeyThrowsNPE() {
        SysPropConfigSource source = new SysPropConfigSource();
        source.getValue(null);
    }

    /**
     * Verify that changes to system properties after a source instance has been
     * created are reflected in subsequent calls to {@code getProperties()} and
     * {@code getValue()}.
     */
    @Test
    public void testDynamicUpdateAfterCreation() {
        SysPropConfigSource source = new SysPropConfigSource();

        // Property does not exist yet
        assertNull(source.getValue(TEST_KEY));

        // Add the property after the source has been instantiated
        System.setProperty(TEST_KEY, TEST_VALUE);

        // The source should see the new value
        assertEquals(TEST_VALUE, source.getValue(TEST_KEY));

        Map<String, String> props = source.getProperties();
        assertEquals(TEST_VALUE, props.get(TEST_KEY));
    }
}
