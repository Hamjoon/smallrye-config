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
    public void captureSystemProperties() {
        // Keep a copy of the original system properties so we can restore them later.
        originalProperties = new Properties();
        originalProperties.putAll(System.getProperties());
    }

    @After
    public void restoreSystemProperties() {
        // Restore the original properties to avoid side‑effects for other tests.
        System.setProperties(originalProperties);
    }

    @Test
    public void testConstructorUsesDefaultOrdinalWhenNotProvided() {
        System.clearProperty("config_ordinal");
        SysPropConfigSource source = new SysPropConfigSource();
        // The default ordinal defined in the class is 400.
        assertEquals(400, source.getOrdinal());
    }

    @Test
    public void testConstructorUsesOrdinalFromSystemProperty() {
        System.setProperty("config_ordinal", "900");
        SysPropConfigSource source = new SysPropConfigSource();
        assertEquals(900, source.getOrdinal());
    }

    @Test
    public void testGetPropertiesReturnsUnmodifiableMapReflectingSystemProperties() {
        System.setProperty("my.test.prop", "myValue");
        SysPropConfigSource source = new SysPropConfigSource();

        Map<String, String> props = source.getProperties();

        // The map must contain the property we just set.
        assertEquals("myValue", props.get("my.test.prop"));
        assertTrue(props.containsKey("my.test.prop"));

        // The map must be unmodifiable.
        try {
            props.put("another.key", "value");
            fail("Expected UnsupportedOperationException because the map is unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetPropertyNamesMatchesKeySetOfProperties() {
        System.setProperty("prop.one", "1");
        System.setProperty("prop.two", "2");
        SysPropConfigSource source = new SysPropConfigSource();

        Set<String> names = source.getPropertyNames();
        Map<String, String> props = source.getProperties();

        // Both collections should contain the same keys.
        assertEquals(props.keySet(), names);
        assertTrue(names.contains("prop.one"));
        assertTrue(names.contains("prop.two"));
    }

    @Test
    public void testGetValueReturnsCorrectValueOrNull() {
        System.setProperty("existing.key", "present");
        SysPropConfigSource source = new SysPropConfigSource();

        // Existing property
        assertEquals("present", source.getValue("existing.key"));

        // Non‑existing property should return null
        assertNull(source.getValue("non.existing.key"));
    }
}
