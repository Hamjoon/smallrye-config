package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Map;
import java.util.Set;
import java.util.Properties;

import static org.junit.Assert.*;

public class SysPropConfigSourceTest {

    // Preserve original system properties so tests do not affect each other or the JVM
    private Properties originalProperties;

    @Before
    public void backupSystemProperties() {
        originalProperties = new Properties();
        originalProperties.putAll(System.getProperties());
    }

    @After
    public void restoreSystemProperties() {
        // Clear all current properties and restore the backup
        System.getProperties().clear();
        System.getProperties().putAll(originalProperties);
    }

    /**
     * Public methods of SysPropConfigSource:
     *  - SysPropConfigSource()
     *  - Map<String,String> getProperties()
     *  - Set<String> getPropertyNames()
     *  - String getValue(String)
     */

    @Test
    public void testConstructorSetsNameAndDefaultOrdinal() {
        // No explicit config_ordinal property set -> default ordinal (400) should be used
        System.clearProperty("config_ordinal");
        SysPropConfigSource source = new SysPropConfigSource();

        assertEquals("SysPropConfigSource", source.getName());
        assertEquals(400, source.getOrdinal());
    }

    @Test
    public void testConstructorHonorsConfigOrdinalProperty() {
        System.setProperty("config_ordinal", "550");
        SysPropConfigSource source = new SysPropConfigSource();

        assertEquals(550, source.getOrdinal());
    }

    @Test
    public void testGetPropertiesReflectsCurrentSystemProperties() {
        System.setProperty("test.key1", "value1");
        SysPropConfigSource source = new SysPropConfigSource();

        Map<String, String> props = source.getProperties();
        assertEquals("value1", props.get("test.key1"));

        // Change a property after the first call and verify the map reflects the change
        System.setProperty("test.key2", "value2");
        Map<String, String> props2 = source.getProperties();
        assertEquals("value2", props2.get("test.key2"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testGetPropertiesReturnsUnmodifiableMap() {
        System.setProperty("immutable.key", "immutable");
        SysPropConfigSource source = new SysPropConfigSource();

        Map<String, String> props = source.getProperties();
        // Attempt to modify should throw UnsupportedOperationException
        props.put("new.key", "new.value");
    }

    @Test
    public void testGetPropertyNamesMatchesKeys() {
        System.setProperty("name1", "val1");
        System.setProperty("name2", "val2");
        SysPropConfigSource source = new SysPropConfigSource();

        Set<String> names = source.getPropertyNames();
        assertTrue(names.contains("name1"));
        assertTrue(names.contains("name2"));
        // Ensure the set size matches the number of properties we added plus the existing ones
        // (we cannot know the exact total, but we can assert that at least our two are present)
        assertTrue(names.size() >= 2);
    }

    @Test
    public void testGetValueExistingProperty() {
        System.setProperty("my.prop", "myValue");
        SysPropConfigSource source = new SysPropConfigSource();

        String value = source.getValue("my.prop");
        assertEquals("myValue", value);
    }

    @Test
    public void testGetValueNonExistingPropertyReturnsNull() {
        System.clearProperty("non.existing");
        SysPropConfigSource source = new SysPropConfigSource();

        String value = source.getValue("non.existing");
        assertNull(value);
    }

    @Test(expected = NullPointerException.class)
    public void testGetValueWithNullKeyThrowsException() {
        SysPropConfigSource source = new SysPropConfigSource();
        // System.getProperty(null) throws NPE, which should propagate
        source.getValue(null);
    }

    @Test
    public void testEmptyStringProperty() {
        System.setProperty("empty.prop", "");
        SysPropConfigSource source = new SysPropConfigSource();

        assertEquals("", source.getValue("empty.prop"));
        assertEquals("", source.getProperties().get("empty.prop"));
    }

    @Test
    public void testSpecialCharactersInKeyAndValue() {
        String specialKey = "spécial.kéy-µ";
        String specialValue = "välüe-ß©";
        System.setProperty(specialKey, specialValue);
        SysPropConfigSource source = new SysPropConfigSource();

        assertEquals(specialValue, source.getValue(specialKey));
        assertEquals(specialValue, source.getProperties().get(specialKey));
        assertTrue(source.getPropertyNames().contains(specialKey));
    }
}
