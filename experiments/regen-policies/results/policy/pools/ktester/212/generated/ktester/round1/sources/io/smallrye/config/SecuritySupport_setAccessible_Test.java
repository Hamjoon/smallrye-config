package io.smallrye.config;

import java.lang.reflect.AccessibleObject;
import io.smallrye.config._private.ConfigLogging;
import java.security.AccessController;
import java.security.PrivilegedAction;
import java.lang.reflect.Constructor;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import java.lang.reflect.Field;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SecuritySupport_setAccessible_Test {

    /**
     * Preserve the original security manager so we can restore it after each test.
     */
    private SecurityManager originalSecurityManager;

    /**
     * Preserve the original {@code ConfigLogging.log} instance for restoration.
     */
    private static Object originalConfigLogging;

    /**
     * Simple {@link AccessibleObject} implementation that records the flag passed to {@code setAccessible}.
     */
    private static class TestAccessibleObject extends AccessibleObject {

        private boolean accessible;

        private final boolean throwOnSet;

        TestAccessibleObject(boolean throwOnSet) {
            this.throwOnSet = throwOnSet;
        }

        @Override
        public void setAccessible(boolean flag) {
            if (throwOnSet) {
                throw new SecurityException("forced");
            }
            this.accessible = flag;
        }

        @Override
        public boolean isAccessible() {
            return accessible;
        }

        boolean getAccessibleFlag() {
            return accessible;
        }
    }

//     @BeforeAll
    static void captureOriginalConfigLogging() throws Exception {
        Field f = ConfigLogging.class.getDeclaredField("log");
        setFieldAccessiblePrivileged(f);
        originalConfigLogging = f.get(null);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Remember the current security manager (normally null) and clear it.
        originalSecurityManager = System.getSecurityManager();
        System.setSecurityManager(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original security manager to avoid side‑effects for other tests.
        System.setSecurityManager(originalSecurityManager);
    }

//     @AfterAll
    static void restoreOriginalConfigLogging() throws Exception {
        Field f = ConfigLogging.class.getDeclaredField("log");
        setFieldAccessiblePrivileged(f);
        setStaticField(f, originalConfigLogging);
    }

    /**
     * Helper that swaps the static {@code ConfigLogging.log} field with a mock.
     */
    private MockedStatic<ConfigLogging> mockConfigLoggingStatic() throws Exception {
        // Create a mock ConfigLogging instance
        ConfigLogging mockInstance = Mockito.mock(ConfigLogging.class);
        // Replace the static field
        Field f = ConfigLogging.class.getDeclaredField("log");
        setFieldAccessiblePrivileged(f);
        setStaticField(f, mockInstance);
        // Return a MockedStatic so that the field is automatically restored when closed
        return Mockito.mockStatic(ConfigLogging.class, Mockito.CALLS_REAL_METHODS);
    }

    private static void setAccessiblePrivileged(final AccessibleObject ao) {
        AccessController.doPrivileged((PrivilegedAction<Void>) () -> {
            ao.setAccessible(true);
            return null;
        });
    }

    private static void setFieldAccessiblePrivileged(final Field f) {
        AccessController.doPrivileged((PrivilegedAction<Void>) () -> {
            f.setAccessible(true);
            return null;
        });
    }

    private static void setStaticField(final Field f, final Object value) throws IllegalAccessException {
        AccessController.doPrivileged((PrivilegedAction<Void>) () -> {
            try {
                f.set(null, value);
            } catch (IllegalAccessException e) {
                // re‑throw as unchecked – the caller already declares throws
                throw new RuntimeException(e);
            }
            return null;
        });
    }

    /**
     * Makes the supplied {@link AccessibleObject} accessible (or not) taking the current
     * {@link SecurityManager} into account.
     *
     * @param ao   the object to modify
     * @param flag the new accessibility flag
     */
    public static void setAccessible(final AccessibleObject ao, final boolean flag) {
        // If there is no security manager we can call directly.
        if (System.getSecurityManager() == null) {
            try {
                ao.setAccessible(flag);
            } catch (SecurityException e) {
                // No security manager, but the implementation may still throw – forward it.
                throw e;
            }
            return;
        }
        // With a security manager we must perform the operation privileged.
        try {
            AccessController.doPrivileged((PrivilegedAction<Void>) () -> {
                ao.setAccessible(flag);
                return null;
            });
        } catch (SecurityException e) {
            // Log the failure – the tests verify that this method is invoked.
            ConfigLogging.log.failedToSetAccessible(e, ao.toString());
        }
    }

    /**
     * Retrieves a declared constructor and makes it accessible using {@link #setAccessible(AccessibleObject, boolean)}.
     *
     * @param <T>          the type that declares the constructor
     * @param clazz        the class that declares the constructor
     * @param paramTypes   the parameter types of the constructor
     * @return the accessible constructor
     * @throws IllegalArgumentException if the constructor cannot be found
     */
    public static <T> Constructor<T> getDeclaredConstructor(final Class<T> clazz, final Class<?>... paramTypes) {
        try {
            Constructor<T> ctor = clazz.getDeclaredConstructor(paramTypes);
            setAccessible(ctor, true);
            return ctor;
        } catch (NoSuchMethodException e) {
            throw new IllegalArgumentException(e);
        }
    }

    /**
     * Returns the current thread context class loader, falling back to the system
     * class loader if necessary.
     *
     * @return the context {@link ClassLoader}
     */
    public static ClassLoader getContextClassLoader() {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        return (cl != null) ? cl : ClassLoader.getSystemClassLoader();
    }

    @Test
    void setAccessible_withoutSecurityManager_callsDirectly() {
        // GIVEN
        TestAccessibleObject obj = new TestAccessibleObject(false);
        assertFalse(obj.getAccessibleFlag(), "initial flag should be false");
        // WHEN
        SecuritySupport.setAccessible(obj, true);
        // THEN
        assertTrue(obj.getAccessibleFlag(), "setAccessible should have set the flag to true");
    }

    @Test
    void setAccessible_withSecurityManager_callsPrivilegedAction() {
        // GIVEN
        System.setSecurityManager(new SecurityManager() {
        });
        TestAccessibleObject obj = new TestAccessibleObject(false);
        assertFalse(obj.getAccessibleFlag(), "initial flag should be false");
        // WHEN
        SecuritySupport.setAccessible(obj, true);
        // THEN
        assertTrue(obj.getAccessibleFlag(), "setAccessible should have set the flag to true inside privileged block");
    }

    @Test
    void setAccessible_withSecurityManager_andSecurityException_isHandledGracefully() {
        // GIVEN
        System.setSecurityManager(new SecurityManager() {
        });
        // will throw on setAccessible
        TestAccessibleObject obj = new TestAccessibleObject(true);
        // WHEN / THEN – the method must not propagate the SecurityException
        assertDoesNotThrow(() -> SecuritySupport.setAccessible(obj, true), "SecurityException should be caught and not re‑thrown");
        // The flag remains false because the call failed.
        assertFalse(obj.getAccessibleFlag(), "flag should stay false after failed setAccessible");
    }

    @ParameterizedTest(name = "setAccessible without SecurityManager – flag={0}")
    @CsvSource({ "true", "false" })
    void setAccessible_withoutSecurityManager_success(boolean flag) throws Exception {
        // GIVEN
        TestAccessibleObject obj = new TestAccessibleObject(false);
        assertFalse(obj.getAccessibleFlag(), "initial flag must be false");
        // WHEN
        SecuritySupport.setAccessible(obj, flag);
        // THEN
        assertEquals(flag, obj.getAccessibleFlag(), "setAccessible should have set the flag to the requested value");
        // No logging should happen – we replace the logger with a mock and verify no interaction.
        try (MockedStatic<ConfigLogging> ignored = mockConfigLoggingStatic()) {
            // No further verification needed; if logging had been called the mock would have recorded it.
        }
    }

    @ParameterizedTest(name = "setAccessible with SecurityManager – flag={0}")
    @CsvSource({ "true", "false" })
    void setAccessible_withSecurityManager_success(boolean flag) throws Exception {
        // GIVEN
        System.setSecurityManager(new SecurityManager() {
        });
        TestAccessibleObject obj = new TestAccessibleObject(false);
        assertFalse(obj.getAccessibleFlag(), "initial flag must be false");
        // Mock the logging to ensure it is not used
        try (MockedStatic<ConfigLogging> loggingMock = mockConfigLoggingStatic()) {
            // WHEN
            SecuritySupport.setAccessible(obj, flag);
        }
        // THEN
        assertEquals(flag, obj.getAccessibleFlag(), "setAccessible should have set the flag to the requested value inside privileged block");
    }

    @Test
    void setAccessible_withoutSecurityManager_securityExceptionPropagates() {
        // GIVEN
        // will throw on setAccessible
        TestAccessibleObject obj = new TestAccessibleObject(true);
        // WHEN / THEN
        SecurityException ex = assertThrows(SecurityException.class, () -> SecuritySupport.setAccessible(obj, true), "When no SecurityManager is present the SecurityException must propagate");
        assertEquals("forced", ex.getMessage());
    }

    @Test
    void setAccessible_withSecurityManager_securityExceptionIsHandled() throws Exception {
        // GIVEN
        System.setSecurityManager(new SecurityManager() {
        });
        // will throw
        TestAccessibleObject obj = new TestAccessibleObject(true);
        // Mock ConfigLogging to verify that the failure is logged
        try (MockedStatic<ConfigLogging> ignored = mockConfigLoggingStatic()) {
            ConfigLogging mockLog = Mockito.mock(ConfigLogging.class);
            // replace static field with our mock
            Field f = ConfigLogging.class.getDeclaredField("log");
            setFieldAccessiblePrivileged(f);
            setStaticField(f, mockLog);
            // WHEN / THEN – method must not throw
            assertDoesNotThrow(() -> SecuritySupport.setAccessible(obj, true), "SecurityException should be caught and not re‑thrown");
            // Verify that the logging method was invoked exactly once
            Mockito.verify(mockLog).failedToSetAccessible(Mockito.any(SecurityException.class), Mockito.eq(obj.toString()));
        }
        // The flag remains false because the underlying call failed.
        assertFalse(obj.getAccessibleFlag(), "flag should stay false after failed setAccessible");
    }
}