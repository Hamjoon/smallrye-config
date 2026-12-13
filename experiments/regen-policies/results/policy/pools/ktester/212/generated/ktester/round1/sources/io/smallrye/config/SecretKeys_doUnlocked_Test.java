package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Set;
import java.util.stream.StreamSupport;
import org.eclipse.microprofile.config.Config;
import org.junit.jupiter.api.*;
import static org.mockito.Mockito.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import static org.mockito.Answers.CALLS_REAL_METHODS;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
// Added imports for missing classes
// import io.smallrye.config.source.keyvalues.KeyValuesConfigSource;

@ExtendWith(MockitoExtension.class)
class SecretKeys_doUnlocked_Test {

    private Config config;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh configuration for each test.
        config = buildConfig("secret", "12345678", "public", "value");
    }

    /**
     * Build a configuration containing a secret key and a non‑secret key.
     */
    private static Config buildConfig(String... keyValues) {
        // mark "secret" as a secret key
        return new SmallRyeConfigBuilder().addDefaultInterceptors().withSources(KeyValuesConfigSource.config(keyValues)).withSecretKeys("secret").build();
    }

    @Test
    void runnableIsExecutedAndCanReadSecret() {
        // The runnable should be able to read the secret key without throwing.
        SecretKeys.doUnlocked(() -> {
            String secret = config.getValue("secret", String.class);
            assertEquals("12345678", secret);
        });
    }

    @Test
    void runnableIsExecutedAndCanReadNonSecret() {
        // Access to a non‑secret key must always work, even when locked.
        SecretKeys.doUnlocked(() -> {
            String value = config.getValue("public", String.class);
            assertEquals("value", value);
        });
    }

    @Test
    void lockStateIsRestoredAfterExecution() {
        // First lock the configuration, then call doUnlocked, then verify we are back in the locked state.
        SecretKeys.doLocked(() -> {
            // Inside the locked block the secret key must be inaccessible.
            assertThrows(SecurityException.class, () -> config.getValue("secret", String.class), "Secret key must be locked");
            // The doUnlocked call should temporarily unlock it.
            SecretKeys.doUnlocked(() -> assertEquals("12345678", config.getValue("secret", String.class)));
            // After the inner doUnlocked finishes we are still locked.
            assertThrows(SecurityException.class, () -> config.getValue("secret", String.class), "Secret key must still be locked after doUnlocked");
        });
    }

    @Test
    void nestedDoUnlockedCallsDoNotBreakLocking() {
        // Nested calls to doUnlocked should keep the configuration unlocked throughout.
        SecretKeys.doUnlocked(() -> {
            assertEquals("12345678", config.getValue("secret", String.class));
            SecretKeys.doUnlocked(() -> assertEquals("12345678", config.getValue("secret", String.class)));
            // Still unlocked after the inner call.
            assertEquals("12345678", config.getValue("secret", String.class));
        });
    }

    @Test
    void doUnlockedAllowsPropertyEnumeration() {
        // While unlocked we should be able to enumerate all property names, including the secret one.
        Set<String> names = SecretKeys.doUnlocked(() -> StreamSupport.stream(config.getPropertyNames().spliterator(), false).collect(java.util.stream.Collectors.toSet()));
        assertTrue(names.contains("secret"));
        assertTrue(names.contains("public"));
    }

    @Test
    @DisplayName("Normal execution – runnable is invoked exactly once")
    void normalExecutionRunnableInvokedOnce() {
        AtomicBoolean executed = new AtomicBoolean(false);
        SecretKeys.doUnlocked(() -> executed.set(true));
        assertTrue(executed.get(), "Runnable should have been executed");
    }

    @Test
    @DisplayName("Runnable throws unchecked exception – exception propagates")
    void uncheckedExceptionIsPropagated() {
        RuntimeException boom = new RuntimeException("boom");
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> SecretKeys.doUnlocked(() -> {
            throw boom;
        }));
        assertSame(boom, thrown, "The original RuntimeException must be propagated");
    }

    @Test
    @DisplayName("Null Runnable argument – NullPointerException is thrown")
    void nullRunnableThrowsNPE() {
        assertThrows(NullPointerException.class, () -> SecretKeys.doUnlocked((Runnable) null), "Passing null should result in NPE");
    }

    @Test
    @DisplayName("Supplier delegation verification – internal Supplier is called")
    void supplierDelegationIsVerified() {
        // Capture the Supplier passed to the overloaded method
        AtomicReference<Supplier<?>> capturedSupplier = new AtomicReference<>();
        try (MockedStatic<SecretKeys> mocked = mockStatic(SecretKeys.class, CALLS_REAL_METHODS)) {
            // Stub the Supplier overload to capture the argument and invoke it
            mocked.when(() -> SecretKeys.doUnlocked(any(Supplier.class))).thenAnswer(invocation -> {
                Supplier<?> sup = invocation.getArgument(0);
                capturedSupplier.set(sup);
                // The real implementation returns the Supplier's result (null for Runnable case)
                return sup.get();
            });
            // Execute the Runnable overload – it should delegate to the Supplier overload
            SecretKeys.doUnlocked(() -> {
                // no‑op body – we only care about delegation
            });
            // Verify that a non‑null Supplier was supplied
            assertNotNull(capturedSupplier.get(), "doUnlocked(Runnable) must delegate to doUnlocked(Supplier) with a non‑null Supplier");
            // The Supplier produced by the wrapper should return null (as per the source code)
            assertNull(capturedSupplier.get().get(), "The wrapped Supplier should return null");
        }
        // Ensure the static mock was used only for this test
        verifyNoMoreInteractions(SecretKeys.class);
    }

    @Test
    @DisplayName("Re‑entrant doUnlocked call – both runnables are executed")
    void reentrantDoUnlockedCallsBothRunnables() {
        AtomicBoolean outer = new AtomicBoolean(false);
        AtomicBoolean inner = new AtomicBoolean(false);
        SecretKeys.doUnlocked(() -> {
            outer.set(true);
            SecretKeys.doUnlocked(() -> inner.set(true));
        });
        assertTrue(outer.get(), "Outer runnable must have been executed");
        assertTrue(inner.get(), "Inner runnable must have been executed");
    }

    @Test
    @DisplayName("Error propagation – AssertionError is re‑thrown unchanged")
    void errorPropagationAssertionError() {
        AssertionError error = new AssertionError("assert fail");
        AssertionError thrown = assertThrows(AssertionError.class, () -> SecretKeys.doUnlocked(() -> {
            throw error;
        }));
        assertSame(error, thrown, "AssertionError must propagate unchanged");
    }

    @Test
    @DisplayName("Lock state unchanged after execution – isLocked() stays the same")
    void lockStateUnchangedAfterDoUnlocked() {
        boolean before = SecretKeys.isLocked();
        SecretKeys.doUnlocked(() -> {
            // No operation; just ensure the method runs
        });
        boolean after = SecretKeys.isLocked();
        assertEquals(before, after, "Lock state must be identical before and after doUnlocked");
    }

    @Test
    @DisplayName("Empty runnable (no‑op) – method returns normally")
    void emptyRunnableNoOp() {
        // Should simply complete without throwing
        SecretKeys.doUnlocked(() -> {
            // intentionally empty
        });
    }

    @Test
    @DisplayName("Concurrent execution of multiple runnables – all are executed")
    void concurrentExecutionMultipleRunnables() throws InterruptedException, ExecutionException {
        final int THREAD_COUNT = 10;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        AtomicInteger counter = new AtomicInteger(0);
        Callable<Void> task = () -> {
            SecretKeys.doUnlocked(counter::incrementAndGet);
            return null;
        };
        // Submit tasks
        List<Future<Void>> futures = new ArrayList<>();
        for (int i = 0; i < THREAD_COUNT; i++) {
            futures.add(executor.submit(task));
        }
        // Await completion and propagate any exception
        for (Future<Void> f : futures) {
            f.get();
        }
        executor.shutdownNow();
        assertEquals(THREAD_COUNT, counter.get(), "Each of the " + THREAD_COUNT + " runnables must have incremented the counter exactly once");
    }
}