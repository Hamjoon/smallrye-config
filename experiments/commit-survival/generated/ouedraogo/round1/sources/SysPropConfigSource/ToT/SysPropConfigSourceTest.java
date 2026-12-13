package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Map;
import java.util.Properties;
import java.util.Set;

import org.junit.Test;

/**
 * Comprehensive JUnit‑4 tests for {@link SysPropConfigSource}.
 *
 * <p>The tests verify:</p>
 * <ul>
 *   <li>Correct handling of the configuration ordinal (default and overridden).</li>
 *   <li>That {@code getProperties()} returns an unmodifiable view that reflects the current
 *       system properties.</li>
 *   <li>That {@code getPropertyNames()} returns exactly the keys of the underlying map.</li>
 *   <li>That {@code getValue(String)} retrieves the expected property value and returns {@code null}
 *       for missing keys, while also propagating a {@link NullPointerException} for a {@code null}
 *       argument (the behaviour of {@link System#getProperty(String)}).</li>
 * </ul>
 *
 * <p>All modifications to {@link System#getProperties()} are restored after each test to avoid
 * side‑effects on the JVM-wide state.</p>
 */
public class SysPropConfigSourceTest {

    private static final String TEST_KEY_1 = "io.smallrye.config.test.key1";
    private static final String TEST_VAL_1 = "value1";

    private static final String TEST_KEY_2 = "io.smallrye.config.test.key2";
    private static final String TEST_VAL_2 = "value2";

    private static final String ORDINAL_KEY = "config_ordinal";

    /**
     * Helper to set a system property and remember its previous value (or lack thereof).
     */
    private static class SysPropBackup implements AutoCloseable {
        private final String key;
        private final String previous;

        SysPropBackup(String key, String newValue) {
            this.key = key;
            this.previous = System.getProperty(key);
            if (newValue != null) {
                System.setProperty(key, newValue);
            } else {
                System.clearProperty(key);
            }
        }

        @Override
        public void close() {
            if (previous != null) {
                System.setProperty(key, previous);
            } else {
                System.clearProperty(key);
            }
        }
    }

    /**
     * Verify that when no {@code config_ordinal} property is defined the source uses the
     * default ordinal (400). The default value is defined as {@code DEFAULT_ORDINAL}
     * inside {@link SysPropConfigSource}.
     */
    @Test
    public void testDefaultOrdinalIsUsedWhenNoOrdinalProperty() throws Exception {
        // Ensure the ordinal property is absent for the duration of the test
        try (SysPropBackup ignored = new SysPropBackup(ORDINAL_KEY, null)) {
            SysPropConfigSource source = new SysPropConfigSource();
            assertEquals("Default ordinal should be 400 when no ordinal property is set",
                    400, source.getOrdinal());
        }
    }

    /**
     * Verify that when a {@code config_ordinal} system property is present, the constructor
     * picks it up correctly.
     */
    @Test
    public void testCustomOrdinalIsPickedUpFromSystemProperties() throws Exception {
        try (SysPropBackup ignored = new SysPropBackup(ORDINAL_KEY, "550")) {
            SysPropConfigSource source = new SysPropConfigSource();
            assertEquals("Ordinal should be taken from system property", 550, source.getOrdinal());
        }
    }

    /**
     * Ensure that {@code getProperties()} returns a map that:
     * <ul>
     *   <li>contains the properties that were set before construction,</li>
     *   <li>reflects properties added after construction, and</li>
     *   <li>is unmodifiable.</li>
     * </ul>
     */
    @Test
    public void testGetPropertiesReflectsSystemPropertiesAndIsUnmodifiable() throws Exception {
        // Set an initial property
        try (SysPropBackup backup1 = new SysPropBackup(TEST_KEY_1, TEST_VAL_1)) {
            SysPropConfigSource source = new SysPropConfigSource();

            // 1. Verify initial presence
            Map<String, String> props = source.getProperties();
            assertThat(props, hasEntry(TEST_KEY_1, TEST_VAL_1));

            // 2. Verify map is unmodifiable
            try {
                props.put("some.other.key", "oops");
                fail("Map returned by getProperties() should be unmodifiable");
            } catch (UnsupportedOperationException expected) {
                // expected
            }

            // 3. Add another property after source creation and verify it appears
            try (SysPropBackup backup2 = new SysPropBackup(TEST_KEY_2, TEST_VAL_2)) {
                Map<String, String> refreshed = source.getProperties(); // re‑invoke to fetch latest snapshot
                assertThat(refreshed, allOf(
                        hasEntry(TEST_KEY_1, TEST_VAL_1),
                        hasEntry(TEST_KEY_2, TEST_VAL_2)
                ));
            }
        }
    }

    /**
     * Verify that {@code getPropertyNames()} returns exactly the set of keys present in the
     * underlying properties map.
     */
    @Test
    public void testGetPropertyNamesMatchesUnderlyingKeys() throws Exception {
        try (SysPropBackup backup1 = new SysPropBackup(TEST_KEY_1, TEST_VAL_1);
             SysPropBackup backup2 = new SysPropBackup(TEST_KEY_2, TEST_VAL_2)) {

            SysPropConfigSource source = new SysPropConfigSource();
            Set<String> names = source.getPropertyNames();

            assertThat(names, containsInAnyOrder(TEST_KEY_1, TEST_KEY_2));
        }
    }

    /**
     * Verify that {@code getValue(String)}:
     * <ul>
     *   <li>returns the correct value for an existing key,</li>
     *   <li>returns {@code null} for a missing key, and</li>
     *   <li>propagates {@link NullPointerException} when called with {@code null} (as per
     *       {@link System#getProperty(String)} contract).</li>
     * </ul>
     */
    @Test
    public void testGetValueBehaviour() throws Exception {
        try (SysPropBackup backup = new SysPropBackup(TEST_KEY_1, TEST_VAL_1)) {
            SysPropConfigSource source = new SysPropConfigSource();

            // Existing key
            assertEquals("Should return the value set in system properties",
                    TEST_VAL_1, source.getValue(TEST_KEY_1));

            // Missing key
            assertNull("Missing key should yield null", source.getValue("non.existent.key"));

            // Null argument – System#getProperty throws NPE
            try {
                source.getValue(null);
                fail("Calling getValue(null) should throw NullPointerException");
            } catch (NullPointerException expected) {
                // expected
            }
        }
    }

    /**
     * Verify that the source name is correctly set to the constant defined in the
     * constructor (\"SysPropConfigSource\").
     */
    @Test
    public void testSourceNameIsCorrect() {
        SysPropConfigSource source = new SysPropConfigSource();
        assertEquals("Source name should be \"SysPropConfigSource\"",
                "SysPropConfigSource", source.getName());
    }
}
