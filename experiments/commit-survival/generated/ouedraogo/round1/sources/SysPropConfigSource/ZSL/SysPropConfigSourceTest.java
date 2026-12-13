/*
 * Test file for {@link io.smallrye.config.SysPropConfigSource}.
 *
 * This test suite verifies the behavior of all public methods of the class,
 * as well as the constructor logic regarding the configuration ordinal.
 *
 * The tests manipulate real system properties but ensure that the original
 * state is restored after each test to avoid side‑effects.
 */
package io.smallrye.config;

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
        // Clone the current system properties so we can restore them later.
        originalProperties = (Properties) System.getProperties().clone();
    }

    @After
    public void restoreSystemProperties() {
        // Restore the original system properties to avoid polluting other tests.
        System.setProperties(originalProperties);
    }

    /**
     * Verify that the default ordinal (400) is used when no {@code config_ordinal}
     * property is present.
     */
    @Test
    public void testConstructorUsesDefaultOrdinal() {
        // Ensure the special property is not set.
        System.clearProperty("config_ordinal");

        SysPropConfigSource source = new SysPropConfigSource();
        assertEquals("SysPropConfigSource", source.getName());
        // The AbstractConfigSource defines getOrdinal(); we expect the default.
        assertEquals(400, source.getOrdinal());
    }

    /**
     * Verify that the ordinal is taken from the {@code config_ordinal} system property
     * when it is present.
     */
    @Test
    public void testConstructorUsesOrdinalFromSystemProperty() {
        System.setProperty("config_ordinal", "1234");

        SysPropConfigSource source = new SysPropConfigSource();
        assertEquals(1234, source.getOrdinal());
    }

    /**
     * {@link SysPropConfigSource#getProperties()} should return a map containing
     * all current system properties and the map must be unmodifiable.
     */
    @Test
    public void testGetPropertiesContainsSetPropertyAndIsUnmodifiable() {
        System.setProperty("my.test.prop", "testValue");

        SysPropConfigSource source = new SysPropConfigSource();
        Map<String, String> props = source.getProperties();

        assertNotNull(props);
        assertEquals("testValue", props.get("my.test.prop"));
        assertTrue(props.containsKey("my.test.prop"));

        // The map must be unmodifiable.
        try {
            props.put("another.key", "value");
            fail("Expected UnsupportedOperationException when modifying the properties map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    /**
     * {@link SysPropConfigSource#getPropertyNames()} should return the key set of the
     * properties map.
     */
    @Test
    public void testGetPropertyNamesMatchesKeys() {
        System.setProperty("prop.one", "1");
        System.setProperty("prop.two", "2");

        SysPropConfigSource source = new SysPropConfigSource();
        Set<String> names = source.getPropertyNames();

        assertTrue(names.contains("prop.one"));
        assertTrue(names.contains("prop.two"));
        // Ensure the size is at least the two we added (there may be many others).
        assertTrue(names.size() >= 2);
    }

    /**
     * {@link SysPropConfigSource#getValue(String)} should return the value of the
     * corresponding system property, or {@code null} if it does not exist.
     */
    @Test
    public void testGetValueReturnsCorrectValueOrNull() {
        System.setProperty("existing.key", "present");
        SysPropConfigSource source = new SysPropConfigSource();

        assertEquals("present", source.getValue("existing.key"));
        assertNull("Non‑existent key should return null", source.getValue("non.existent.key"));
    }

    /**
     * Verify that a snapshot of system properties is taken for each call to
     * {@link SysPropConfigSource#getProperties()}. Changing system properties after
     * obtaining the map must not affect the previously returned map.
     */
    @Test
    public void testPropertiesSnapshotIsolation() {
        System.setProperty("snapshot.key", "initial");
        SysPropConfigSource source = new SysPropConfigSource();

        Map<String, String> firstSnapshot = source.getProperties();
        assertEquals("initial", firstSnapshot.get("snapshot.key"));

        // Change the underlying system property.
        System.setProperty("snapshot.key", "changed");

        // The previously obtained map must stay unchanged.
        assertEquals("initial", firstSnapshot.get("snapshot.key"));

        // A new call should see the updated value.
        Map<String, String> secondSnapshot = source.getProperties();
        assertEquals("changed", secondSnapshot.get("snapshot.key"));
    }

    /**
     * Ensure that {@link SysPropConfigSource#getValue(String)} works correctly
     * when the requested key is {@code null}. According to the JDK contract,
     * {@code System.getProperty(null)} throws {@code NullPointerException},
     * which should propagate.
     */
    @Test(expected = NullPointerException.class)
    public void testGetValueWithNullKeyThrowsException() {
        SysPropConfigSource source = new SysPropConfigSource();
        source.getValue(null);
    }
}
