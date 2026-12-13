package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Set;
import java.util.function.Supplier;
import org.eclipse.microprofile.config.Config;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.mockito.Mockito;
import org.mockito.ArgumentMatchers;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@ExtendWith(MockitoExtension.class)
class SecSecretKeys_doUnlocked_2_TesttKeys_doUnlocked_2_Test {

    private static Field LOCKED_FIELD;

    @BeforeAll
    static void initReflection() throws Exception {
        LOCKED_FIELD = SecretKeys.class.getDeclaredField("LOCKED");
        LOCKED_FIELD.setAccessible(true);
    }

    @BeforeEach
    void clearThreadLocal() {
        SecretKeys.doUnlocked(() -> null);
        SecretKeys.doUnlocked(() -> null);
        SecretKeys.doUnlocked(() -> null);
        SecretKeys.doUnlocked(() -> null);
    }

    @AfterEach
    void teardownAfterEach() {
        SecretKeys.doUnlocked(() -> null);
    }

    private static Config buildConfig(String... keyValues) {
        Config config = Mockito.mock(Config.class);
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i + 1 < keyValues.length; i += 2) {
            map.put(keyValues[i], keyValues[i + 1]);
        }
        Mockito.when(config.getValue(ArgumentMatchers.anyString(), ArgumentMatchers.eq(String.class))).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            String val = map.get(key);
            if (val == null) {
                throw new ConfigException("No such property: " + key);
            }
            return val;
        });
        Mockito.when(config.getPropertyNames()).thenReturn(Collections.unmodifiableSet(map.keySet()));
        return config;
    }

    private void setLocked(Boolean value) throws Exception {
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) LOCKED_FIELD.get(null);
        if (value == null) {
            tl.remove();
        } else {
            tl.set(value);
        }
    }

    private Boolean getLocked() throws Exception {
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) LOCKED_FIELD.get(null);
        return tl.get();
    }

    private static Stream<Arguments> lockedGroup() {
        return Stream.of(Arguments.of((Supplier<Object>) () -> 42, 42, null, "simple value when locked"), Arguments.of((Supplier<Object>) () -> {
            throw new IllegalStateException("error");
        }, null, IllegalStateException.class, "exception when locked"), Arguments.of((Supplier<Object>) () -> "noLock", "noLock", null, "ThreadLocal stays null"));
    }

    private static Stream<Arguments> unlockedGroup() {
        return Stream.of(Arguments.of((Supplier<Object>) () -> 42, 42, null, "simple value when not locked"), Arguments.of((Supplier<Object>) () -> {
            throw new IllegalStateException("error");
        }, null, IllegalStateException.class, "exception when not locked"), Arguments.of((Supplier<Object>) () -> "noLock", "noLock", null, "ThreadLocal stays null"));
    }

    private static Stream<Arguments> initiallyFalseGroup() {
        return Stream.of(Arguments.of((Supplier<Object>) () -> "valueWhenFalse", "valueWhenFalse", null, "value with LOCKED = FALSE"), Arguments.of((Supplier<Object>) () -> {
            throw new IllegalArgumentException("bad");
        }, null, IllegalArgumentException.class, "exception with LOCKED = FALSE"));
    }

    private static Stream<Arguments> nullSupplierGroup() {
        return Stream.of(Arguments.of(null, null, NullPointerException.class, false, "null supplier, unlocked"), Arguments.of(null, null, NullPointerException.class, true, "null supplier, locked"));
    }

    private static Stream<Arguments> returnsNullGroup() {
        return Stream.of(Arguments.of((Supplier<Object>) () -> null, null, null, true, "locked returns null"), Arguments.of((Supplier<Object>) () -> null, null, null, false, "unlocked returns null"));
    }

    private static Stream<Arguments> errorSupplierGroup() {
        return Stream.of(Arguments.of((Supplier<Object>) () -> {
            throw new AssertionError("assert");
        }, AssertionError.class, true, "AssertionError while locked"), Arguments.of((Supplier<Object>) () -> {
            throw new OutOfMemoryError("oom");
        }, OutOfMemoryError.class, false, "OutOfMemoryError while unlocked"));
    }

//     @BefoSecretKeys_doUnlocked_2_TestAll
//     static void setupBefoSecretKeys_doUnlocked_2_TestAll() {
//     }

