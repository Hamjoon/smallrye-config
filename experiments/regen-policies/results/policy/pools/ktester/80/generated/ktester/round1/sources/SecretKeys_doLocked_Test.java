package io.smallrye.config;

import static java.util.stream.Collectors.toSet;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Set;
import java.util.stream.StreamSupport;
import org.eclipse.microprofile.config.Config;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class SecretKeys_doLocked_Test {

    private Config config;

    /**
     * Minimal {@code ConfigSource} that creates a configuration from an array of
     * {@code key, value, key, value, …} strings. It also offers a convenient static
     * {@code config(...)} factory method that mimics the original library class.
     */
    private static final class KeyValuesConfigSource implements ConfigSource {

        private final Map<String, String> properties;

        private KeyValuesConfigSource(Map<String, String> map) {
            this.properties = Collections.unmodifiableMap(map);
        }

        /**
         * Factory method used in the test suite. It converts the var‑args array into a map.
         */
        static ConfigSource config(String... keyValues) {
            if (keyValues.length % 2 != 0) {
                throw new IllegalArgumentException("Even number of arguments required (key/value pairs)");
            }
            Map<String, String> map = new HashMap<>();
            for (int i = 0; i < keyValues.length; i += 2) {
                map.put(keyValues[i], keyValues[i + 1]);
            }
            return new KeyValuesConfigSource(map);
        }

        @Override
        public Map<String, String> getProperties() {
            return properties;
        }

        @Override
        public String getValue(String key) {
            return properties.get(key);
        }

        @Override
        public String getName() {
            return "KeyValuesConfigSource";
        }

        @Override
        public int getOrdinal() {
            // Default ordinal for test sources.
            return 100;
        }

        // Added to satisfy the ConfigSource contract in newer MP Config versions.
        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh configuration for every test method.
        config = buildConfig("secret", "12345678", "not.secret", "value");
    }

    /**
     * Builds a {@link Config} instance that contains a secret key ("secret") and a normal key
     * ("not.secret"). The secret key is registered with {@code SecretKeys} so that it is
     * hidden when the lock is active.
     */
    private static Config buildConfig(String... keyValues) {
        // SmallRyeConfigBuilder, our own KeyValuesConfigSource and the secret‑key registration
        // are all provided by the SmallRye Config library.
        return new SmallRyeConfigBuilder().addDefaultInterceptors().withSources(KeyValuesConfigSource.config(keyValues)).withSecretKeys("secret").build();
    }

    /**
     * Verifies that {@link SecretKeys#doLocked(Runnable)} executes the supplied {@link Runnable}
     * while the secret‑key lock is active. Accessing a secret key inside the runnable must
     * raise {@link SecurityException}, while normal keys remain accessible.
     */
    @Test
    void doLocked_blocksSecretKeyAccess() {
        SecretKeys.doLocked(() -> {
            // Normal key works
            assertEquals("value", config.getValue("not.secret", String.class));
            // Secret key is blocked
            assertThrows(SecurityException.class, () -> config.getValue("secret", String.class), "Not allowed to access secret key secret");
        });
        // After the locked block the lock must be released – we can read the secret key
        // again by using the unlocked API.
        String secret = SecretKeys.doUnlocked(() -> config.getValue("secret", String.class));
        assertEquals("12345678", secret);
    }

    /**
     * Ensures that the lock state is correctly restored even when the runnable throws
     * an exception. The exception should propagate, but the lock must be cleared afterwards.
     */
    @Test
    void doLocked_restoresLockWhenRunnableThrows() {
        RuntimeException expected = new RuntimeException("boom");
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> SecretKeys.doLocked(() -> {
            // Inside locked region the secret key is still hidden
            assertThrows(SecurityException.class, () -> config.getValue("secret", String.class));
            // Propagate a custom exception
            throw expected;
        }));
        assertSame(expected, thrown);
        // After the exception the lock must be cleared – we can read the secret key using
        // the unlocked API.
        assertEquals("12345678", SecretKeys.doUnlocked(() -> config.getValue("secret", String.class)));
    }

    /**
     * Demonstrates that nested calls behave as expected: an unlocked block inside a locked
     * block temporarily lifts the restriction.
     */
    @Test
    void nestedUnlockedInsideLocked() {
        SecretKeys.doLocked(() -> {
            // Secret key is blocked at this level
            assertThrows(SecurityException.class, () -> config.getValue("secret", String.class));
            // Unlock temporarily – secret key becomes visible
            SecretKeys.doUnlocked(() -> {
                assertEquals("12345678", config.getValue("secret", String.class));
            });
            // After the inner unlocked block we are still locked
            assertThrows(SecurityException.class, () -> config.getValue("secret", String.class));
        });
        // Finally, after the outer locked block, the secret key is accessible again.
        assertEquals("12345678", SecretKeys.doUnlocked(() -> config.getValue("secret", String.class)));
    }

    /**
     * Checks that property enumeration respects the lock: secret keys are omitted while
     * locked but appear when unlocked.
     */
    @Test
    void propertyEnumerationUnderLock() {
        // Locked – secret key should not be part of the property set
        SecretKeys.doLocked(() -> {
            Set<String> props = StreamSupport.stream(config.getPropertyNames().spliterator(), false).collect(toSet());
            assertFalse(props.contains("secret"));
            assertTrue(props.contains("not.secret"));
        });
        // Unlocked – secret key must be present
        Set<String> unlockedProps = SecretKeys.doUnlocked(() -> StreamSupport.stream(config.getPropertyNames().spliterator(), false).collect(toSet()));
        assertTrue(unlockedProps.contains("secret"));
        assertTrue(unlockedProps.contains("not.secret"));
    }

    /**
     * <strong>New test derived from the JSON test case.</strong>
     *
     * <p>Verifies that a simple {@link Runnable} is executed exactly once and that the
     * lock is cleared after {@link SecretKeys#doLocked(Runnable)} returns.</p>
     *
     * <p>The runnable toggles a mutable {@link AtomicBoolean} flag; after the call the flag
     * must be {@code true}. Additionally we assert that {@link SecretKeys#isLocked()} is
     * {@code false} after the method finishes, confirming that the lock has been released.</p>
     */
    @Test
    void testDoLockedNormalExecution() {
        // Arrange: a mutable flag that the runnable will set.
        AtomicBoolean executed = new AtomicBoolean(false);
        // Act: invoke the method under test.
        SecretKeys.doLocked(() -> {
            // Inside the locked region the lock should be active.
            assertTrue(SecretKeys.isLocked(), "Lock must be active while the runnable is running");
            executed.set(true);
        });
        // Assert: the runnable was executed exactly once.
        assertTrue(executed.get(), "Runnable should have set the flag to true");
        // The lock must be cleared after the call returns.
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after SecretKeys.doLocked finishes");
    }
}
