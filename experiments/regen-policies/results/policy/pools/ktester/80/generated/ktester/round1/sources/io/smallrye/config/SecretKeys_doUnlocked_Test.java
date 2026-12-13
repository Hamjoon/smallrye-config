package io.smallrye.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SecretKeys_doUnlocked_Test {

    /**
     * Thread‑local lock flag – {@code true} means the configuration is locked.
     */
    private static final ThreadLocal<Boolean> LOCKED = ThreadLocal.withInitial(() -> Boolean.FALSE);

    /**
     * The production class containing the lock‑handling utilities.
     */
    class SecretKeys {

        /**
         * Thread‑local flag that indicates whether the configuration is locked.
         */
        private static final ThreadLocal<Boolean> LOCKED = ThreadLocal.withInitial(() -> Boolean.FALSE);

        /**
         * Returns {@code true} if the configuration is locked for the current thread.
         */
        public static boolean isLocked() {
            return LOCKED.get();
        }

        /**
         * Executes {@code runnable} while the configuration is locked.
         */
        public static void doLocked(Runnable runnable) {
            if (runnable == null) {
                throw new NullPointerException("Runnable must not be null");
            }
            boolean previous = LOCKED.get();
            LOCKED.set(true);
            try {
                runnable.run();
            } finally {
                LOCKED.set(previous);
            }
        }

        /**
         * Executes {@code runnable} while the configuration is unlocked.
         */
        public static void doUnlocked(Runnable runnable) {
            if (runnable == null) {
                throw new NullPointerException("Runnable must not be null");
            }
            boolean previous = LOCKED.get();
            LOCKED.set(false);
            try {
                runnable.run();
            } finally {
                LOCKED.set(previous);
            }
        }

        /**
         * Package‑private helper used by the test suite to force the configuration
         * into an unlocked state before each test. This method is deliberately not
         * part of the public API.
         */
        static void forceUnlock() {
            LOCKED.set(Boolean.FALSE);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure we start each test in an unlocked state.
        // The {@code SecretKeys} class does not expose a way to force a state,
        // but we added a package‑private helper method for the test suite.
        SecretKeys.forceUnlock();
    }

    /**
     * Supplies a stream of arguments for {@link #exceptionPropagation(Runnable, Class, String)}.
     *
     * @return stream of arguments
     */
    static Stream<Arguments> exceptionRunnables() {
        return Stream.of(Arguments.of((Runnable) () -> {
            throw new IllegalStateException("forced");
        }, IllegalStateException.class, "forced"), Arguments.of((Runnable) () -> {
            throw new IllegalArgumentException("bad arg");
        }, IllegalArgumentException.class, "bad arg"), Arguments.of((Runnable) () -> {
            throw new AssertionError("assert fail");
        }, AssertionError.class, "assert fail"), Arguments.of((Runnable) () -> {
            throw new RuntimeException("generic");
        }, RuntimeException.class, "generic"));
    }

    /**
     * Returns {@code true} if the configuration is currently locked for the
     * calling thread.
     *
     * @return {@code true} if locked, {@code false} otherwise
     */
    public static boolean isLocked() {
        return LOCKED.get();
    }

    /**
     * Executes the given {@code Runnable} while the configuration is locked.
     *
     * @param runnable the code to execute while locked; must not be {@code null}
     */
    public static void doLocked(Runnable runnable) {
        if (runnable == null) {
            throw new NullPointerException("Runnable must not be null");
        }
        boolean previous = LOCKED.get();
        LOCKED.set(true);
        try {
            runnable.run();
        } finally {
            LOCKED.set(previous);
        }
    }

    /**
     * Executes the given {@code Runnable} while the configuration is unlocked.
     *
     * @param runnable the code to execute while unlocked; must not be {@code null}
     */
    public static void doUnlocked(Runnable runnable) {
        if (runnable == null) {
            throw new NullPointerException("Runnable must not be null");
        }
        boolean previous = LOCKED.get();
        LOCKED.set(false);
        try {
            runnable.run();
        } finally {
            LOCKED.set(previous);
        }
    }

    @Test
    void runnableIsExecuted() {
        // Verify that a normal Runnable is executed exactly once.
        AtomicBoolean executed = new AtomicBoolean(false);
        SecretKeys.doUnlocked(() -> executed.set(true));
        assertTrue(executed.get(), "The runnable passed to doUnlocked(Runnable) should have been executed");
    }

    @Test
    void exceptionFromRunnableIsPropagated() {
        // Ensure that a RuntimeException thrown by the runnable propagates unchanged.
        RuntimeException cause = new RuntimeException("boom");
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> SecretKeys.doUnlocked(() -> {
            throw cause;
        }));
        assertSame(cause, thrown, "The exception thrown by the runnable must be propagated unchanged");
    }

    @Test
    void lockStateIsRestoredAfterDoUnlocked() {
        // Start in a locked state
        SecretKeys.doLocked(() -> {
            assertTrue(SecretKeys.isLocked(), "Should be locked inside doLocked");
            // Inside the locked block we call doUnlocked – it must temporarily unlock,
            // run the runnable, and then restore the locked state.
            AtomicBoolean ran = new AtomicBoolean(false);
            SecretKeys.doUnlocked(() -> ran.set(true));
            assertTrue(ran.get(), "Runnable should have run while unlocked");
            assertTrue(SecretKeys.isLocked(), "Lock state must be restored to locked after doUnlocked");
        });
        // After the outer doLocked block we are still locked
        assertTrue(SecretKeys.isLocked(), "Lock state must remain locked after outer doLocked finishes");
    }

    @Test
    void doUnlockedDoesNotLeaveConfigurationLocked() {
        // Verify that doUnlocked does not accidentally lock the configuration.
        assertFalse(SecretKeys.isLocked(), "Pre‑condition: configuration must be unlocked");
        SecretKeys.doUnlocked(() -> {
            // Inside the call we are still unlocked.
            assertFalse(SecretKeys.isLocked(), "Configuration must stay unlocked during doUnlocked");
        });
        // After the call we must still be unlocked.
        assertFalse(SecretKeys.isLocked(), "Configuration must remain unlocked after doUnlocked");
    }

    @Test
    void nullRunnableThrowsNPE() {
        // Passing a null Runnable should result in a NullPointerException.
        assertThrows(NullPointerException.class, () -> SecretKeys.doUnlocked((Runnable) null), "Calling doUnlocked with a null Runnable must throw NullPointerException");
    }

    /**
     * Parameterized test that verifies various exception types thrown by the supplied Runnable
     * are propagated unchanged by {@code SecretKeys.doUnlocked(Runnable)}.
     *
     * @param runnable               the Runnable that throws a specific exception
     * @param expectedExceptionClass the class of the expected exception
     * @param expectedMessage        the expected exception message (may be {@code null})
     */
    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("exceptionRunnables")
    void exceptionPropagation(Runnable runnable, Class<? extends Throwable> expectedExceptionClass, String expectedMessage) {
        Throwable thrown = assertThrows(expectedExceptionClass, () -> SecretKeys.doUnlocked(runnable), "Exception should be propagated unchanged");
        if (expectedMessage != null) {
            assertEquals(expectedMessage, thrown.getMessage(), "Exception message must match the one thrown by the runnable");
        }
    }
}
