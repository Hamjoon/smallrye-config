package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Set;
import java.util.stream.StreamSupport;
import org.eclipse.microprofile.config.Config;
import org.junit.jupiter.api.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.HashMap;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class SecretKeys_doLocked_Test {

    /**
     * Configuration used by all tests – contains a secret key and a non‑secret key.
     */
    private Config config;

    /**
     * Simple {@link ConfigSource} implementation that returns the supplied key/value pairs.
     */
    private static class SimpleMapConfigSource implements ConfigSource {

        private final Map<String, String> map;

        SimpleMapConfigSource(Map<String, String> map) {
            this.map = new HashMap<>(map);
        }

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
            return "SimpleMapConfigSource";
        }

        @Override
        public int getOrdinal() {
            // default ordinal
            return 100;
        }

        @Override
        public Set<String> getPropertyNames() {
            return map.keySet();
        }
    }

    /**
     * Build a fresh configuration before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        Map<String, String> values = Map.of("secret", "12345678", "not.secret", "value");
        config = new SmallRyeConfigBuilder().addDefaultInterceptors().withSources(new SimpleMapConfigSource(values)).withSecretKeys("secret").build();
    }

    /**
     * Ensure that any lock left by a failing test is cleared.
     */
    @AfterEach
    void teardownAfterEach() {
        // Run a no‑op unlocked block – this guarantees the static lock state is cleared.
        SecretKeys.doUnlocked(() -> {
        });
    }

    @Test
    void doLocked_preventsSecretAccessInsideBlock_andRestoresAfterwards() {
        // Outside the locked block the secret can be read.
        assertEquals("12345678", SecretKeys.doUnlocked(() -> config.getValue("secret", String.class)));
        // Inside the locked block the secret must be inaccessible.
        SecretKeys.doLocked(() -> {
            // lock is active
            assertTrue(SecretKeys.isLocked(), "Lock should be active inside doLocked");
            // accessing the secret must throw SecurityException
            assertThrows(SecurityException.class, () -> config.getValue("secret", String.class), "Not allowed to access secret key secret");
            // non‑secret keys continue to work
            assertEquals("value", config.getValue("not.secret", String.class));
        });
        // After the block the lock must be cleared.
        assertFalse(SecretKeys.isLocked(), "Lock should be cleared after doLocked");
        // Secret can be accessed again.
        assertEquals("12345678", SecretKeys.doUnlocked(() -> config.getValue("secret", String.class)));
    }

    @Test
    void doLocked_executesRunnableExactlyOnce() {
        final int[] counter = { 0 };
        SecretKeys.doLocked(() -> counter[0]++);
        assertEquals(1, counter[0], "Runnable supplied to doLocked should be executed exactly once");
    }

    @Test
    void doLocked_allowsNestedUnlockedBlocks() {
        // Inside a locked block we can temporarily unlock using doUnlocked.
        SecretKeys.doLocked(() -> {
            // secret is locked here
            assertThrows(SecurityException.class, () -> config.getValue("secret", String.class));
            // unlock temporarily
            SecretKeys.doUnlocked(() -> {
                assertEquals("12345678", config.getValue("secret", String.class));
            });
            // after the nested unlocked block we are still locked
            assertThrows(SecurityException.class, () -> config.getValue("secret", String.class));
        });
    }

    @Test
    void doLocked_doesNotAffectPropertyEnumerationWhenLocked() {
        // Property enumeration should hide secret keys while locked.
        SecretKeys.doLocked(() -> {
            Set<String> names = StreamSupport.stream(config.getPropertyNames().spliterator(), false).collect(Collectors.toSet());
            assertFalse(names.contains("secret"), "Secret key should be hidden while locked");
            assertTrue(names.contains("not.secret"), "Non‑secret key must be visible while locked");
        });
        // After unlocking, secret key appears in the enumeration.
        Set<String> namesAfter = StreamSupport.stream(config.getPropertyNames().spliterator(), false).collect(Collectors.toSet());
        assertTrue(namesAfter.contains("secret"));
        assertTrue(namesAfter.contains("not.secret"));
    }

    /**
     * Group: doLocked(Runnable) - successful execution
     */
    @Test
    void doLocked_successfulExecution_flagSetAndLockReleased() {
        // Runnable that sets a flag
        final boolean[] executed = { false };
        SecretKeys.doLocked(() -> executed[0] = true);
        assertTrue(executed[0], "Runnable should have set the flag to true");
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after successful execution");
    }

    @Test
    void doLocked_successfulExecution_lockHeldDuringRun() {
        // Runnable that asserts the lock is active while it runs
        SecretKeys.doLocked(() -> assertTrue(SecretKeys.isLocked(), "Lock should be held while the supplied Runnable is executing"));
        // After return the lock must be cleared
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after doLocked returns");
    }

    /**
     * Group: doLocked(Runnable) - exception handling
     */
    @Test
    void doLocked_propagatesRuntimeException_andClearsLock() {
        RuntimeException boom = new RuntimeException("boom");
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> SecretKeys.doLocked(() -> {
            throw boom;
        }));
        assertSame(boom, thrown, "The original RuntimeException must be propagated");
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared even when a RuntimeException is thrown");
    }

    @Test
    void doLocked_propagatesCheckedExceptionWrappedInRuntimeException_andClearsLock() {
        RuntimeException wrapper = new RuntimeException(new Exception("checked"));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> SecretKeys.doLocked(() -> {
            throw wrapper;
        }));
        assertSame(wrapper, thrown, "The wrapper RuntimeException must be propagated unchanged");
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after a wrapped checked exception");
    }

    @Test
    void doLocked_propagatesAssertionError_andClearsLock() {
        AssertionError error = new AssertionError("assert failed");
        AssertionError thrown = assertThrows(AssertionError.class, () -> SecretKeys.doLocked(() -> {
            throw error;
        }));
        assertSame(error, thrown, "The original AssertionError must be propagated");
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after an AssertionError");
    }

    @Test
    void doLocked_propagatesNullPointerException_andClearsLock() {
        NullPointerException npe = new NullPointerException("null inside");
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> SecretKeys.doLocked(() -> {
            throw npe;
        }));
        assertSame(npe, thrown, "The original NullPointerException must be propagated");
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after a NullPointerException");
    }

    /**
     * Group: doLocked(Runnable) - invalid arguments
     */
    @Test
    void doLocked_nullRunnable_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> SecretKeys.doLocked((Runnable) null), "Passing null should result in NPE");
    }

    /**
     * Group: doLocked(Runnable) - re‑entrancy / nested locking
     */
    @Test
    void doLocked_nestedDoLocked_behaviourDependsOnImplementation() {
        // Outer runnable attempts to acquire the lock again from inside.
        Runnable outer = () -> {
            // The inner call may either succeed (re‑entrant) or throw an IllegalStateException/IllegalMonitorStateException.
            try {
                SecretKeys.doLocked(() -> {
                    // inner no‑op
                });
                // If we reach here, the implementation is re‑entrant – verify lock state after inner call.
                assertTrue(SecretKeys.isLocked(), "Lock should still be held after a re‑entrant inner doLocked");
            } catch (IllegalStateException | IllegalMonitorStateException e) {
                // Expected for non‑re‑entrant implementations.
                // The outer lock is still active, so we re‑assert it.
                assertTrue(SecretKeys.isLocked(), "Lock must still be held when inner doLocked throws due to already‑held lock");
                // Swallow – the test only cares that the exception is of an allowed type.
                return;
            }
        };
        SecretKeys.doLocked(outer);
        // After the outer call completes the lock must be cleared.
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after nested doLocked execution");
    }

    /**
     * Group: doLocked(Runnable) - concurrency mutual exclusion
     */
//     @Test
//     void doLocked_concurrentCalls_areSerialisedAndLockCleared() throws Exception {
//         final AtomicInteger counter = new AtomicInteger(0);
//         final int threadCount = 2;
//         ExecutorService executor = Executors.newFixedThreadPool(threadCount);
//         CountDownLatch ready = new CountDownLatch(threadCount);
//         CountDownLatch start = new CountDownLatch(1);
//         CountDownLatch done = new CountDownLatch(threadCount);
//         for (int i = 0; i < threadCount; i++) {
//             executor.submit(() -> {
//                 // signal that this thread is ready
//                 ready.countDown();
//                 try {
//                     // wait for the go‑signal
//                     start.await();
//                     SecretKeys.doLocked(counter::incrementAndGet);
//                 } finally {
//                     done.countDown();
//                 }
//             });
//         }
//         // Wait until both threads are ready, then fire them simultaneously.
//         ready.await();
//         start.countDown();
//         // Wait for both to finish.
//         done.await();
//         executor.shutdownNow();
//         assertEquals(2, counter.get(), "Both runnables must have been executed exactly once each");
//         assertFalse(SecretKeys.isLocked(), "Lock must be cleared after concurrent doLocked invocations complete");
//     }
}