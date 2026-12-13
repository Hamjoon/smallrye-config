package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.StreamSupport;
import org.eclipse.microprofile.config.Config;
import java.util.HashMap;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;

class SecretKeys_doLocked_Test {

    /**
     * Helper that builds a {@link Config} instance with a single secret key
     * ("secret") and one normal property ("not.secret").
     */
    private static Config buildConfig(String... keyValues) {
        // Build a map from the var‑args
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i + 1 < keyValues.length; i += 2) {
            map.put(keyValues[i], keyValues[i + 1]);
        }
        // Minimal ConfigSource implementation backed by the map
        ConfigSource source = new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return map;
            }

            @Override
            public String getValue(String propertyName) {
                return map.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                // Default ordinal used by SmallRye for user‑provided sources
                return 100;
            }
        };
        // Build the config, declaring "secret" as a secret key
        return new SmallRyeConfigBuilder().addDefaultInterceptors().withSources(source).withSecretKeys("secret").build();
    }

//     @Test
//     void doLockedExecutesRunnable() {
//         AtomicBoolean executed = new AtomicBoolean(false);
//         SecretKeys.doLocked(() -> executed.set(true));
//         assertTrue(executed.get(), "Runnable passed to doLocked should have been executed");
//     }

//     @Test
//     void doLockedPreventsSecretAccessDuringExecution() {
//         Config config = buildConfig("secret", "12345678", "not.secret", "value");
//         // Inside the locked block the secret must be inaccessible.
//         SecretKeys.doLocked(() -> {
//             assertThrows(SecurityException.class, () -> config.getValue("secret", String.class), "Secret key should be locked inside doLocked");
//             // Non‑secret keys continue to work.
//             assertEquals("value", config.getValue("not.secret", String.class));
//         });
//         // After the block the secret is again accessible (unlocked state).
//         assertEquals("12345678", config.getValue("secret", String.class));
//     }

//     @Test
//     void doLockedRestoresLockStateWhenRunnableThrows() {
//         Config config = buildConfig("secret", "12345678");
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> SecretKeys.doLocked(() -> {
//             // The secret is locked here.
//             assertThrows(SecurityException.class, () -> config.getValue("secret", String.class));
//             // Now deliberately fail.
//             throw new RuntimeException("boom");
//         }));
//         assertEquals("boom", thrown.getMessage());
//         // After the exception the lock must be cleared.
//         assertEquals("12345678", config.getValue("secret", String.class));
//     }

//     @Test
//     void doLockedAllowsNestedDoUnlocked() {
//         Config config = buildConfig("secret", "12345678");
//         SecretKeys.doLocked(() -> {
//             // Secret is locked at this level.
//             assertThrows(SecurityException.class, () -> config.getValue("secret", String.class));
//             // Inside a nested unlocked block the secret becomes visible again.
//             SecretKeys.doUnlocked(() -> assertEquals("12345678", config.getValue("secret", String.class)));
//             // After the nested block we are still in the outer locked context.
//             assertThrows(SecurityException.class, () -> config.getValue("secret", String.class));
//         });
//         // Finally unlocked again.
//         assertEquals("12345678", config.getValue("secret", String.class));
//     }

//     @Test
//     void doLockedDoesNotAffectPropertyEnumeration() {
//         Config config = buildConfig("secret", "12345678", "visible", "yes");
//         // While locked, secret should not appear in the property set.
//         SecretKeys.doLocked(() -> {
//             var props = StreamSupport.stream(config.getPropertyNames().spliterator(), false).collect(java.util.stream.Collectors.toSet());
//             assertFalse(props.contains("secret"));
//             assertTrue(props.contains("visible"));
//         });
//         // Outside the lock the secret key is also hidden from enumeration
//         // (the config itself filters secret keys), but we verify the behaviour
//         // remains consistent.
//         var props = StreamSupport.stream(config.getPropertyNames().spliterator(), false).collect(java.util.stream.Collectors.toSet());
//         assertFalse(props.contains("secret"));
//         assertTrue(props.contains("visible"));
//     }

//     @Test
//     void doLockedPropagatesRuntimeException() {
//         // Verify that a runtime exception thrown by the runnable is propagated unchanged.
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> SecretKeys.doLocked(() -> {
//             throw new IllegalStateException("boom");
//         }));
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void doLockedPropagatesError() {
//         // Errors (sub‑class of Throwable but not Exception) must also be propagated.
//         Error err = assertThrows(Error.class, () -> SecretKeys.doLocked(() -> {
//             throw new Error("critical");
//         }));
//         assertEquals("critical", err.getMessage());
//     }

//     @Test
//     void doLockedRejectsNullRunnable() {
//         // Passing null should result in a NullPointerException, matching typical utility contracts.
//         assertThrows(NullPointerException.class, () -> SecretKeys.doLocked((Runnable) null));
//     }

//     @Test
//     void doLockedExecutesNoOpRunnableWithoutSideEffect() {
//         // A no‑operation runnable must not cause any exception or side‑effect.
//         assertDoesNotThrow(() -> SecretKeys.doLocked(() -> {
//             // intentionally empty
//         }));
//     }

//     @Test
//     void doLockedSetsLockDuringExecution() {
//         // Inside the runnable the lock must be reported as held.
//         SecretKeys.doLocked(() -> assertTrue(SecretKeys.isLocked(), "Lock should be held inside runnable"));
//         // After the call the lock must be cleared.
//         assertFalse(SecretKeys.isLocked(), "Lock should be released after doLocked returns");
//     }

//     @Test
//     void doLockedReleasesLockWhenRunnableDoesNothing() {
//         // Runnable does nothing – we only check the lock state before/after.
//         assertFalse(SecretKeys.isLocked(), "Pre‑condition: lock must be free");
//         SecretKeys.doLocked(() -> {
//             // inside the block the lock is held
//             assertTrue(SecretKeys.isLocked());
//         });
//         assertFalse(SecretKeys.isLocked(), "Lock must be released after the block");
//     }

//     @Test
//     void doLockedIsReentrant() {
//         // Nested calls to doLocked must not deadlock and both runnables must execute.
//         AtomicBoolean innerExecuted = new AtomicBoolean(false);
//         SecretKeys.doLocked(() -> {
//             // outer lock is held
//             assertTrue(SecretKeys.isLocked());
//             SecretKeys.doLocked(() -> innerExecuted.set(true));
//             // outer lock still held after inner returns
//             assertTrue(SecretKeys.isLocked());
//         });
//         assertTrue(innerExecuted.get(), "Inner runnable should have been executed");
//         assertFalse(SecretKeys.isLocked(), "Lock must be cleared after outer block");
//     }

//     @Test
//     void doLockedBlocksForDurationOfRunnable() {
//         // Measure that doLocked does not return before the runnable finishes.
//         long start = System.nanoTime();
//         SecretKeys.doLocked(() -> {
//             try {
//                 Thread.sleep(200);
//             } catch (InterruptedException ignored) {
//                 // ignore interruptions for the purpose of the test
//             }
//         });
//         long elapsedMs = (System.nanoTime() - start) / 1_000_000;
//         assertTrue(elapsedMs >= 180, "doLocked should block for at least the runnable's sleep time (≈200 ms), actual: " + elapsedMs + " ms");
//         assertFalse(SecretKeys.isLocked(), "Lock must be released after the timed block");
//     }
}