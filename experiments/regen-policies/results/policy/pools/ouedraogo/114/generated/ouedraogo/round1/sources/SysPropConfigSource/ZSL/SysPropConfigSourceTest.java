package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Map;
import java.util.Properties;
import java.util.Set;

import static org.junit.Assert.*;

public class SysPropConfigSourceTest {

    private Properties originalProperties;

    @Before
    public void backupSystemProperties() {
        // Make a defensive copy of the current system properties
        originalProperties = new Properties();
        originalProperties.putAll(System.getProperties());
    }

    @After
    public void restoreSystemProperties() {
        // Clear any properties that were added during a test
        System.getProperties().clear();
        System.getProperties().putAll(originalProperties);
    }

    @Test
    public void testConstructorUsesDefaultOrdinalWhenNotSpecified() {
        // Ensure the ordinal property is not set
        System.clearProperty("config_ordinal");

        SysPropConfigSource source = new SysPropConfigSource();

        // Name is defined in the constructor of SysPropConfigSource
        assertEquals("SysPropConfigSource", source.getName());

        // The default ordinal defined in the class is 400
        assertEquals(400, source.getOrdinal());
    }

    @Test
    public void testConstructorUsesSystemOrdinalWhenSpecified() {
        // Set the MicroProfile Config ordinal property
        System.setProperty("config_ordinal", "1234");

        SysPropConfigSource source = new SysPropConfigSource();

        assertEquals("SysPropConfigSource", source.getName());

        // The ordinal should be the integer value we set
        assertEquals(1234, source.getOrdinal());
    }

    @Test
    public void testGetValueReturnsCorrectSystemProperty() {
        System.setProperty("my.test.prop", "testValue");

        SysPropConfigSource source = new SysPropConfigSource();

        assertEquals("testValue", source.getValue("my.test.prop"));
    }

    @Test
    public void testGetValueReturnsNullWhenPropertyMissing() {
        // Ensure the property is not present
        System.clearProperty("non.existing.prop");

        SysPropConfigSource source = new SysPropConfigSource();

        assertNull(source.getValue("non.existing.prop"));
    }

    @Test
    public void testGetPropertiesReflectsCurrentSystemProperties() {
        System.setProperty("prop.one", "value1");
        System.setProperty("prop.two", "value2");

        SysPropConfigSource source = new SysPropConfigSource();

        Map<String, String> props = source.getProperties();

        // The map should contain the two properties we added
        assertEquals("value1", props.get("prop.one"));
        assertEquals("value2", props.get("prop.two"));

        // The map must be unmodifiable – attempts to modify should throw
        try {
            props.put("new.prop", "newValue");
            fail("Expected UnsupportedOperationException when modifying the properties map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetPropertyNamesMatchesKeysFromGetProperties() {
        System.setProperty("alpha", "a");
        System.setProperty("beta", "b");
        System.setProperty("gamma", "c");

        SysPropConfigSource source = new SysPropConfigSource();

        Set<String> names = source.getPropertyNames();

        // The set should contain exactly the keys we set (plus any pre‑existing keys)
        assertTrue(names.contains("alpha"));
        assertTrue(names.contains("beta"));
        assertTrue(names.contains("gamma"));

        // Verify that the size of the set matches the size of the map's keySet
        assertEquals(source.getProperties().keySet().size(), names.size());
    }
}
