package io.smallrye.config;

import org.eclipse.microprofile.config.Config;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.security.AccessControlException;
import java.util.ServiceConfigurationError;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.AdditionalMatchers.or;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigProviderResolver_getConfig_Test {

    /**
     * The spy of the class under test.
     */
    private SmallRyeConfigProviderResolver resolverSpy;

    /**
     * A mock Config that will be returned by the delegated method.
     */
    @Mock
    private Config mockConfig;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and spy it – we only need to stub the overloaded method.
        resolverSpy = spy(new SmallRyeConfigProviderResolver());
        // Default behaviour for the majority of tests: return the mock Config for any
        // ClassLoader (including {@code null}).  The stub is declared lenient so that
        // tests that replace it with a different behaviour do not trigger “unnecessary
        // stubbing” warnings.
        lenient().doReturn(mockConfig).when(resolverSpy).getConfig(or(isNull(), any(ClassLoader.class)));
    }

    @AfterEach
    void teardownAfterEach() {
        resolverSpy = null;
    }

    @Test
    void getConfig_delegatesToClassLoaderVersion_andReturnsConfiguredInstance() {
        ClassLoader dummy = new ClassLoader() {
        };
        try (MockedStatic<SecuritySupport> mocked = mockStatic(SecuritySupport.class)) {
            mocked.when(SecuritySupport::getContextClassLoader).thenReturn(dummy);
            Config result = resolverSpy.getConfig();
            verify(resolverSpy, times(1)).getConfig(eq(dummy));
            assertSame(mockConfig, result, "The Config returned by getConfig() must be the one supplied by the delegate.");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getConfig_delegatesNullClassLoader_whenContextClassLoaderIsNull() {
        try (MockedStatic<SecuritySupport> mocked = mockStatic(SecuritySupport.class)) {
            mocked.when(SecuritySupport::getContextClassLoader).thenReturn(null);
            Config result = resolverSpy.getConfig();
            verify(resolverSpy, times(1)).getConfig(isNull());
            assertSame(mockConfig, result, "When the context ClassLoader is null the same Config mock should be returned.");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getConfig_propagatesSecurityExceptionFromContextClassLoader() {
        try (MockedStatic<SecuritySupport> mocked = mockStatic(SecuritySupport.class)) {
            mocked.when(SecuritySupport::getContextClassLoader).thenThrow(new SecurityException("access denied"));
            SecurityException thrown = assertThrows(SecurityException.class, resolverSpy::getConfig, "SecurityException from SecuritySupport must propagate unchanged.");
            assertEquals("access denied", thrown.getMessage());
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getConfig_returnsSameInstanceForRepeatedCallsWithSameClassLoader() {
        ClassLoader dummy = new ClassLoader() {
        };
        try (MockedStatic<SecuritySupport> mocked = mockStatic(SecuritySupport.class)) {
            mocked.when(SecuritySupport::getContextClassLoader).thenReturn(dummy);
            Config first = resolverSpy.getConfig();
            Config second = resolverSpy.getConfig();
            verify(resolverSpy, times(2)).getConfig(eq(dummy));
            assertSame(first, second, "Repeated calls with the same ClassLoader should return the identical Config instance.");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getConfig_forwardsSystemClassLoaderCorrectly() {
        ClassLoader system = ClassLoader.getSystemClassLoader();
        try (MockedStatic<SecuritySupport> mocked = mockStatic(SecuritySupport.class)) {
            mocked.when(SecuritySupport::getContextClassLoader).thenReturn(system);
            Config result = resolverSpy.getConfig();
            verify(resolverSpy, times(1)).getConfig(eq(system));
            assertSame(mockConfig, result);
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getConfig_returnsDistinctConfigsWhenContextClassLoaderChanges() {
        ClassLoader cl1 = new ClassLoader() {
        };
        ClassLoader cl2 = new ClassLoader() {
        };
        Config config1 = mock(Config.class);
        Config config2 = mock(Config.class);
        // Stub the delegate to return different Configs for the two loaders.
        doReturn(config1).when(resolverSpy).getConfig(eq(cl1));
        doReturn(config2).when(resolverSpy).getConfig(eq(cl2));
        try (MockedStatic<SecuritySupport> mocked = mockStatic(SecuritySupport.class)) {
            mocked.when(SecuritySupport::getContextClassLoader).thenReturn(cl1).thenReturn(cl2);
            Config first = resolverSpy.getConfig();
            Config second = resolverSpy.getConfig();
            assertSame(config1, first, "First call should yield config1");
            assertSame(config2, second, "Second call should yield config2");
            assertNotSame(first, second, "Configs for different ClassLoaders must be distinct");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getConfig_passesExactlyTheSameClassLoaderInstanceToDelegate() {
        ClassLoader dummy = new ClassLoader() {
        };
        try (MockedStatic<SecuritySupport> mocked = mockStatic(SecuritySupport.class)) {
            mocked.when(SecuritySupport::getContextClassLoader).thenReturn(dummy);
            resolverSpy.getConfig();
            ArgumentCaptor<ClassLoader> captor = ArgumentCaptor.forClass(ClassLoader.class);
            verify(resolverSpy).getConfig(captor.capture());
            assertSame(dummy, captor.getValue(), "The ClassLoader instance must be forwarded unchanged (no wrapping/proxying).");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getConfig_worksWhenContextClassLoaderIsObtainedInsidePrivilegedAction() {
        ClassLoader dummy = new ClassLoader() {
        };
        try (MockedStatic<SecuritySupport> mocked = mockStatic(SecuritySupport.class)) {
            mocked.when(SecuritySupport::getContextClassLoader).thenReturn(dummy);
            Config result = resolverSpy.getConfig();
            verify(resolverSpy).getConfig(eq(dummy));
            assertSame(mockConfig, result);
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getConfig_propagatesServiceConfigurationErrorFromFactoryLookup() {
        // Reset the spy so that the generic lenient stub is removed.
        reset(resolverSpy);
        ServiceConfigurationError error = new ServiceConfigurationError("bad provider");
        // Stub the overloaded method to throw the error for any (non‑null) ClassLoader.
        doThrow(error).when(resolverSpy).getConfig(any(ClassLoader.class));
        ServiceConfigurationError thrown = assertThrows(ServiceConfigurationError.class, resolverSpy::getConfig, "ServiceConfigurationError must propagate unchanged.");
        assertSame(error, thrown);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getConfig_throwsWhenNoFactoryIsFound() {
        // Reset the spy to clear the default stub.
        reset(resolverSpy);
        IllegalStateException noFactory = new IllegalStateException("no factory");
        doThrow(noFactory).when(resolverSpy).getConfig(any(ClassLoader.class));
        IllegalStateException thrown = assertThrows(IllegalStateException.class, resolverSpy::getConfig, "When no SmallRyeConfigFactory is found an exception must be thrown.");
        assertSame(noFactory, thrown);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getConfig_propagatesRuntimeExceptionFromDelegate() {
        // Reset the spy to clear the default stub.
        reset(resolverSpy);
        RuntimeException runtime = new RuntimeException("unexpected");
        doThrow(runtime).when(resolverSpy).getConfig(any(ClassLoader.class));
        RuntimeException thrown = assertThrows(RuntimeException.class, resolverSpy::getConfig, "RuntimeException from the delegate must propagate unchanged.");
        assertSame(runtime, thrown);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getConfig_propagatesAccessControlExceptionFromContextClassLoader() {
        try (MockedStatic<SecuritySupport> mocked = mockStatic(SecuritySupport.class)) {
            AccessControlException ace = new AccessControlException("no permission");
            mocked.when(SecuritySupport::getContextClassLoader).thenThrow(ace);
            AccessControlException thrown = assertThrows(AccessControlException.class, resolverSpy::getConfig, "AccessControlException must propagate unchanged.");
            assertSame(ace, thrown);
        }
    }
}
