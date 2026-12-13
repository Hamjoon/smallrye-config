package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SysPropConfigSourceTest {

    // -----------------------------------------------------------------------
    // Test data
    // -----------------------------------------------------------------------
    private static final String TEST_KEY          = "sysprop.test.key";
    private static final String TEST_VALUE        = "testValue";

    private static final String PROFILED_KEY      = "%profiled.key";
    private static final String PROFILED_VALUE    = "profiledValue";

    // The key defined in ConfigSourceUtil.CONFIG_ORDINAL_KEY.
    // Its exact literal is not visible here, but any value set under this
    // name will be read by SysPropConfigSource.getSystemOrdinal().
    private static final String ORDINAL_KEY       = "config_ordinal";

    // -----------------------------------------------------------------------
    // Preserve original system properties so the test suite does not leak state
    // -----------------------------------------------------------------------
    private String originalTestValue;
    private String originalProfiledValue;
    private String originalOrdinalValue;

    @Before
    public void setUp() {
        originalTestValue      = System.getProperty(TEST_KEY);
        originalProfiledValue  = System.getProperty(PROFILED_KEY);
        originalOrdinalValue   = System.getProperty(ORDINAL_KEY);

        System.setProperty(TEST_KEY, TEST_VALUE);
        System.setProperty(PROFILED_KEY, PROFILED_VALUE);
    }

    @After
    public void tearDown() {
        restore(TEST_KEY, originalTestValue);
        restore(PROFILED_KEY, originalProfiledValue);
        restore(ORDINAL_KEY, originalOrdinalValue);
    }

    private void restore(String key, String value) {
        if (value == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, value);
        }
    }

    // -----------------------------------------------------------------------
    // 1.  getSystemOrdinal() – default and overridden values
    // -----------------------------------------------------------------------
    @Test
    public void getSystemOrdinal_returnsConfiguredValueWhenPresent() throws Exception {
        System.setProperty(ORDINAL_KEY, "550");

        Method m = SysPropConfigSource.class.getDeclaredMethod("getSystemOrdinal");
        m.setAccessible(true);
        int ordinal = (int) m.invoke(null);

        assertEquals(550, ordinal);
    }

    @Test
    public void getSystemOrdinal_returnsDefaultWhenNotConfigured() throws Exception {
        System.clearProperty(ORDINAL_KEY);

        Method m = SysPropConfigSource.class.getDeclaredMethod("getSystemOrdinal");
        m.setAccessible(true);
        int ordinal = (int) m.invoke(null);

        // The class constant ORDINAL = 400
        assertEquals(400, ordinal);
    }

    // -----------------------------------------------------------------------
    // 2.  getProperties() – content and immutability
    // -----------------------------------------------------------------------
    @Test
    public void getProperties_returnsAllSystemPropertiesAsUnmodifiableMap() {
        SysPropConfigSource source = new SysPropConfigSource();
        Map<String, String> map = source.getProperties();

        // verify that the map contains the properties we set in @Before
        assertThat(map, hasEntry(TEST_KEY, TEST_VALUE));
        assertThat(map, hasEntry(PROFILED_KEY, PROFILED_VALUE));

        // verify immutability
        try {
            map.put("new.key", "value");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // OK
        }
    }

    // -----------------------------------------------------------------------
    // 3.  getPropertyNames() – set of names
    // -----------------------------------------------------------------------
    @Test
    public void getPropertyNames_returnsAllSystemPropertyNames() {
        SysPropConfigSource source = new SysPropConfigSource();
        Set<String> names = source.getPropertyNames();

        assertTrue(names.contains(TEST_KEY));
        assertTrue(names.contains(PROFILED_KEY));
    }

    // -----------------------------------------------------------------------
    // 4.  getValue(String) – normal, profiled and error cases
    // -----------------------------------------------------------------------
    @Test
    public void getValue_returnsNullWhenNameStartsWithPercentAndNoProfiledPropertyExists() {
        // remove any profiled property so hasProfiledName == false
        System.clearProperty(PROFILED_KEY);

        SysPropConfigSource source = new SysPropConfigSource();
        assertNull(source.getValue("%unknown"));
    }

    @Test
    public void getValue_returnsSystemPropertyWhenNameDoesNotStartWithPercent() {
        SysPropConfigSource source = new SysPropConfigSource();
        assertEquals(TEST_VALUE, source.getValue(TEST_KEY));
    }

    @Test
    public void getValue_returnsSystemPropertyEvenWhenNameStartsWithPercentIfAPoweredPropertyExists() {
        // PROFILED_KEY is already present (set in @Before)
        SysPropConfigSource source = new SysPropConfigSource();
        assertEquals(PROFILED_VALUE, source.getValue(PROFILED_KEY));
    }

    @Test(expected = NullPointerException.class)
    public void getValue_throwsNPEWhenPropertyNameIsNull() {
        SysPropConfigSource source = new SysPropConfigSource();
        source.getValue(null);
    }

    // -----------------------------------------------------------------------
    // 5.  getSystemProperty(String) – private static helper
    // -----------------------------------------------------------------------
    @Test
    public void getSystemProperty_privateMethodReturnsCorrectValue() throws Exception {
        System.setProperty("private.test.key", "privateValue");

        Method m = SysPropConfigSource.class.getDeclaredMethod("getSystemProperty", String.class);
        m.setAccessible(true);
        String value = (String) m.invoke(null, "private.test.key");

        assertEquals("privateValue", value);
    }
}
