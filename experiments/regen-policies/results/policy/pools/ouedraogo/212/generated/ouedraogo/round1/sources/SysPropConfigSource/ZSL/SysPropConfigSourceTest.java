package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.security.AccessControlException;
import java.security.Permission;
import java.util.Collections;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SysPropConfigSourceTest {

    private static final String TEST_KEY = "sysprop.test.key";
    private static final String TEST_VALUE = "testValue";

    private static final String PROFILED_KEY = "%profiled.key";
    private static final String PROFILED_VALUE = "profiledValue";

    private static final String CONFIG_ORDINAL_KEY = "config_ordinal";

    private SecurityManager originalSecurityManager;

    @Before
    public void setUp() {
        // preserve the original security manager (may be null)
        originalSecurityManager = System.getSecurityManager();
        // make sure test specific properties are not present
        System.clearProperty(TEST_KEY);
        System.clearProperty(PROFILED_KEY);
        System.clearProperty(CONFIG_ORDINAL_KEY);
    }

    @After
    public void tearDown() {
        // clean up any properties we added
        System.clearProperty(TEST_KEY);
        System.clearProperty(PROFILED_KEY);
        System.clearProperty(CONFIG_ORDINAL_KEY);
        // restore original security manager
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * Verify that the default ordinal (400) is used when no {@code config_ordinal}
     * system property is defined.
     */
    @Test
    public void testDefaultOrdinal() {
        SysPropConfigSource source = new SysPropConfigSource();
        assertEquals(SysPropConfigSource.NAME, source.getName());
        assertEquals(SysPropConfigSource.ORDINAL, source.getOrdinal());
    }

    /**
     * Verify that a custom {@code config_ordinal} overrides the default.
     */
    @Test
    public void testCustomOrdinal() {
        System.setProperty(CONFIG_ORDINAL_KEY, "550");
        SysPropConfigSource source = new SysPropConfigSource();
        assertEquals(550, source.getOrdinal());
    }

    /**
     * {@code getProperties()} must return an unmodifiable map that mirrors
     * {@code System.getProperties()}.
     */
    @Test
    public void testGetPropertiesUnmodifiable() {
        System.setProperty(TEST_KEY, TEST_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();

        Map<String, String> props = source.getProperties();
        assertNotNull(props);
        assertThat(props, hasEntry(TEST_KEY, TEST_VALUE));

        // the map must be unmodifiable
        try {
            props.put("another", "value");
            fail("Expected UnsupportedOperationException when modifying the properties map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    /**
     * {@code getPropertyNames()} must return exactly the same set as
     * {@code System.getProperties().stringPropertyNames()}.
     */
    @Test
    public void testGetPropertyNames() {
        System.setProperty(TEST_KEY, TEST_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();

        Set<String> namesFromSource = source.getPropertyNames();
        Set<String> namesFromSystem = System.getProperties().stringPropertyNames();

        assertEquals(namesFromSystem, namesFromSource);
        assertTrue(namesFromSource.contains(TEST_KEY));
    }

    /**
     * Normal lookup – a property that does not start with '%' must be returned
     * directly from the system properties.
     */
    @Test
    public void testGetValueNormal() {
        System.setProperty(TEST_KEY, TEST_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();

        assertEquals(TEST_VALUE, source.getValue(TEST_KEY));
    }

    /**
     * When the config source does NOT contain any profiled property names,
     * any lookup whose name starts with '%' must be ignored (return {@code null}).
     */
    @Test
    public void testGetValueFilteredWhenNoProfiledNames() {
        // Ensure there is no profiled name in the system properties before construction
        System.clearProperty(PROFILED_KEY);
        System.setProperty(TEST_KEY, TEST_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();

        // Even though the system property exists, getValue must return null because
        // the source has no profiled names.
        assertNull(source.getValue(PROFILED_KEY));
    }

    /**
     * When the config source contains at least one profiled property name,
     * lookups that start with '%' are allowed and return the actual value.
     */
    @Test
    public void testGetValueWhenProfiledNamesPresent() {
        // Add a profiled property BEFORE the source is created so that
        // {@code hasProfiledName} becomes true.
        System.setProperty(PROFILED_KEY, PROFILED_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();

        // Now the source should return the value for the profiled key.
        assertEquals(PROFILED_VALUE, source.getValue(PROFILED_KEY));
    }

    /**
     * Verify that the privileged branches (when a non‑null SecurityManager is present)
     * return the same results as the non‑privileged branches.
     */
    @Test
    public void testWithSecurityManager() {
        // Install a permissive SecurityManager that allows all property access.
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkPermission(Permission perm) {
                // allow everything
            }
        });

        System.setProperty(TEST_KEY, TEST_VALUE);
        System.setProperty(PROFILED_KEY, PROFILED_VALUE);

        SysPropConfigSource source = new SysPropConfigSource();

        // getProperties should still contain our test entries
        Map<String, String> props = source.getProperties();
        assertThat(props, hasEntry(TEST_KEY, TEST_VALUE));
        assertThat(props, hasEntry(PROFILED_KEY, PROFILED_VALUE));

        // getPropertyNames must still be consistent
        Set<String> names = source.getPropertyNames();
        assertTrue(names.contains(TEST_KEY));
        assertTrue(names.contains(PROFILED_KEY));

        // getValue must respect the profiling rule (hasProfiledName will be true)
        assertEquals(TEST_VALUE, source.getValue(TEST_KEY));
        assertEquals(PROFILED_VALUE, source.getValue(PROFILED_KEY));
    }

    /**
     * Ensure that the internal helper {@code getSystemOrdinal()} correctly
     * falls back to the default when the property is missing, and parses an
     * integer when it is present.
     */
    @Test
    public void testGetSystemOrdinalDirectlyViaReflection() throws Exception {
        // No config_ordinal set – expect default
        SysPropConfigSource sourceDefault = new SysPropConfigSource();
        assertEquals(SysPropConfigSource.ORDINAL, sourceDefault.getOrdinal());

        // Set a valid integer
        System.setProperty(CONFIG_ORDINAL_KEY, "777");
        SysPropConfigSource sourceCustom = new SysPropConfigSource();
        assertEquals(777, sourceCustom.getOrdinal());
    }

    /**
     * Verify that {@code getValue} returns {@code null} for empty property names
     * (the method guards against {@code ""} when profiling is disabled).
     */
    @Test
    public void testGetValueEmptyName() {
        SysPropConfigSource source = new SysPropConfigSource();
        assertNull(source.getValue(""));
    }
}
