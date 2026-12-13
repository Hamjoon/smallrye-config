package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link SysPropConfigSource}.
 *
 * The tests avoid any external mocking frameworks and work only with the
 * public API that is available in the source code provided.
 */
public class SysPropConfigSourceTest {

    private static final String TEST_KEY = "sysprop.test.key";
    private static final String TEST_VALUE = "testValue";
    private static final String ORDINAL_KEY = "config_ordinal";

    /**
     * Helper to temporarily set a system property and guarantee its restoration
     * after the test block has finished.
     */
    private void withSystemProperty(String key, String value, Runnable block) {
        String old = System.getProperty(key);
        try {
            if (value == null) {
                System.clearProperty(key);
            } else {
                System.setProperty(key, value);
            }
            block.run();
        } finally {
            // restore original value (or clear if it was not set)
            if (old == null) {
                System.clearProperty(key);
            } else {
                System.setProperty(key, old);
            }
        }
    }

    @Test
    public void getValueReturnsExistingProperty() {
        withSystemProperty(TEST_KEY, TEST_VALUE, () -> {
            SysPropConfigSource source = new SysPropConfigSource();
            assertEquals("The value returned by getValue must match the system property",
                    TEST_VALUE, source.getValue(TEST_KEY));
        });
    }

    @Test
    public void getValueReturnsNullWhenPropertyMissing() {
        withSystemProperty(TEST_KEY, null, () -> {
            SysPropConfigSource source = new SysPropConfigSource();
            assertNull("Missing property should yield null", source.getValue(TEST_KEY));
        });
    }

    @Test
    public void getValueThrowsNPEWhenKeyIsNull() {
        SysPropConfigSource source = new SysPropConfigSource();
        try {
            source.getValue(null);
            fail("Calling getValue(null) must throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    @Test
    public void getPropertiesContainsCurrentSystemProperties() {
        withSystemProperty(TEST_KEY, TEST_VALUE, () -> {
            SysPropConfigSource source = new SysPropConfigSource();
            Map<String, String> props = source.getProperties();

            assertNotNull("Properties map must not be null", props);
            assertEquals("Map must contain the test key", TEST_VALUE, props.get(TEST_KEY));
        });
    }

    @Test
    public void getPropertiesIsUnmodifiable() {
        withSystemProperty(TEST_KEY, TEST_VALUE, () -> {
            SysPropConfigSource source = new SysPropConfigSource();
            Map<String, String> props = source.getProperties();

            try {
                props.put("some.other.key", "value");
                fail("Attempting to modify the properties map must throw UnsupportedOperationException");
            } catch (UnsupportedOperationException expected) {
                // expected
            }
        });
    }

    @Test
    public void propertyNamesReflectCurrentSystemProperties() {
        withSystemProperty(TEST_KEY, TEST_VALUE, () -> {
            SysPropConfigSource source = new SysPropConfigSource();
            Set<String> names = source.getPropertyNames();

            assertTrue("Property names set must contain the test key", names.contains(TEST_KEY));
        });
    }

    @Test
    public void mapSnapshotIsIndependentFromLaterSystemChanges() {
        // First snapshot
        withSystemProperty(TEST_KEY, TEST_VALUE, () -> {
            SysPropConfigSource source = new SysPropConfigSource();
            Map<String, String> snapshot1 = source.getProperties();

            // Change the underlying system property after snapshot
            System.setProperty(TEST_KEY, "newValue");

            // Second snapshot
            Map<String, String> snapshot2 = source.getProperties();

            // First snapshot must still contain the original value
            assertEquals("First snapshot must retain original value", TEST_VALUE, snapshot1.get(TEST_KEY));

            // Second snapshot must reflect the updated value
            assertEquals("Second snapshot must reflect updated value", "newValue", snapshot2.get(TEST_KEY));
        });
    }

    @Test
    public void defaultOrdinalIsUsedWhenNoConfigOrdinalProperty() {
        withSystemProperty(ORDINAL_KEY, null, () -> {
            SysPropConfigSource source = new SysPropConfigSource();
            assertEquals("When no config_ordinal is defined the default ordinal must be used",
                    400, source.getOrdinal());
        });
    }

    @Test
    public void explicitOrdinalOverridesDefault() {
        withSystemProperty(ORDINAL_KEY, "500", () -> {
            SysPropConfigSource source = new SysPropConfigSource();
            assertEquals("Explicit config_ordinal system property must override the default",
                    500, source.getOrdinal());
        });
    }
}