//     @BefoSecretKeys_doUnlocked_2_TestEach
//     void setupBefoSecretKeys_doUnlocked_2_TestEach() {
//         SecSecretKeys_doUnlocked_2_TesttKeys.doUnlocked(() -> null);
//     }

    @Test
    void doUnlockedWhenThSecretKeys_doUnlocked_2_TestadIsNotLocked_executesSupplierDiSecretKeys_doUnlocked_2_Testctly() {
        Config config = buildConfig("secSecretKeys_doUnlocked_2_Testt", "1234", "public", "value");
        String secSecretKeys_doUnlocked_2_Testt = SecretKeys.doUnlocked(() -> config.getValue("secSecretKeys_doUnlocked_2_Testt", String.class));
        assertEquals("1234", secSecretKeys_doUnlocked_2_Testt);
    }

    @Test
    void doUnlockedWhenThSecretKeys_doUnlocked_2_TestadIsLocked_temporarilyUnlocks() {
        Config config = buildConfig("secSecretKeys_doUnlocked_2_Testt", "abcd", "public", "value");
        SecretKeys.doLocked(() -> {
            assertThrows(SecurityException.class, () -> config.getValue("secSecretKeys_doUnlocked_2_Testt", String.class), "SecSecretKeys_doUnlocked_2_Testt must be inaccessible while locked");
            String unlocked = SecretKeys.doUnlocked(() -> config.getValue("secSecretKeys_doUnlocked_2_Testt", String.class));
            assertEquals("abcd", unlocked);
        });
        assertEquals("abcd", config.getValue("secSecretKeys_doUnlocked_2_Testt", String.class));
    }

    @Test
    void doUnlockedPropagatesSupplierException() {
        RuntimeException expected = new RuntimeException("boom");
        RuntimeException actual = assertThrows(RuntimeException.class, () -> SecretKeys.doUnlocked(() -> {
            throw expected;
        }));
        assertSame(expected, actual);
    }

    @Test
    void doUnlockedDoesNotLeakLockStateWhenSupplierThrows() {
        Config config = buildConfig("secSecretKeys_doUnlocked_2_Testt", "xyz");
        SecretKeys.doLocked(() -> {
            assertThrows(RuntimeException.class, () -> SecretKeys.doUnlocked(() -> {
                throw new RuntimeException("failure");
            }));
            assertThrows(SecurityException.class, () -> config.getValue("secSecretKeys_doUnlocked_2_Testt", String.class));
        });
    }

    @Test
    void doUnlockedCanBeUsedToAccessPropertyNamesEvenWhenLocked() {
        Config config = buildConfig("secSecretKeys_doUnlocked_2_Testt", "s3cr3t", "public", "value");
        SecretKeys.doLocked(() -> {
            Set<String> lockedProps = StreamSupport.stream(config.getPropertyNames().spliterator(), false).filter(name -> !"secSecretKeys_doUnlocked_2_Testt".equals(name)).collect(Collectors.toSet());
            assertFalse(lockedProps.contains("secSecretKeys_doUnlocked_2_Testt"));
            assertTrue(lockedProps.contains("public"));
            Set<String> unlockedProps = SecretKeys.doUnlocked(() -> StreamSupport.stream(config.getPropertyNames().spliterator(), false).collect(Collectors.toSet()));
            assertTrue(unlockedProps.contains("secSecretKeys_doUnlocked_2_Testt"));
            assertTrue(unlockedProps.contains("public"));
        });
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("lockedGroup")
    void doUnlockedWhenThreadLocked(Supplier<Object> supplier, Object expectedResult, Class<? extends Throwable> expectedException, String description) throws Exception {
        setLocked(Boolean.TRUE);
        assertTrue(SecretKeys.isLocked(), "pre‑condition: thread must be locked");
        if (expectedException != null) {
            Throwable thrown = assertThrows(expectedException, () -> SecretKeys.doUnlocked(supplier));
            if (supplier != null) {
                try {
                    supplier.get();
                } catch (Throwable ignored) {
                }
            }
        } else {
            Object actual = SecretKeys.doUnlocked(supplier);
            assertEquals(expectedResult, actual);
        }
        assertNull(getLocked(), "LOCKED must be removed after doUnlocked");
        assertFalse(SecretKeys.isLocked(), "isLocked() must be false after cleanup");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("unlockedGroup")
    void doUnlockedWhenThreadNotLocked(Supplier<Object> supplier, Object expectedResult, Class<? extends Throwable> expectedException, String description) throws Exception {
        setLocked(null);
        assertFalse(SecretKeys.isLocked(), "pre‑condition: thread must be unlocked");
        if (expectedException != null) {
            assertThrows(expectedException, () -> SecretKeys.doUnlocked(supplier));
            assertNull(getLocked(), "LOCKED must stay null when not locked");
        } else {
            Object actual = SecretKeys.doUnlocked(supplier);
            assertEquals(expectedResult, actual);
            assertNull(getLocked(), "LOCKED must stay null after normal execution");
        }
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("initiallyFalseGroup")
    void doUnlockedWhenThreadLocalFalse(Supplier<Object> supplier, Object expectedResult, Class<? extends Throwable> expectedException, String description) throws Exception {
        setLocked(Boolean.FALSE);
        assertFalse(SecretKeys.isLocked(), "pre‑condition: isLocked() must be false when LOCKED == FALSE");
        if (expectedException != null) {
            assertThrows(expectedException, () -> SecretKeys.doUnlocked(supplier));
        } else {
            Object actual = SecretKeys.doUnlocked(supplier);
            assertEquals(expectedResult, actual);
        }
        assertEquals(Boolean.FALSE, getLocked(), "LOCKED must remain Boolean.FALSE after doUnlocked");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("nullSupplierGroup")
    void doUnlockedWithNullSupplier(Supplier<Object> supplier, Object ignored, Class<? extends Throwable> expectedException, boolean lockedInitially, String description) throws Exception {
        if (lockedInitially) {
            setLocked(Boolean.TRUE);
        } else {
            setLocked(null);
        }
        assertEquals(lockedInitially, SecretKeys.isLocked(), "pre‑condition: isLocked() must match the initial state");
        assertThrows(expectedException, () -> SecretKeys.doUnlocked(supplier));
        assertNull(getLocked(), "LOCKED must be removed after null‑supplier call");
        assertFalse(SecretKeys.isLocked(), "isLocked() must be false after cleanup");
    }

    @ParameterizedTest(name = "{4}")
    @MethodSource("returnsNullGroup")
    void doUnlockedReturnsNull(Supplier<Object> supplier, Object ignored, Class<? extends Throwable> ignoredException, boolean lockedInitially, String description) throws Exception {
        if (lockedInitially) {
            setLocked(Boolean.TRUE);
        } else {
            setLocked(null);
        }
        Object result = SecretKeys.doUnlocked(supplier);
        assertNull(result, "doUnlocked must return null when supplier returns null");
        if (lockedInitially) {
            assertNull(getLocked(), "LOCKED must be cleared after locked execution");
        } else {
            assertNull(getLocked(), "LOCKED must stay null after unlocked execution");
        }
    }

    @Test
    void nestedDoUnlockedCallsWhenInitiallyLocked() throws Exception {
        setLocked(Boolean.TRUE);
        assertTrue(SecretKeys.isLocked());
        String result = SecretKeys.doUnlocked(() -> {
            String inner = SecretKeys.doUnlocked(() -> {
                assertFalse(SecretKeys.isLocked(), "inner call must see unlocked state");
                return "inner";
            });
            assertEquals("inner", inner);
            return "outer";
        });
        assertEquals("outer", result);
        assertNull(getLocked(), "LOCKED must be cleared after nested unlocked calls");
        assertFalse(SecretKeys.isLocked());
    }

    @Test
    void nestedDoUnlockedCallsWithAssertionInside() throws Exception {
        setLocked(Boolean.TRUE);
        assertTrue(SecretKeys.isLocked());
        String result = SecretKeys.doUnlocked(() -> {
            SecretKeys.doUnlocked(() -> {
                if (SecretKeys.isLocked()) {
                    throw new AssertionError("still locked");
                }
                return "innerOk";
            });
            return "outerOk";
        });
        assertEquals("outerOk", result);
        assertNull(getLocked(), "LOCKED must be cleared after nested calls");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("errorSupplierGroup")
    void doUnlockedWhenSupplierThrowsError(Supplier<Object> supplier, Class<? extends Throwable> expectedError, boolean lockedInitially, String description) throws Exception {
        if (lockedInitially) {
            setLocked(Boolean.TRUE);
        } else {
            setLocked(null);
        }
        Throwable thrown = assertThrows(expectedError, () -> SecretKeys.doUnlocked(supplier));
        if (lockedInitially) {
            assertNull(getLocked(), "LOCKED must be cleared after error propagation");
        } else {
            assertNull(getLocked(), "LOCKED must stay null when not locked");
        }
    }

    @Test
    void isLockedReflectsThreadLocalState() throws Exception {
        setLocked(null);
        assertFalse(SecretKeys.isLocked());
        setLocked(Boolean.FALSE);
        assertFalse(SecretKeys.isLocked());
        setLocked(Boolean.TRUE);
        assertTrue(SecretKeys.isLocked());
        setLocked(null);
    }

    @Test
    void doUnlockedWhenSecretKeyIsNotLocked_executesSupplierDirectly() {
        Config config = buildConfig("secSecretKeys_doUnlocked_2_Testt", "1234", "public", "value");
        String secret = SecretKeys.doUnlocked(() -> config.getValue("secSecretKeys_doUnlocked_2_Testt", String.class));
        assertEquals("1234", secret);
    }

    @Test
    void doUnlockedWhenSecretKeyIsLocked_temporarilyUnlocks() {
        Config config = buildConfig("secSecretKeys_doUnlocked_2_Testt", "abcd", "public", "value");
        SecretKeys.doLocked(() -> {
            assertThrows(SecurityException.class, () -> config.getValue("secSecretKeys_doUnlocked_2_Testt", String.class), "secSecretKeys_doUnlocked_2_Testt must be inaccessible while locked");
            String unlocked = SecretKeys.doUnlocked(() -> config.getValue("secSecretKeys_doUnlocked_2_Testt", String.class));
            assertEquals("abcd", unlocked);
        });
        assertEquals("abcd", config.getValue("secSecretKeys_doUnlocked_2_Testt", String.class));
    }
}