package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigProviderResolver_getRealClassLoader_Test {

    private ClassLoader originalContextClassLoader;

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the original context class loader so we can restore it after each test
        originalContextClassLoader = Thread.currentThread().getContextClassLoader();
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original context class loader to avoid side‑effects on other tests
        Thread.currentThread().setContextClassLoader(originalContextClassLoader);
    }

    @Test
    void getRealClassLoader_whenParameterIsNull_andContextClassLoaderIsNull_returnsSystemClassLoader() {
        // given: both the supplied class loader and the thread context class loader are null
        Thread.currentThread().setContextClassLoader(null);
        // when
        ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
        // then
        assertSame(SmallRyeConfigProviderResolver.SYSTEM_CL, result, "When both the argument and the context class loader are null, the method should return SYSTEM_CL");
    }

    @Test
    void getRealClassLoader_whenParameterIsNull_andContextClassLoaderIsPresent_returnsContextClassLoader() {
        // given: a non‑null context class loader
        ClassLoader contextCl = new ClassLoader() {
        };
        Thread.currentThread().setContextClassLoader(contextCl);
        // when
        ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
        // then
        assertSame(contextCl, result, "When the argument is null but the context class loader is set, the method should return the context class loader");
    }

    @Test
    void getRealClassLoader_whenParameterIsNonNull_returnsGivenClassLoader() {
        // given: a specific class loader supplied as argument
        ClassLoader suppliedCl = new ClassLoader() {
        };
        // also set a different context class loader to ensure the method prefers the argument
        Thread.currentThread().setContextClassLoader(new ClassLoader() {
        });
        // when
        ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(suppliedCl);
        // then
        assertSame(suppliedCl, result, "When a non‑null class loader is supplied, the method should return that instance unchanged");
    }

    @Test
    void getRealClassLoader_nonNullArgument_doesNotConsultSecuritySupport() {
        // given: a non‑null argument and a stubbed SecuritySupport that would return a different loader
        ClassLoader supplied = new ClassLoader() {
        };
        try (MockedStatic<SecuritySupport> mocked = mockStatic(SecuritySupport.class)) {
            mocked.when(SecuritySupport::getContextClassLoader).thenReturn(new ClassLoader() {
            });
            // when
            ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(supplied);
            // then
            assertSame(supplied, result, "The supplied non‑null ClassLoader must be returned unchanged");
            // Verify that SecuritySupport.getContextClassLoader() was never called
            mocked.verifyNoInteractions();
        }
    }

    @Test
    void getRealClassLoader_nullArgument_contextClassLoaderPresent_returnsContextClassLoader() {
        // given: argument null and SecuritySupport returns a non‑null loader
        ClassLoader contextFromSecurity = new ClassLoader() {
        };
        try (MockedStatic<SecuritySupport> mocked = mockStatic(SecuritySupport.class)) {
            mocked.when(SecuritySupport::getContextClassLoader).thenReturn(contextFromSecurity);
            // when
            ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
            // then
            assertSame(contextFromSecurity, result, "When argument is null and SecuritySupport provides a loader, that loader must be returned");
            mocked.verify(SecuritySupport::getContextClassLoader, times(1));
        }
    }

    @Test
    void getRealClassLoader_nullArgument_contextClassLoaderNull_returnsSystemClassLoader() {
        // given: argument null and SecuritySupport returns null
        try (MockedStatic<SecuritySupport> mocked = mockStatic(SecuritySupport.class)) {
            mocked.when(SecuritySupport::getContextClassLoader).thenReturn(null);
            // when
            ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
            // then
            assertSame(SmallRyeConfigProviderResolver.SYSTEM_CL, result, "When both argument and SecuritySupport return null, the method must fall back to SYSTEM_CL");
            mocked.verify(SecuritySupport::getContextClassLoader, times(1));
        }
    }

    @Test
    void getRealClassLoader_nullArgument_securitySupportThrowsSecurityException_propagates() {
        // given: SecuritySupport throws a SecurityException
        try (MockedStatic<SecuritySupport> mocked = mockStatic(SecuritySupport.class)) {
            mocked.when(SecuritySupport::getContextClassLoader).thenThrow(new SecurityException("access denied"));
            // when / then
            SecurityException thrown = assertThrows(SecurityException.class, () -> SmallRyeConfigProviderResolver.getRealClassLoader(null), "SecurityException from SecuritySupport must propagate unchanged");
            assertEquals("access denied", thrown.getMessage());
            mocked.verify(SecuritySupport::getContextClassLoader, times(1));
        }
    }
}
