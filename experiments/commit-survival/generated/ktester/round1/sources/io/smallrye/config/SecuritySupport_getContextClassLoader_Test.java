package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URL;
import java.net.URLClassLoader;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.security.AccessControlException;
import java.security.AccessController;
import java.security.Permission;
import io.smallrye.config._private.ConfigLogging;

@ExtendWith(MockitoExtension.class)
class SecuritySupport_getContextClassLoader_Test {

    /**
     * The security manager that was present before the test suite started.
     */
    private static SecurityManager originalSecurityManager;

    /**
     * The thread‑context class loader that was present before each test.
     */
    private ClassLoader originalThreadContextClassLoader;

    /**
     * Denies the permission "getClassLoader" by throwing a SecurityException.
     */
    private static class DenyGetClassLoaderSecurityManager extends SecurityManager {

        @Override
        public void checkPermission(Permission perm) {
            if ("getClassLoader".equals(perm.getName())) {
                throw new SecurityException("Denied getClassLoader");
            }
            // allow everything else
        }
    }

    /**
     * Denies the permission "getSecurityManager" by throwing a SecurityException.
     */
    private static class DenyGetSecurityManagerSecurityManager extends SecurityManager {

        @Override
        public void checkPermission(Permission perm) {
            if ("getSecurityManager".equals(perm.getName())) {
                throw new SecurityException("Denied getSecurityManager");
            }
        }
    }

    /**
     * Throws an AccessControlException for the permission "getClassLoader".
     */
    private static class AccessControlExceptionSecurityManager extends SecurityManager {

        @Override
        public void checkPermission(Permission perm) {
            if ("getClassLoader".equals(perm.getName())) {
                throw new AccessControlException("Access denied for getClassLoader");
            }
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original security manager so we can restore it later.
        originalSecurityManager = System.getSecurityManager();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Save the current thread‑context class loader and replace it with a known one.
        originalThreadContextClassLoader = Thread.currentThread().getContextClassLoader();
        ClassLoader testLoader = new URLClassLoader(new URL[0], null);
        Thread.currentThread().setContextClassLoader(testLoader);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original thread‑context class loader.
        Thread.currentThread().setContextClassLoader(originalThreadContextClassLoader);
        // Remove any security manager that a test may have installed.
        System.setSecurityManager(originalSecurityManager);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original security manager for the JVM.
        System.setSecurityManager(originalSecurityManager);
    }

    @Test
    void shouldReturnCurrentThreadContextClassLoaderWhenNoSecurityManager() {
        // Ensure there is no security manager (the default case for most JVMs).
        System.setSecurityManager(null);
        assertNull(System.getSecurityManager(), "SecurityManager should be null for this test");
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertSame(expected, actual, "When no SecurityManager is present, getContextClassLoader() must return the thread's context class loader");
    }

    @Test
    void shouldReturnCurrentThreadContextClassLoaderWhenSecurityManagerIsPresent() {
        // Install a permissive SecurityManager – it allows getClassLoader permission.
        System.setSecurityManager(new SecurityManager());
        // Verify that the security manager is indeed active.
        assertNotNull(System.getSecurityManager(), "SecurityManager should be set for this test");
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertSame(expected, actual, "When a SecurityManager is present, getContextClassLoader() must still return the thread's context class loader");
    }

    @Test
    @DisplayName("SecurityManager present – privileged action catches SecurityException and returns null")
    void shouldReturnNullWhenPrivilegedActionCatchesSecurityException() {
        System.setSecurityManager(new DenyGetClassLoaderSecurityManager());
        assertNotNull(System.getSecurityManager(), "SecurityManager should be set for this test");
        // The privileged lambda will attempt to call getContextClassLoader(),
        // the custom SecurityManager will throw SecurityException which is caught
        // and results in a null return value.
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertNull(actual, "When getContextClassLoader() throws SecurityException, the method should return null");
    }

