package io.smallrye.config;

import static java.util.stream.Collectors.toSet;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Set;
import java.util.stream.StreamSupport;
import org.eclipse.microprofile.config.Config;
import org.junit.jupiter.api.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InOrder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.HashMap;
import java.util.Map;

class SecretKeys_doUnlocked_Test {

    private Config config;

    /**
     * --------------------------------------------------------------------- *
     */
    private static class KeyValuesConfigSource {

//         static ConfigSource config(String... keyValues) {
//             if (keyValues.length % 2 != 0) {
//                 throw new IllegalArgumentException("Key/value arguments must be in pairs");
//             }
//             Map<String, String> map = new HashMap<>();
//             for (int i = 0; i < keyValues.length; i += 2) {
//                 map.put(keyValues[i], keyValues[i + 1]);
//             }
//             return new ConfigSource() {
// 
//                 @Override
//                 public Map<String, String> getProperties() {
//                     return map;
//                 }
// 
//                 @Override
//                 public String getValue(String propertyName) {
//                     return map.get(propertyName);
//                 }
// 
//                 @Override
//                 public String getName() {
//                     return "KeyValuesConfigSource";
//                 }
// 
//                 @Override
//                 public int getOrdinal() {
//                     // Default ordinal for a test source
//                     return 100;
//                 }
//             };
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build a fresh Config instance for each test.
        config = buildConfig("secret", "12345678", "not.secret", "value");
    }

    /**
     * Helper that creates a {@link Config} with the given key/value pairs and registers
     * {@code "secret"} as a secret key. This mirrors the helper used in the original
     * {@code SecretKeysTest}.
     */
    private static Config buildConfig(String... keyValues) {
        // The test utilities provided by SmallRye Config.
        return new SmallRyeConfigBuilder().addDefaultInterceptors().withSources(KeyValuesConfigSource.config(keyValues)).withSecretKeys("secret").build();
    }

    @Test
    void runnableIsExecutedWhenUnlocked() {
        final boolean[] executed = { false };
        SecretKeys.doUnlocked(() -> executed[0] = true);
        assertTrue(executed[0], "Runnable should have been executed");
    }

    @Test
    void secretIsAccessibleOnlyInsideDoUnlockedRunnable() {
        // Outside the unlocked block the secret must be locked.
        assertThrows(SecurityException.class, () -> config.getValue("secret", String.class), "Secret key must be locked before doUnlocked");
        // Inside the unlocked block the secret is readable.
        SecretKeys.doUnlocked(() -> {
            assertEquals("12345678", config.getValue("secret", String.class));
        });
        // After the block the lock is restored.
        assertThrows(SecurityException.class, () -> config.getValue("secret", String.class), "Secret key must be locked again after doUnlocked");
    }

    @Test
    void doUnlockedDoesNotLeakStateWhenNestedWithDoLocked() {
        SecretKeys.doUnlocked(() -> {
            // secret is visible here
            assertEquals("12345678", config.getValue("secret", String.class));
            // lock it again inside the unlocked context
            SecretKeys.doLocked(() -> {
                assertThrows(SecurityException.class, () -> config.getValue("secret", String.class), "Secret key should be locked inside doLocked");
            });
            // after the inner lock the secret should be visible again
            assertEquals("12345678", config.getValue("secret", String.class));
        });
        // final state must be locked
        assertThrows(SecurityException.class, () -> config.getValue("secret", String.class), "Secret key must be locked after outer doUnlocked finishes");
    }

    @Test
    void propertyNamesAreVisibleInsideDoUnlocked() {
        Set<String> properties = SecretKeys.doUnlocked(() -> StreamSupport.stream(config.getPropertyNames().spliterator(), false).collect(toSet()));
        assertTrue(properties.contains("secret"), "Secret key should be present in property names when unlocked");
        assertTrue(properties.contains("not.secret"), "Non‑secret key should always be present");
    }

    /**
     * Verify that the supplied {@link Runnable} is invoked exactly once and that
     * no exception is thrown when it completes normally.
     */
    @Test
    void testRunnableExecution() {
        // Arrange – a Mockito mock to count invocations.
        Runnable mockRunnable = mock(Runnable.class);
        // Act – invoke the method under test.
        SecretKeys.doUnlocked(mockRunnable);
        // Assert – the runnable must have been called once and no exception propagated.
        verify(mockRunnable, times(1)).run();
        verifyNoMoreInteractions(mockRunnable);
    }

