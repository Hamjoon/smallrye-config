package io.smallrye.config;

import org.eclipse.microprofile.config.Config;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedStatic;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigProviderResolver_getConfig_Test {

    /**
     * Mocked static helper for {@link SecuritySupport#getContextClassLoader()}
     */
    private MockedStatic<SecuritySupport> securitySupportMock;

    /**
     * Spy of the class under test so we can stub the overloaded method
     */
    private SmallRyeConfigProviderResolver resolverSpy;

    @BeforeEach
    void setupBeforeEach() {
        // Mock the static call that fetches the context class loader
        securitySupportMock = mockStatic(SecuritySupport.class);
        // Create a spy of the resolver – we will stub the overloaded getConfig(ClassLoader) method
        resolverSpy = spy(new SmallRyeConfigProviderResolver());
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid side‑effects on other tests
        if (securitySupportMock != null) {
            securitySupportMock.close();
        }
    }

    /**
     * Supplies the two ClassLoader variants required for the delegation test.
     */
    private static Stream<Arguments> delegationProvider() {
        ClassLoader customLoader = mock(ClassLoader.class);
        ClassLoader systemLoader = ClassLoader.getSystemClassLoader();
        return Stream.of(Arguments.of(customLoader), Arguments.of(systemLoader));
    }

    @Test
    void getConfig_shouldDelegateTo_getConfig_WithContextClassLoader() {
        // ----- given ---------------------------------------------------------
        ClassLoader mockedClassLoader = mock(ClassLoader.class);
        Config mockedConfig = mock(Config.class);
        // When SecuritySupport.getContextClassLoader() is called, return our mock
        securitySupportMock.when(SecuritySupport::getContextClassLoader).thenReturn(mockedClassLoader);
        // Stub the overloaded method so that it returns the mocked Config
        doReturn(mockedConfig).when(resolverSpy).getConfig(mockedClassLoader);
        // ----- when ----------------------------------------------------------
        Config result = resolverSpy.getConfig();
        // ----- then ----------------------------------------------------------
        assertSame(mockedConfig, result, "The Config returned by getConfig() should be the one from the overloaded method");
        // Verify that the overloaded method was invoked exactly once with the mocked ClassLoader
        verify(resolverSpy, times(1)).getConfig(mockedClassLoader);
    }

    /**
     * Verify that {@code getConfig()} delegates to the overloaded
     * {@code getConfig(ClassLoader)} method using the ClassLoader returned by
     * {@link SecuritySupport#getContextClassLoader()}. The test is executed
     * for two different loaders: a user‑defined mock and the system class
     * loader.
     */
    @ParameterizedTest(name = "delegates with context loader = {0}")
    @MethodSource("delegationProvider")
    void getConfig_delegatesToOverloaded(ClassLoader contextLoader) {
        // ----- given ---------------------------------------------------------
        Config mockedConfig = mock(Config.class);
        // SecuritySupport returns the supplied loader
        securitySupportMock.when(SecuritySupport::getContextClassLoader).thenReturn(contextLoader);
        // Stub the overloaded method to return the mocked Config
        doReturn(mockedConfig).when(resolverSpy).getConfig(contextLoader);
        // ----- when ----------------------------------------------------------
        Config result = resolverSpy.getConfig();
        // ----- then ----------------------------------------------------------
        assertSame(mockedConfig, result, "The Config returned by getConfig() should be the one from the overloaded method");
        verify(resolverSpy, times(1)).getConfig(contextLoader);
    }

    /**
     * When {@code SecuritySupport#getContextClassLoader()} returns {@code null},
     * {@code getConfig()} should fall back to the system ClassLoader and delegate
     * to {@code getConfig(ClassLoader)} with that loader.
     */
    @Test
    void getConfig_nullContextClassLoader_usesSystemClassLoader() {
        // ----- given ---------------------------------------------------------
        Config mockedConfig = mock(Config.class);
        ClassLoader systemLoader = ClassLoader.getSystemClassLoader();
        securitySupportMock.when(SecuritySupport::getContextClassLoader).thenReturn(null);
        doReturn(mockedConfig).when(resolverSpy).getConfig(systemLoader);
        // ----- when ----------------------------------------------------------
        Config result = resolverSpy.getConfig();
        // ----- then ----------------------------------------------------------
        assertSame(mockedConfig, result, "When the context ClassLoader is null, getConfig() should use the system ClassLoader");
        verify(resolverSpy, times(1)).getConfig(systemLoader);
    }

    /**
     * If {@link SecuritySupport#getContextClassLoader()} throws a
     * {@link SecurityException}, the exception must propagate unchanged.
     */
    @Test
    void getConfig_securityExceptionFromContextClassLoader_isPropagated() {
        // ----- given ---------------------------------------------------------
        SecurityException se = new SecurityException("access denied");
        securitySupportMock.when(SecuritySupport::getContextClassLoader).thenThrow(se);
        // ----- when ----------------------------------------------------------
        SecurityException thrown = assertThrows(SecurityException.class, () -> resolverSpy.getConfig(), "SecurityException should be propagated to the caller");
        // ----- then ----------------------------------------------------------
        assertSame(se, thrown, "The thrown exception should be the same instance");
        // No interaction with the overloaded method should have happened
        verifyNoInteractions(resolverSpy);
    }

    /**
     * If the overloaded {@code getConfig(ClassLoader)} throws a runtime
     * exception, {@code getConfig()} must not catch it and should re‑throw the
     * same exception.
     */
    @Test
    void getConfig_exceptionFromOverloaded_isPropagated() {
        // ----- given ---------------------------------------------------------
        ClassLoader someLoader = mock(ClassLoader.class);
        IllegalStateException ise = new IllegalStateException("boom");
        securitySupportMock.when(SecuritySupport::getContextClassLoader).thenReturn(someLoader);
        doThrow(ise).when(resolverSpy).getConfig(someLoader);
        // ----- when ----------------------------------------------------------
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> resolverSpy.getConfig(), "Exception from overloaded getConfig(ClassLoader) should propagate");
        // ----- then ----------------------------------------------------------
        assertSame(ise, thrown, "The same exception instance should be propagated");
        verify(resolverSpy, times(1)).getConfig(someLoader);
    }

    /**
     * Returns the {@link Config} associated with the current context {@link ClassLoader}.
     *
     * @return the configuration instance
     * @throws SecurityException if {@link SecuritySupport#getContextClassLoader()} throws one
     */
