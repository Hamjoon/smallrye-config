package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.AccessibleObject;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
// Import the internal logging helper used by SecuritySupport
import io.smallrye.config._private.ConfigLogging;

@ExtendWith(MockitoExtension.class)
class SecuritySupport_setAccessible_Test {

    /**
     * Holds the security manager that was active before the test suite started.
     */
    private static SecurityManager originalSecurityManager;

    /**
     * Simple class used to obtain real reflective objects.
     */
    private static class TestClass {

        private String privateField;

        private TestClass() {
        }

        private void privateMethod() {
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the JVM's original security manager (normally {@code null}).
        originalSecurityManager = System.getSecurityManager();
        originalSecurityManager = System.getSecurityManager();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure each test starts with a clean state – no security manager unless the test
        // explicitly installs one.
        System.setSecurityManager(null);
        System.setSecurityManager(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset to the default (no security manager) after each test.
        System.setSecurityManager(null);
        System.setSecurityManager(null);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original security manager for the whole JVM.
        System.setSecurityManager(originalSecurityManager);
        System.setSecurityManager(originalSecurityManager);
    }

    @Test
    void setAccessible_withoutSecurityManager_callsDirectly() {
        // GIVEN
        AccessibleObject ao = mock(AccessibleObject.class);
        boolean flag = true;
        // WHEN
        SecuritySupport.setAccessible(ao, flag);
        // THEN
        verify(ao, times(1)).setAccessible(flag);
    }

    @Test
    void setAccessible_withSecurityManager_callsThroughPrivilegedAction() {
        // GIVEN
        // Install a permissive SecurityManager so that {@code System.getSecurityManager()} returns
        // a non‑null value. The default implementation does not block the reflective call.
        System.setSecurityManager(new SecurityManager());
        AccessibleObject ao = mock(AccessibleObject.class);
        boolean flag = false;
        // WHEN
        SecuritySupport.setAccessible(ao, flag);
        // THEN
        // The call should still be delegated to the AccessibleObject.
        verify(ao, times(1)).setAccessible(flag);
    }

    @Test
    void setAccessible_withSecurityManager_andSecurityException_isHandledGracefully() {
        // GIVEN
        System.setSecurityManager(new SecurityManager());
        AccessibleObject ao = mock(AccessibleObject.class);
        boolean flag = true;
        SecurityException expected = new SecurityException("cannot set accessible");
        doThrow(expected).when(ao).setAccessible(flag);
        // Mock the static logger used inside SecuritySupport so that we can verify the logging
        // behaviour without pulling in the real logging implementation.
        try (MockedStatic<ConfigLogging> loggingMock = mockStatic(ConfigLogging.class)) {
            // WHEN
            SecuritySupport.setAccessible(ao, flag);
            // THEN
            // The exception must be caught – the test would fail if it propagated.
            // Verify that the logging helper was invoked with the expected arguments.
            loggingMock.verify(() -> ConfigLogging.log.failedToSetAccessible(expected, ao.toString()));
        }
    }

    @Test
    @DisplayName("Field becomes accessible when no SecurityManager is present")
    void fieldBecomesAccessible_withoutSecurityManager() throws Exception {
        // GIVEN
        Field field = TestClass.class.getDeclaredField("privateField");
        // ensure initial state
        assertFalse(field.canAccess(null));
        // WHEN
        SecuritySupport.setAccessible(field, true);
        // THEN
        assertTrue(field.canAccess(null), "Field should be accessible after setAccessible(true)");
    }

    @Test
    @DisplayName("Null object without SecurityManager propagates NullPointerException")
    void nullObject_withoutSecurityManager_throwsNPE() {
        // GIVEN
        AccessibleObject nullObject = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> SecuritySupport.setAccessible(nullObject, true));
    }

