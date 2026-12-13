package io.smallrye.config;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SysPropConfigSourceTest {

    private static final String TEST_KEY = "sysprop.test.key";
    private static final String TEST_VALUE = "testValue";
    private static final String ORDINAL_KEY = "config_ordinal";

    private String originalTestValue;
    private String originalOrdinalValue;

    @Before
    public void setUp() {
        // Preserve any existing values so the test suite does not pollute the JVM state
        originalTestValue = System.getProperty(TEST_KEY);
        originalOrdinalValue = System.getProperty(ORDINAL_KEY);

        System.setProperty(TEST_KEY, TEST_VALUE);
        System.clearProperty(ORDINAL_KEY);
    }

    @After
    public void tearDown() {
        // Restore the original values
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
     * Verify that the constructor sets the expected source name and falls back to the default ordinal
     * when no {@code config_ordinal} system property is defined.
     */
    @Test
    public void constructorSetsNameAndDefaultOrdinal() {
        SysPropConfigSource source = new SysPropConfigSource();

        assertEquals("SysPropConfigSource", source.getName());

        // The default ordinal is defined as a constant in the class (400)
        assertEquals(400, source.getOrdinal());
    }

    /**
     * When a {@code config_ordinal} system property is present, the source must use its integer value.
     */
    @Test
    public void ordinalRespectsConfigOrdinalProperty() {
        System.setProperty(ORDINAL_KEY, "1234");

        SysPropConfigSource source = new SysPropConfigSource();

        assertEquals(1234, source.getOrdinal());
    }

    /**
     * {@link SysPropConfigSource#getProperties()} must return a map that reflects the current
     * JVM system properties and must be immutable.
     */
    @Test
    public void getPropertiesReturnsUnmodifiableMapContainingSystemProperties() {
        SysPropConfigSource source = new SysPropConfigSource();

        Map<String, String> props = source.getProperties();

        // The map should contain the property we set in @Before
        assertThat(props, hasEntry(TEST_KEY, TEST_VALUE));

        // The map must be unmodifiable – any attempt to modify it should throw
        try {
            props.put("new.key", "value");
            fail("Expected UnsupportedOperationException when modifying the properties map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    /**
     * The set returned by {@link SysPropConfigSource#getPropertyNames()} must be the key set of the
     * properties map.
     */
    @Test
    public void getPropertyNamesReflectsKeys() {
        SysPropConfigSource source = new SysPropConfigSource();

        Set<String> names = source.getPropertyNames();

        assertTrue("Property names must contain the test key", names.contains(TEST_KEY));
    }

    /**
     * {@link SysPropConfigSource#getValue(String)} must return the corresponding system property
     * value, or {@code null} when the key does not exist.
     */
    @Test
    public void getValueReturnsSystemPropertyOrNull() {
        SysPropConfigSource source = new SysPropConfigSource();

        assertEquals("Should return the value we set for the test key", TEST_VALUE, source.getValue(TEST_KEY));
        assertNull("Non‑existent keys must return null", source.getValue("non.existing.key"));
    }

    /**
     * Edge‑case handling: empty strings and Unicode characters must be returned unchanged.
     */
    @Test
    public void getValueHandlesEmptyAndSpecialCharacters() {
        System.setProperty("empty.key", "");
        System.setProperty("special.key", "spécial-ß");

        SysPropConfigSource source = new SysPropConfigSource();

        assertEquals("Empty string property should be returned as empty", "", source.getValue("empty.key"));
        assertEquals("Unicode characters must be preserved", "spécial-ß", source.getValue("special.key"));
    }
}
