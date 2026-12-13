package io.smallrye.config;

// ---------------------------------------------------------------------------
// Imports
// ---------------------------------------------------------------------------
import io.smallrye.config.SysPropConfigSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Map;
import java.util.Set;
import java.util.Properties;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

// ---------------------------------------------------------------------------
// Test class
// ---------------------------------------------------------------------------
public class SysPropConfigSourceTest {

    // -----------------------------------------------------------------------
    // Helpers to preserve the original system properties that we modify
    // -----------------------------------------------------------------------
    private String originalTestProp;
    private String originalOrdinalProp;
    private static final String TEST_KEY = "test.sysprop.key";
    private static final String TEST_VALUE = "testValue";
    private static final String ORDINAL_KEY = "config_ordinal";

    @Before
    public void backupProperties() {
        originalTestProp = System.getProperty(TEST_KEY);
        originalOrdinalProp = System.getProperty(ORDINAL_KEY);
    }

    @After
    public void restoreProperties() {
        // restore the test key
        if (originalTestProp != null) {
            System.setProperty(TEST_KEY, originalTestProp);
        } else {
            System.clearProperty(TEST_KEY);
        }
        // restore the ordinal key
        if (originalOrdinalProp != null) {
            System.setProperty(ORDINAL_KEY, originalOrdinalProp);
        } else {
            System.clearProperty(ORDINAL_KEY);
        }
    }

    // -----------------------------------------------------------------------
    // 1. Constructor – basic behaviour
    // -----------------------------------------------------------------------
    @Test
    public void constructor_shouldSetNameAndDefaultOrdinalWhenNoOrdinalProperty() {
        // Ensure the ordinal system property is not set
        System.clearProperty(ORDINAL_KEY);

        SysPropConfigSource source = new SysPropConfigSource();

        // name is defined by the superclass constructor
        assertEquals("SysPropConfigSource", source.getName());

        // default ordinal defined in the class (400)
        assertEquals(400, source.getOrdinal());
    }

    @Test
    public void constructor_shouldHonorOrdinalSystemProperty() {
        System.setProperty(ORDINAL_KEY, "1234");

        SysPropConfigSource source = new SysPropConfigSource();

        assertEquals(1234, source.getOrdinal());
    }

    // -----------------------------------------------------------------------
    // 2. getProperties – normal and edge cases
    // -----------------------------------------------------------------------
    @Test
    public void getProperties_shouldReturnAllSystemPropertiesAsUnmodifiableMap() {
        // put a known property
        System.setProperty(TEST_KEY, TEST_VALUE);

        SysPropConfigSource source = new SysPropConfigSource();
        Map<String, String> props = source.getProperties();

        // the map must contain our test entry
        assertThat(props, hasEntry(TEST_KEY, TEST_VALUE));

        // the map must be unmodifiable
        try {
            props.put("newKey", "newValue");
            fail("Expected UnsupportedOperationException when modifying the properties map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void getProperties_shouldReflectChangesInSystemPropertiesAfterCreation() {
        // start without the test property
        System.clearProperty(TEST_KEY);

        SysPropConfigSource source = new SysPropConfigSource();

        // initially the map must not contain the key
        assertFalse(source.getProperties().containsKey(TEST_KEY));

        // now add the property
        System.setProperty(TEST_KEY, TEST_VALUE);

        // a subsequent call must see the new value
        assertThat(source.getProperties(), hasEntry(TEST_KEY, TEST_VALUE));
    }

    // -----------------------------------------------------------------------
    // 3. getPropertyNames – normal and edge cases
    // -----------------------------------------------------------------------
    @Test
    public void getPropertyNames_shouldReturnKeySetConsistentWithProperties() {
        System.setProperty(TEST_KEY, TEST_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();

        Set<String> names = source.getPropertyNames();
        Map<String, String> props = source.getProperties();

        assertEquals(props.keySet(), names);
        assertThat(names, hasItem(TEST_KEY));
    }

    // -----------------------------------------------------------------------
    // 4. getValue – normal, missing, and special‑character cases
    // -----------------------------------------------------------------------
    @Test
    public void getValue_shouldReturnCorrectValueForExistingProperty() {
        System.setProperty(TEST_KEY, TEST_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();

        String value = source.getValue(TEST_KEY);
        assertEquals(TEST_VALUE, value);
    }

    @Test
    public void getValue_shouldReturnNullWhenPropertyIsNotPresent() {
        System.clearProperty(TEST_KEY);
        SysPropConfigSource source = new SysPropConfigSource();

        assertNull(source.getValue(TEST_KEY));
    }

    @Test
    public void getValue_shouldHandleEmptyStringAndSpecialCharacters() {
        String specialKey = "spécial.key-!@#$%^&*()_+";
        String specialValue = "";
        System.setProperty(specialKey, specialValue);
        SysPropConfigSource source = new SysPropConfigSource();

        String retrieved = source.getValue(specialKey);
        assertEquals(specialValue, retrieved);
    }

    // -----------------------------------------------------------------------
    // 5. Integration of ordinal handling with getValue / getProperties
    // -----------------------------------------------------------------------
    @Test
    public void ordinalPropertyShouldBeVisibleThroughGetValueAndGetProperties() {
        System.setProperty(ORDINAL_KEY, "777");
        SysPropConfigSource source = new SysPropConfigSource();

        // ordinal is also exposed as a regular property
        assertEquals("777", source.getValue(ORDINAL_KEY));
        assertThat(source.getProperties(), hasEntry(ORDINAL_KEY, "777"));
        assertEquals(777, source.getOrdinal());
    }
}
