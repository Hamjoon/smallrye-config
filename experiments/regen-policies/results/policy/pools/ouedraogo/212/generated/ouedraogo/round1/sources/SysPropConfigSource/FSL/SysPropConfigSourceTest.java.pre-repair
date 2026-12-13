package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.security.Permission;
import java.security.PrivilegedActionException;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SysPropConfigSourceTest {

    private static final String CONFIG_ORDINAL_KEY = "config_ordinal";

    private String originalOrdinal;
    private SecurityManager originalSecurityManager;

    @Before
    public void setUp() {
        // Save original state
        originalOrdinal = System.getProperty(CONFIG_ORDINAL_KEY);
        originalSecurityManager = System.getSecurityManager();
    }

    @After
    public void tearDown() {
        // Restore original system property
        if (originalOrdinal != null) {
            System.setProperty(CONFIG_ORDINAL_KEY, originalOrdinal);
        } else {
            System.clearProperty(CONFIG_ORDINAL_KEY);
        }

        // Restore original security manager
        System.setSecurityManager(originalSecurityManager);
    }

    @Test
    public void testDefaultOrdinalWhenNoSystemProperty() {
        System.clearProperty(CONFIG_ORDINAL_KEY);
        SysPropConfigSource source = new SysPropConfigSource();
        assertEquals(400, source.getOrdinal());
    }

    @Test
    public void testOrdinalTakenFromSystemProperty() {
        System.setProperty(CONFIG_ORDINAL_KEY, "550");
        SysPropConfigSource source = new SysPropConfigSource();
        assertEquals(550, source.getOrdinal());
    }

    @Test
    public void testGetPropertiesReturnsUnmodifiableMap() {
        System.setProperty("test.prop", "testValue");
        SysPropConfigSource source = new SysPropConfigSource();

        Map<String, String> props = source.getProperties();
        assertEquals("testValue", props.get("test.prop"));
        assertTrue(props.containsKey("test.prop"));

        // The map must be unmodifiable
        try {
            props.put("another", "value");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void testGetPropertyNamesReflectsSystemProperties() {
        System.setProperty("another.prop", "anotherValue");
        SysPropConfigSource source = new SysPropConfigSource();

        Set<String> names = source.getPropertyNames();
        assertTrue(names.contains("another.prop"));
    }

    @Test
    public void testGetValueWithoutProfiledName() {
        System.setProperty("simple.key", "simpleValue");
        // Ensure no profiled property exists so hasProfiledName == false
        System.clearProperty("%profile.key");

        SysPropConfigSource source = new SysPropConfigSource();

        // Normal property
        assertEquals("simpleValue", source.getValue("simple.key"));

        // Property name starting with '%' should be ignored
        assertNull(source.getValue("%simple.key"));

        // Empty property name – should delegate to System.getProperty("") which returns null
        assertNull(source.getValue(""));
    }

    @Test
    public void testGetValueWithProfiledName() {
        // Introduce a profiled property name so the source detects a profiled name
        System.setProperty("%profile.key", "profileValue");
        System.setProperty("normal.key", "normalValue");

        SysPropConfigSource source = new SysPropConfigSource();

        // Because a profiled name exists, the leading‑% check is disabled
        assertEquals("profileValue", source.getValue("%profile.key"));
        assertEquals("normalValue", source.getValue("normal.key"));
    }

    @Test
    public void testGetValueWhenPropertyDoesNotExist() {
        SysPropConfigSource source = new SysPropConfigSource();
        assertNull(source.getValue("non.existent.property"));
    }

    @Test
    public void testBehaviourWithSecurityManager() {
        // Install a permissive security manager that simply records that it is present
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkPermission(Permission perm) {
                // allow everything
            }
        });

        System.setProperty("sec.prop", "secValue");
        // Also add a profiled property to verify the profiling flag works under a security manager
        System.setProperty("%sec.profile", "profileSec");

        SysPropConfigSource source = new SysPropConfigSource();

        // Access through privileged path must still return the correct values
        assertEquals("secValue", source.getValue("sec.prop"));
        assertEquals("profileSec", source.getValue("%sec.profile"));
        assertNull(source.getValue("%unknown"));
    }
}