    @Test
    @DisplayName("Field becomes non‑accessible when SecurityManager is present")
    void fieldBecomesNonAccessible_withSecurityManager() throws Exception {
        // GIVEN
        System.setSecurityManager(new SecurityManager());
        Field field = TestClass.class.getDeclaredField("privateField");
        // make it accessible first so we can later verify it becomes false
        field.setAccessible(true);
        assertTrue(field.canAccess(null));
        // WHEN
        SecuritySupport.setAccessible(field, false);
        // THEN
        assertFalse(field.canAccess(null), "Field should be non‑accessible after setAccessible(false)");
    }

    @Test
    @DisplayName("Method becomes accessible inside privileged block")
    void methodBecomesAccessible_withSecurityManager() throws Exception {
        // GIVEN
        System.setSecurityManager(new SecurityManager());
        Method method = TestClass.class.getDeclaredMethod("privateMethod");
        assertFalse(method.canAccess(null));
        // WHEN
        SecuritySupport.setAccessible(method, true);
        // THEN
        assertTrue(method.canAccess(null), "Method should be accessible after setAccessible(true)");
    }

    @Test
    @DisplayName("Constructor becomes non‑accessible inside privileged block")
    void constructorBecomesNonAccessible_withSecurityManager() throws Exception {
        // GIVEN
        System.setSecurityManager(new SecurityManager());
        Constructor<TestClass> ctor = TestClass.class.getDeclaredConstructor();
        // make it accessible first
        ctor.setAccessible(true);
        assertTrue(ctor.canAccess(null));
        // WHEN
        SecuritySupport.setAccessible(ctor, false);
        // THEN
        assertFalse(ctor.canAccess(null), "Constructor should be non‑accessible after setAccessible(false)");
    }

    @Test
    @DisplayName("Null object with SecurityManager propagates NullPointerException")
    void nullObject_withSecurityManager_throwsNPE() {
        // GIVEN
        System.setSecurityManager(new SecurityManager());
        AccessibleObject nullObject = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> SecuritySupport.setAccessible(nullObject, false));
    }

    @Test
    @DisplayName("SecurityException is caught and logged")
    void securityException_isHandledAndLogged() {
        // GIVEN
        System.setSecurityManager(new SecurityManager());
        AccessibleObject throwingAo = new AccessibleObject() {

            @Override
            public void setAccessible(boolean flag) {
                throw new SecurityException("forced");
            }

            @Override
            public boolean isAccessible() {
                return false;
            }
        };
        SecurityException expected = new SecurityException("forced");
        try (MockedStatic<ConfigLogging> loggingMock = mockStatic(ConfigLogging.class)) {
            // WHEN
            SecuritySupport.setAccessible(throwingAo, true);
            // THEN – no exception should escape and the logger must be invoked
            loggingMock.verify(() -> ConfigLogging.log.failedToSetAccessible(expected, throwingAo.toString()));
        }
    }

    @Test
    @DisplayName("Unchecked IllegalStateException propagates out of privileged block")
    void uncheckedException_isPropagated() {
        // GIVEN
        System.setSecurityManager(new SecurityManager());
        AccessibleObject badAo = new AccessibleObject() {

            @Override
            public void setAccessible(boolean flag) {
                throw new IllegalStateException("forced");
            }

            @Override
            public boolean isAccessible() {
                return false;
            }
        };
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> SecuritySupport.setAccessible(badAo, true));
        assertEquals("forced", ex.getMessage());
    }

    @Test
    @DisplayName("Field flag true with SecurityManager – accessible")
    void fieldFlagTrue_withSecurityManager() throws Exception {
        System.setSecurityManager(new SecurityManager());
        Field field = TestClass.class.getDeclaredField("privateField");
        assertFalse(field.canAccess(null));
        SecuritySupport.setAccessible(field, true);
        assertTrue(field.canAccess(null));
    }

    @Test
    @DisplayName("Field flag false with SecurityManager – non‑accessible")
    void fieldFlagFalse_withSecurityManager() throws Exception {
        System.setSecurityManager(new SecurityManager());
        Field field = TestClass.class.getDeclaredField("privateField");
        // start as accessible to see the change
        field.setAccessible(true);
        assertTrue(field.canAccess(null));
        SecuritySupport.setAccessible(field, false);
        assertFalse(field.canAccess(null));
    }
}
