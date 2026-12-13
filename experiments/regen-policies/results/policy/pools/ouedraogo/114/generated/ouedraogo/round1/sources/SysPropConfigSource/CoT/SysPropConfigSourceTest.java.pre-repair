package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SysPropConfigSourceTest {

    private static final String TEST_KEY = "sysprop.test.key";
    private static final String TEST_VALUE = "testValue";
    private static final String ORDINAL_KEY = "config_ordinal";

    private String originalTestValue;
    private String originalOrdinalValue;

    @Before
    public void setUp() {
        // Preserve any existing values so we can restore them later
        originalTestValue = System.getProperty(TEST_KEY);
        originalOrdinalValue = System.getProperty(ORDINAL_KEY);
    }

    @After
    public void tearDown() {
        // Restore original values
        restoreProperty(TEST_KEY, originalTestValue);
        restoreProperty(ORDINAL_KEY, originalOrdinalValue);
    }

    private void restoreProperty(String key, String value) {
        if (value == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, value);
        }
    }

    /*** 1. Constructor – name and ordinal ******************************************/
    @Test
    public void constructor_setsNameAndOrdinal_defaultOrdinalWhenNoProperty() {
        // Ensure the ordinal property is not set
        System.clearProperty(ORDINAL_KEY);

        SysPropConfigSource source = new SysPropConfigSource();

        assertEquals("SysPropConfigSource", source.getName());
        // Default ordinal defined in the class is 400
        assertEquals(400, source.getOrdinal());
    }

    @Test
    public void constructor_usesSystemPropertyOrdinalWhenPresent() {
        System.setProperty(ORDINAL_KEY, "555");

        SysPropConfigSource source = new SysPropConfigSource();

        assertEquals("SysPropConfigSource", source.getName());
        assertEquals(555, source.getOrdinal());
    }

    /*** 2. getProperties – basic behaviour ****************************************/
    @Test
    public void getProperties_returnsAllSystemProperties_asUnmodifiableMap() {
        System.setProperty(TEST_KEY, TEST_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();

        Map<String, String> props = source.getProperties();

        assertNotNull(props);
        assertThat(props, hasEntry(TEST_KEY, TEST_VALUE));

        // The map must be unmodifiable
        try {
            props.put("new.key", "newValue");
            fail("Expected UnsupportedOperationException when modifying the properties map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void getProperties_isSnapshotOfSystemProperties_atConstructionTime() {
        // Set a property *before* creating the source
        System.setProperty(TEST_KEY, TEST_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();

        // Change the system property *after* the source has been created
        System.setProperty(TEST_KEY, "modifiedValue");

        Map<String, String> props = source.getProperties();

        // The snapshot must still contain the original value
        assertThat(props, hasEntry(TEST_KEY, TEST_VALUE));
        // It must NOT contain the modified value
        assertThat(props.get(TEST_KEY), is(TEST_VALUE));
    }

    /*** 3. getPropertyNames – consistency *****************************************/
    @Test
    public void getPropertyNames_matchesKeySetOfReturnedProperties() {
        System.setProperty(TEST_KEY, TEST_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();

        Set<String> names = source.getPropertyNames();
        Map<String, String> props = source.getProperties();

        assertEquals(props.keySet(), names);
    }

    /*** 4. getValue – normal and edge cases **************************************/
    @Test
    public void getValue_returnsValueWhenPropertyExists() {
        System.setProperty(TEST_KEY, TEST_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();

        assertEquals(TEST_VALUE, source.getValue(TEST_KEY));
    }

    @Test
    public void getValue_returnsNullWhenPropertyDoesNotExist() {
        System.clearProperty("non.existent.key");
        SysPropConfigSource source = new SysPropConfigSource();

        assertNull(source.getValue("non.existent.key"));
    }

    @Test(expected = NullPointerException.class)
    public void getValue_throwsNPEWhenKeyIsNull() {
        SysPropConfigSource source = new SysPropConfigSource();
        source.getValue(null); // System.getProperty(null) throws NPE
    }

    @Test
    public void getValue_returnsNullForEmptyStringKey() {
        System.clearProperty("");
        SysPropConfigSource source = new SysPropConfigSource();

        assertNull(source.getValue(""));
    }
}