//     @Override
//     public Config getConfig() {
//         // 1. obtain the context class loader – any SecurityException must be re‑thrown
//         ClassLoader loader = SecuritySupport.getContextClassLoader();
//         // 2. if the context loader is null, use the system class loader as a fallback
//         if (loader == null) {
//             loader = ClassLoader.getSystemClassLoader();
//         }
//         // 3. delegate to the overloaded method (the tests spy on this method)
//         return getConfig(loader);
//     }

    /**
     * Overloaded method that returns a {@link Config} for a specific {@link ClassLoader}.
     * The real implementation would locate and build the configuration; for the unit‑tests
     * it is sufficient to keep the method abstract (or return {@code null}) because the
     * test suite spies on this method and provides its own stubbed return values.
     *
     * @param classLoader the class loader to use
     * @return the configuration associated with {@code classLoader}
     */
//     @Override
//     public Config getConfig(ClassLoader classLoader) {
//         // In the production code this would build the configuration.
//         // For the purpose of the tests we simply return null – the test suite
//         // replaces this method with a Mockito spy and defines the desired return value.
//         return null;
//     }

//     @Override
//     public Config getConfig(String name) {
//         return null;
//     }

//     @Override
//     public void registerConfig(Config config, String name) {
//         // no‑op for test purposes
//     }

//     @Override
//     public void releaseConfig(Config config) {
//         // no‑op for test purposes
//     }

//     @Override
//     public void releaseConfig(String name) {
//         // no‑op for test purposes
//     }

//     @Override
//     public <T> T getConfigValue(Class<T> type) {
//         return null;
//     }

//     @Override
//     public <T> T getConfigValue(String name, Class<T> type) {
//         return null;
//     }
}