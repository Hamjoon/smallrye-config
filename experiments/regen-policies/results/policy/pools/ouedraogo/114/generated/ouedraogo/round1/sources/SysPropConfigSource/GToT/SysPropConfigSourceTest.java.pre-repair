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
    private boolean testKeyWasSet;
    private boolean ordinalKeyWasSet;

    @Before
    public void setUp() {
        // Remember any pre‑existing values so we can restore them later
        originalTestValue = System.getProperty(TEST_KEY);
        testKeyWasSet = originalTestValue != null;

        originalOrdinalValue = System.getProperty(ORDINAL_KEY);
        ordinalKeyWasSet = originalOrdinalValue != null;
    }

    @After
    public void tearDown() {
        // Restore the original test key
        if (testKeyWasSet) {
            System.setProperty(TEST_KEY, originalTestValue);
        } else {
            System.clearProperty(TEST_KEY);
        }

        // Restore the original ordinal key
        if (ordinalKeyWasSet) {
            System.setProperty(ORDINAL_KEY, originalOrdinalValue);
        } else {
            System.clearProperty(ORDINAL_KEY);
        }
    }

    /*** Constructor tests ***/
    @Test
    public void constructorUsesDefaultOrdinalWhenNoOverride() {
        System.clearProperty(ORDINAL_KEY);
        SysPropConfigSource source = new SysPropConfigSource();
        assertEquals("SysPropConfigSource", source.getName());
        assertEquals(400, source.getOrdinal());
    }

    @Test
    public void constructorRespectsConfigOrdinalSystemProperty() {
        System.setProperty(ORDINAL_KEY, "1234");
        SysPropConfigSource source = new SysPropConfigSource();
        assertEquals(1234, source.getOrdinal());
    }

    /*** getProperties() tests ***/
    @Test
    public void getPropertiesReflectsCurrentSystemProperties() {
        System.setProperty(TEST_KEY, TEST_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();

        Map<String, String> props = source.getProperties();
        assertThat(props, hasEntry(TEST_KEY, TEST_VALUE));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void getPropertiesReturnsUnmodifiableMap() {
        System.setProperty(TEST_KEY, TEST_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();

        Map<String, String> props = source.getProperties();
        props.put("should.fail", "nope"); // must throw
    }

    /*** getPropertyNames() tests ***/
    @Test
    public void getPropertyNamesMatchesKeySetOfProperties() {
        System.setProperty(TEST_KEY, TEST_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();

        Set<String> names = source.getPropertyNames();
        Map<String, String> props = source.getProperties();

        assertEquals(props.keySet(), names);
    }

    /*** getValue(String) tests ***/
    @Test
    public void getValueReturnsExistingSystemProperty() {
        System.setProperty(TEST_KEY, TEST_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();

        String value = source.getValue(TEST_KEY);
        assertEquals(TEST_VALUE, value);
    }

    @Test
    public void getValueReturnsNullWhenPropertyMissing() {
        System.clearProperty(TEST_KEY);
        SysPropConfigSource source = new SysPropConfigSource();

        assertNull(source.getValue(TEST_KEY));
    }

    @Test(expected = NullPointerException.class)
    public void getValueThrowsNPEWhenKeyIsNull() {
        SysPropConfigSource source = new SysPropConfigSource();
        source.getValue(null);
    }
}
