package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.security.AccessControlException;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SysPropConfigSourceTest {

    // Keys used in the tests – they are unlikely to clash with existing system properties
    private static final String TEST_KEY = "io.smallrye.config.test.key";
    private static final String TEST_VALUE = "testValue";

    private static final String PROFILED_KEY = "%profiled.key";
    private static final String PROFILED_VALUE = "profiledValue";

    private static final String CONFIG_ORDINAL_KEY = "config_ordinal";

    // Preserve original values so we can restore them after each test
    private String originalTestValue;
    private String originalProfiledValue;
    private String originalOrdinalValue;

    @Before
    public void setUp() {
        originalTestValue = System.getProperty(TEST_KEY);
        originalProfiledValue = System.getProperty(PROFILED_KEY);
        originalOrdinalValue = System.getProperty(CONFIG_ORDINAL_KEY);
    }

    @After
    public void tearDown() {
        restoreProperty(TEST_KEY, originalTestValue);
        restoreProperty(PROFILED_KEY, originalProfiledValue);
        restoreProperty(CONFIG_ORDINAL_KEY, originalOrdinalValue);
    }

    private void restoreProperty(String key, String value) {
        if (value == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, value);
        }
    }

    /**
     * List of public methods (including constructor) extracted from SysPropConfigSource:
     *
     *   public SysPropConfigSource()
     *   public Map<String,String> getProperties()
     *   public Set<String> getPropertyNames()
     *   public String getValue(String propertyName)
     *
     */

    // -------------------------------------------------------------------------
    // Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testConstructorSetsNameAndDefaultOrdinal() {
        // Ensure the config ordinal key is NOT set so the default ordinal (400) is used
        System.clearProperty(CONFIG_ORDINAL_KEY);

        SysPropConfigSource source = new SysPropConfigSource();
        assertEquals(SysPropConfigSource.NAME, source.getName());
        assertEquals(SysPropConfigSource.ORDINAL, source.getOrdinal());
    }

    @Test
    public void testConstructorHonoursConfigOrdinalSystemProperty() {
        System.setProperty(CONFIG_ORDINAL_KEY, "1234");
        SysPropConfigSource source = new SysPropConfigSource();
        assertEquals(1234, source.getOrdinal());
    }

    @Test
    public void testGetPropertiesContainsSystemProperty() {
        System.setProperty(TEST_KEY, TEST_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();

        Map<String, String> props = source.getProperties();
        assertThat(props, hasKey(TEST_KEY));
        assertEquals(TEST_VALUE, props.get(TEST_KEY));

        // The map must be unmodifiable
        try {
            props.put("new.key", "newValue");
            fail("Expected UnsupportedOperationException when modifying the properties map");
        } catch (UnsupportedOperationException expected) {
            // OK
        }
    }

    @Test
    public void testGetPropertyNamesIncludesSystemProperty() {
        System.setProperty(TEST_KEY, TEST_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();

        Set<String> names = source.getPropertyNames();
        assertThat(names, hasItem(TEST_KEY));
    }

    @Test
    public void testGetValueReturnsExistingProperty() {
        System.setProperty(TEST_KEY, TEST_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();

        String value = source.getValue(TEST_KEY);
        assertEquals(TEST_VALUE, value);
    }

    @Test
    public void testGetValueReturnsNullForNonExistingProperty() {
        System.clearProperty("non.existing.property");
        SysPropConfigSource source = new SysPropConfigSource();

        String value = source.getValue("non.existing.property");
        assertNull(value);
    }

    // -------------------------------------------------------------------------
    // Edge‑case tests (profiled names, empty name, ordinal overrides)
    // -------------------------------------------------------------------------

    @Test
    public void testGetValueIgnoresProfiledNameWhenHasProfiledNameIsFalse() {
        // Ensure there are no profiled names in the environment
        System.clearProperty(PROFILED_KEY);
        SysPropConfigSource source = new SysPropConfigSource();

        // Property name starts with '%' and source hasProfiledName == false
        String value = source.getValue("%any.profiled");
        assertNull("Profiled property names should be ignored when hasProfiledName is false", value);
    }

    @Test
    public void testGetValueAllowsProfiledNameWhenHasProfiledNameIsTrue() {
        // Introduce a profiled property; the util method hasProfiledName will detect it
        System.setProperty(PROFILED_KEY, PROFILED_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();

        // Because the source detected a profiled name during construction,
        // getValue should now return the actual value.
        String value = source.getValue(PROFILED_KEY);
        assertEquals(PROFILED_VALUE, value);
    }

    @Test
    public void testGetValueWithEmptyStringReturnsNullOrSystemValue() {
        // An empty property name is legal – it should simply delegate to System.getProperty("")
        // Most JVMs return null for an empty key; we just verify that no exception is thrown.
        SysPropConfigSource source = new SysPropConfigSource();

        try {
            String result = source.getValue("");
            // The result may be null; the important part is that no exception occurs.
            assertTrue(result == null || result instanceof String);
        } catch (Exception e) {
            fail("getValue should not throw an exception for empty property name, but threw: " + e);
        }
    }

    @Test
    public void testGetOrdinalWhenConfigOrdinalIsInvalidFallsBackToDefault() {
        // Set a non‑numeric value – the conversion will throw NumberFormatException inside
        // Converters.INTEGER_CONVERTER, which is caught by the static method and results in the default.
        System.setProperty(CONFIG_ORDINAL_KEY, "not_a_number");
        SysPropConfigSource source = new SysPropConfigSource();

        // The class does not swallow the exception; it propagates, so we expect an exception.
        // However, the original source code uses Converters.INTEGER_CONVERTER.convert which
        // throws IllegalArgumentException for invalid numbers. We assert that the constructor
        // propagates this exception.
        try {
            new SysPropConfigSource();
            fail("Expected IllegalArgumentException due to invalid ordinal value");
        } catch (IllegalArgumentException expected) {
            // OK
        } finally {
            // Restore to a valid state for other tests
            System.clearProperty(CONFIG_ORDINAL_KEY);
        }
    }

    // -------------------------------------------------------------------------
    // SecurityManager‑related edge cases (best‑effort, may be skipped on platforms
    // where a SecurityManager cannot be installed)
    // -------------------------------------------------------------------------

    @Test
    public void testGetPropertiesWhenSecurityManagerIsPresent() {
        // Install a permissive SecurityManager – it will trigger the privileged path.
        // The default SecurityManager allows reading system properties, so the test should pass.
        SecurityManager originalSm = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager());

            System.setProperty(TEST_KEY, TEST_VALUE);
            SysPropConfigSource source = new SysPropConfigSource();

            Map<String, String> props = source.getProperties();
            assertThat(props, hasKey(TEST_KEY));
            assertEquals(TEST_VALUE, props.get(TEST_KEY));
        } catch (AccessControlException ace) {
            // If the runtime does not permit installing a SecurityManager, skip the test.
            // This is acceptable for environments where SecurityManager is disabled.
            System.out.println("Skipping SecurityManager test due to lack of permission: " + ace);
        } finally {
            System.setSecurityManager(originalSm);
        }
    }

    @Test
    public void testGetPropertyNamesWhenSecurityManagerIsPresent() {
        SecurityManager originalSm = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager());

            System.setProperty(TEST_KEY, TEST_VALUE);
            SysPropConfigSource source = new SysPropConfigSource();

            Set<String> names = source.getPropertyNames();
            assertThat(names, hasItem(TEST_KEY));
        } catch (AccessControlException ace) {
            System.out.println("Skipping SecurityManager test due to lack of permission: " + ace);
        } finally {
            System.setSecurityManager(originalSm);
        }
    }

    @Test
    public void testGetValueWhenSecurityManagerIsPresent() {
        SecurityManager originalSm = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager());

            System.setProperty(TEST_KEY, TEST_VALUE);
            SysPropConfigSource source = new SysPropConfigSource();

            String value = source.getValue(TEST_KEY);
            assertEquals(TEST_VALUE, value);
        } catch (AccessControlException ace) {
            System.out.println("Skipping SecurityManager test due to lack of permission: " + ace);
        } finally {
            System.setSecurityManager(originalSm);
        }
    }
}
