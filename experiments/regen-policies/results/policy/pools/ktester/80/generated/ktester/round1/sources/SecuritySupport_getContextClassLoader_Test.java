package io.smallrye.config;

import org.jboss.logging.Logger;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import io.smallrye.config._private.ConfigLogging;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// @MessageLogger(projectCode = "SRCONFIG")
class SecuritySupport_getContextClassLoader_Test {

    private static SecurityManager originalSecurityManager;

    /**
     * The logger instance used throughout the library.  It is created in a
     * safe way that never propagates a {@link SecurityException} to the caller.
     * If the real logger cannot be instantiated (for example because the
     * security manager denies access to the class‑loader), a no‑op implementation
     * is supplied.
     */
    ConfigLogging log = init();

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the current SecurityManager so we can restore it after each test.
        originalSecurityManager = System.getSecurityManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original SecurityManager to avoid side‑effects on other tests.
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * Initialise the {@link #log} field.
     *
     * @return a functional logger or a no‑op fallback
     */
    private static ConfigLogging init() {
        try {
            // Normal case – obtain the generated JBoss‑Logging implementation.
            return Logger.getMessageLogger(ConfigLogging.class, ConfigLogging.class.getName());
        } catch (SecurityException | IllegalArgumentException ignored) {
            // Fallback – a mock that simply discards any logging calls.
            return mock(ConfigLogging.class);
        }
    }

    @Test
    void getContextClassLoader_withoutSecurityManager_returnsThreadContextClassLoader() {
        // given: no security manager installed
        System.setSecurityManager(null);
        // when
        ClassLoader result = SecuritySupport.getContextClassLoader();
        // then
        assertSame(Thread.currentThread().getContextClassLoader(), result, "When no SecurityManager is present the method should return the thread's context ClassLoader");
    }

    @Test
    void getContextClassLoader_withSecurityManager_returnsThreadContextClassLoader() {
        // given: a permissive SecurityManager (all checks are no‑ops)
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything
            }
        });
        // when
        ClassLoader result = SecuritySupport.getContextClassLoader();
        // then
        assertSame(Thread.currentThread().getContextClassLoader(), result, "With a SecurityManager the method should still return the thread's context ClassLoader");
    }

    /* -------------------------------------------------------------
     *  1. No SecurityManager – the method should return the thread's
     *     context ClassLoader directly.
     * ------------------------------------------------------------- */
    @Test
    void whenNoSecurityManager_returnsThreadContextClassLoader() {
        // given: no security manager installed
        System.setSecurityManager(null);
        // when
        ClassLoader result = SecuritySupport.getContextClassLoader();
        // then
        assertSame(Thread.currentThread().getContextClassLoader(), result, "When no SecurityManager is present the method should return the thread's context ClassLoader");
    }

    /* -------------------------------------------------------------
     *  2. Permissive SecurityManager – the privileged block should still
     *     succeed and return the thread's context ClassLoader.
     * ------------------------------------------------------------- */
    @Test
    void whenSecurityManagerAllowsAccess_returnsThreadContextClassLoader() {
        // given: a permissive SecurityManager (all checks are no‑ops)
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything
            }
        });
        // when
        ClassLoader result = SecuritySupport.getContextClassLoader();
        // then
        assertSame(Thread.currentThread().getContextClassLoader(), result, "With a SecurityManager the method should still return the thread's context ClassLoader");
    }

    /* -------------------------------------------------------------
     *  3. SecurityManager that denies the RuntimePermission
     *     "getClassLoader" – the method must catch the SecurityException,
     *     log it via ConfigLogging, and return {@code null}.
     * ------------------------------------------------------------- */
    @Test
    void whenSecurityManagerDeniesAccess_returnsNullAndLogs() throws Exception {
        // given: a SecurityManager that throws a SecurityException for getClassLoader
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(java.security.Permission perm) {
                if (perm instanceof RuntimePermission && "getClassLoader".equals(perm.getName())) {
                    throw new SecurityException("denied");
                }
                // allow everything else
            }
        });
        // Replace the static ConfigLogging.log instance with a Mockito mock
        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        Object originalLog = logField.get(null);
        ConfigLogging mockLog = mock(ConfigLogging.class);
        logField.set(null, mockLog);
        try {
            // when
            ClassLoader result = SecuritySupport.getContextClassLoader();
            // then
            assertNull(result, "When SecurityManager blocks access the method should return null");
            verify(mockLog).failedToRetrieveClassloader(any(SecurityException.class));
        } finally {
            // restore the original static log instance
            logField.set(null, originalLog);
        }
    }

    /* -------------------------------------------------------------
     *  4. Thread context ClassLoader explicitly set to null – the method
     *     must return null irrespective of the presence of a SecurityManager.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "withSecurityManager={0}")
    @ValueSource(booleans = { true, false })
    void whenThreadContextClassLoaderIsExplicitlyNull_returnsNullRegardlessOfSecurityManager(boolean withSecurityManager) {
        // given: the thread's context ClassLoader is forced to null
        Thread.currentThread().setContextClassLoader(null);
        // optionally install a permissive SecurityManager
        if (withSecurityManager) {
            System.setSecurityManager(new SecurityManager() {

                @Override
                public void checkPermission(java.security.Permission perm) {
                    // allow everything
                }
            });
        } else {
            System.setSecurityManager(null);
        }
        // when
        ClassLoader result = SecuritySupport.getContextClassLoader();
        // then
        assertNull(result, "When the thread context ClassLoader is null the method must return null");
    }

//     @LogMessage(level = Level.WARN)
//     @Message(id = 1, value = "Failed to retrieve the context classloader")
//     void failedToRetrieveClassloader(@Cause SecurityException e);
}