    /**
     * Ensure that a {@link RuntimeException} thrown by the runnable propagates
     * unchanged to the caller of {@code doUnlocked(Runnable)}.
     */
    @Test
    void testRuntimeExceptionPropagation() {
        Runnable throwingRunnable = () -> {
            throw new IllegalStateException("boom");
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> SecretKeys.doUnlocked(throwingRunnable), "RuntimeException should be propagated");
        assertEquals("boom", ex.getMessage());
    }

    /**
     * Ensure that an {@link Error} (e.g., {@link AssertionError}) thrown by the
     * runnable propagates unchanged.
     */
    @Test
    void testErrorPropagation() {
        Runnable errorRunnable = () -> {
            throw new AssertionError("assertion failed");
        };
        AssertionError err = assertThrows(AssertionError.class, () -> SecretKeys.doUnlocked(errorRunnable), "Error should be propagated");
        assertEquals("assertion failed", err.getMessage());
    }

    /**
     * Verify lock‑state isolation:
     * <ul>
     *   <li>Inside a {@code doLocked} block the lock is active.</li>
     *   <li>Calling {@code doUnlocked} inside that block clears the lock for the inner runnable.</li>
     *   <li>After the inner call returns, the outer lock state is restored.</li>
     * </ul>
     */
    @Test
    void testLockStateIsolation() {
        SecretKeys.doLocked(() -> {
            // outer lock must be active
            assertTrue(SecretKeys.isLocked(), "Lock should be true inside doLocked");
            // inner unlocked block should clear the lock
            SecretKeys.doUnlocked(() -> {
                assertFalse(SecretKeys.isLocked(), "Lock should be false inside doUnlocked");
            });
            // lock must be restored after inner block
            assertTrue(SecretKeys.isLocked(), "Lock should be true again after doUnlocked");
        });
        // after outer block the lock must be back to its default (locked)
        assertTrue(SecretKeys.isLocked(), "Lock should be true after outer doLocked finishes");
    }

    /**
     * Passing {@code null} as the runnable must result in a {@link NullPointerException}.
     */
    @Test
    void testNullRunnable() {
        assertThrows(NullPointerException.class, () -> SecretKeys.doUnlocked((Runnable) null), "Null Runnable should cause NPE");
    }

    /**
     * Re‑entrancy test: an outer {@code doUnlocked} invokes an inner one.
     * Both runnables must be executed in the order they are defined without deadlock.
     */
    @Test
    void testReentrancy() {
        List<String> executionOrder = new ArrayList<>();
        Runnable inner = () -> executionOrder.add("inner");
        Runnable outer = () -> {
            executionOrder.add("outer-start");
            SecretKeys.doUnlocked(inner);
            executionOrder.add("outer-end");
        };
        SecretKeys.doUnlocked(outer);
        assertEquals(List.of("outer-start", "inner", "outer-end"), executionOrder, "Both runnables should be executed sequentially in the correct order");
    }

    /**
     * Parameterised test that checks the lock flag for a variety of nesting
     * scenarios. The {@code depth} parameter indicates how many nested
     * {@code doUnlocked} calls are performed inside a {@code doLocked} block.
     */
    @ParameterizedTest(name = "nestedUnlockedDepth={0}")
    @ValueSource(ints = { 1, 2, 3 })
    void testNestedUnlockedDepth(int depth) {
        SecretKeys.doLocked(() -> {
            assertTrue(SecretKeys.isLocked(), "Lock must be true at start of outer doLocked");
            // Build a chain of nested doUnlocked calls.
            Runnable chain = () -> {
            };
            for (int i = 0; i < depth; i++) {
                final Runnable previous = chain;
                chain = () -> SecretKeys.doUnlocked(() -> {
                    assertFalse(SecretKeys.isLocked(), "Lock must be false inside any nested doUnlocked (depth " + (i + 1) + ")");
                    previous.run();
                });
            }
            // Execute the outermost chain.
            chain.run();
            // After the chain the outer lock must still be active.
            assertTrue(SecretKeys.isLocked(), "Lock must be restored after nested doUnlocked calls");
        });
    }
}