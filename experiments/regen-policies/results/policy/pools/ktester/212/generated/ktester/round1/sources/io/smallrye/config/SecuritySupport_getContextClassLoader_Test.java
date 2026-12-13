package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.SecurityManager;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.AccessibleObject;
import java.security.Permission;
import java.util.Objects;
import static org.mockito.Mockito.*;
import io.smallrye.config._private.ConfigLogging;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class SecuritySupport_getContextClassLoader_Test {

    /**
     * The security manager that was installed before the test suite started.
     */
    private static SecurityManager originalSecurityManager;

    /**
     * Helper class used to verify that the method returns the exact instance
     * that was set as the thread context class loader when no security manager
     * is present.
     */
    private static final class CustomClassLoader extends ClassLoader {

        CustomClassLoader() {
            super(SecuritySupport_getContextClassLoader_Test.class.getClassLoader());
        }
    }

    /**
     * A {@link SecurityManager} that throws a {@link SecurityException} for the
     * {@code RuntimePermission "getClassLoader"} check. All other permissions are allowed.
     */
    private static final class DenyingSecurityManager extends SecurityManager {

        @Override
        public void checkPermission(Permission perm) {
            if (perm instanceof RuntimePermission && "getClassLoader".equals(perm.getName())) {
                throw new SecurityException("Access to getClassLoader is denied by test SecurityManager");
            }
            // Allow everything else
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Remember the original security manager so we can restore it later.
        originalSecurityManager = System.getSecurityManager();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test.
        System.setSecurityManager(null);
        Thread.currentThread().setContextClassLoader(ClassLoader.getSystemClassLoader());
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure each test leaves the JVM without a custom security manager.
        System.setSecurityManager(null);
        Thread.currentThread().setContextClassLoader(ClassLoader.getSystemClassLoader());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original security manager for the JVM.
        System.setSecurityManager(originalSecurityManager);
    }

    @Test
    void getContextClassLoader_withoutSecurityManager_returnsThreadContextClassLoader() {
        // GIVEN: no security manager is installed
        System.setSecurityManager(null);
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        // WHEN
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        // THEN
        assertSame(expected, actual, "When no SecurityManager is present the method should return the thread's context class loader");
    }

    @Test
    void getContextClassLoader_withSecurityManager_returnsThreadContextClassLoader() {
        // GIVEN: a permissive security manager is installed
        System.setSecurityManager(new SecurityManager());
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        // WHEN
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        // THEN
        assertSame(expected, actual, "When a SecurityManager is present the method should still return the thread's context class loader");
    }

    @Test
    void getContextClassLoader_NoSecurityManager_ReturnsThreadContextClassLoader() {
        // GIVEN: no security manager and a custom thread context class loader
        System.setSecurityManager(null);
        CustomClassLoader customCL = new CustomClassLoader();
        Thread.currentThread().setContextClassLoader(customCL);
        // WHEN
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        // THEN
        assertSame(customCL, actual, "When no SecurityManager is present the method should return the thread's context class loader");
    }

    @Test
    void getContextClassLoader_WithSecurityManager_ReturnsThreadContextClassLoader() {
        // GIVEN: a permissive security manager (default implementation) is installed
        System.setSecurityManager(new SecurityManager());
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        // WHEN
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        // THEN
        assertSame(expected, actual, "When a SecurityManager is present the method should still return the thread's context class loader");
    }

    @Test
    void getContextClassLoader_WithSecurityManager_SecurityException_ReturnsNull() throws Exception {
        // GIVEN: a security manager that denies the RuntimePermission "getClassLoader"
        System.setSecurityManager(new DenyingSecurityManager());
        // Mock the logger used inside ConfigLogging
        ConfigLogging mockLogger = mock(ConfigLogging.class);
        Field logField = ConfigLogging.class.getDeclaredField("log");
        // Use SecuritySupport to make the field accessible in a way that respects the current security manager
        SecuritySupport.setAccessible(logField, true);
        // Keep original to restore later
        Object originalLogger = logField.get(null);
        logField.set(null, mockLogger);
        try {
            // WHEN
            ClassLoader result = SecuritySupport.getContextClassLoader();
            // THEN
            assertNull(result, "When the SecurityManager throws a SecurityException while retrieving the TCCL, the method should return null");
            // Verify that the exception was logged exactly once.
            verify(mockLogger, times(1)).failedToRetrieveClassloader(any(SecurityException.class));
        } finally {
            // Restore the original logger regardless of test outcome
            logField.set(null, originalLogger);
        }
    }
}