    @Test
    @DisplayName("No SecurityManager – thread context class loader is explicitly null")
    void shouldReturnNullWhenThreadContextClassLoaderIsNullAndNoSecurityManager() {
        System.setSecurityManager(null);
        Thread.currentThread().setContextClassLoader(null);
        assertNull(Thread.currentThread().getContextClassLoader(), "Thread context class loader should be null for this test");
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertNull(actual, "Method should return null when the thread context class loader is null");
    }

    @Test
    @DisplayName("SecurityManager present – thread context class loader is null")
    void shouldReturnNullWhenThreadContextClassLoaderIsNullAndSecurityManagerPresent() {
        System.setSecurityManager(new SecurityManager());
        Thread.currentThread().setContextClassLoader(null);
        assertNull(Thread.currentThread().getContextClassLoader(), "Thread context class loader should be null for this test");
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertNull(actual, "Method should return null when the thread context class loader is null even with a SecurityManager");
    }

    @Test
    @DisplayName("SecurityManager present – AccessController.doPrivileged throws AccessControlException")
    void shouldPropagateAccessControlExceptionFromDoPrivileged() {
        System.setSecurityManager(new AccessControlExceptionSecurityManager());
        AccessControlException ace = assertThrows(AccessControlException.class, SecuritySupport::getContextClassLoader, "AccessControlException should be propagated when doPrivileged is denied");
        assertTrue(ace.getMessage().contains("getClassLoader"));
    }

    @Test
    @DisplayName("SecurityManager present – privileged action returns a custom class loader")
    void shouldReturnCustomClassLoaderWhenPresent() {
        System.setSecurityManager(new SecurityManager());
        URLClassLoader customLoader = new URLClassLoader(new URL[0], null);
        Thread.currentThread().setContextClassLoader(customLoader);
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertSame(customLoader, actual, "Method must return the custom class loader set on the thread");
    }

    @Test
    @DisplayName("System.getSecurityManager throws SecurityException")
    void shouldPropagateSecurityExceptionFromSystemGetSecurityManager() {
        // SecurityManager that denies the permission to read the security manager itself.
        System.setSecurityManager(new DenyGetSecurityManagerSecurityManager());
        SecurityException se = assertThrows(SecurityException.class, SecuritySupport::getContextClassLoader, "SecurityException from System.getSecurityManager() must be propagated");
        assertTrue(se.getMessage().contains("getSecurityManager"));
    }

//     @Test
//     @DisplayName("ConfigLogging.log.failedToRetrieveClassloader throws RuntimeException")
//     void shouldPropagateRuntimeExceptionFromLoggingWhenClassLoaderRetrievalFails() throws Exception {
//         // Install a permissive SecurityManager so the privileged block is entered.
//         System.setSecurityManager(new SecurityManager());
//         // Mock the static ConfigLogging.log field.
//         try (MockedStatic<ConfigLogging> mockedLogging = Mockito.mockStatic(ConfigLogging.class)) {
//             // Create a mock of the inner logger instance.
//             ConfigLogging loggerMock = mock(ConfigLogging.class);
//             // Make the static field 'log' return our mock.
//             // ConfigLogging.log is a static field, so we need to set it via reflection.
//             Field logField = ConfigLogging.class.getDeclaredField("log");
//             logField.setAccessible(true);
//             logField.set(null, loggerMock);
//             // Make the logger throw a RuntimeException when the logging method is called.
//             doThrow(new IllegalStateException("Logging failure")).when(loggerMock).failedToRetrieveClassloader(any(SecurityException.class));
//             // Force Thread.currentThread().getContextClassLoader() to throw SecurityException.
//             // We achieve this by installing a SecurityManager that denies the permission.
//             System.setSecurityManager(new DenyGetClassLoaderSecurityManager());
//             IllegalStateException ise = assertThrows(IllegalStateException.class, SecuritySupport::getContextClassLoader, "RuntimeException from ConfigLogging should propagate");
//             assertEquals("Logging failure", ise.getMessage());
//         } finally {
//             // Restore the original static logger to avoid side effects for other tests.
//             Field logField = ConfigLogging.class.getDeclaredField("log");
//             logField.setAccessible(true);
//             logField.set(null, null);
//         }
//     }
}