package io.smallrye.config;

import org.eclipse.microprofile.config.Config;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class SmallRyeConfigProviderResolver_registerConfig_Test {

    private SmallRyeConfigProviderResolver resolver;

    private Config mockConfig;

    private ClassLoader testClassLoader;

    @BeforeEach
    void setupBeforeEach() {
        resolver = new SmallRyeConfigProviderResolver();
        mockConfig = mock(Config.class);
        // Use the current thread's context class loader as a deterministic test class loader
        testClassLoader = Thread.currentThread().getContextClassLoader();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the resolver does not keep state between tests
        // releaseConfig clears the entry for the test class loader if it was registered
        try {
            resolver.releaseConfig(testClassLoader);
        } catch (Exception ignored) {
            // ignore – the config may not have been registered in the test
        }
    }

    private static Stream<Arguments> provideSuccessfulRegistration() {
        Config mockConfig1 = mock(Config.class);
        ClassLoader customClassLoader = new ClassLoader() {
        };
        return Stream.of(Arguments.of(mockConfig1, customClassLoader));
    }

    private static Stream<Arguments> provideNullConfig() {
        ClassLoader customClassLoader = new ClassLoader() {
        };
        return Stream.of(Arguments.of(null, customClassLoader));
    }

    private static Stream<Arguments> provideDuplicateRegistration() {
        Config mockConfig1 = mock(Config.class);
        Config mockConfig2 = mock(Config.class);
        ClassLoader customClassLoader = new ClassLoader() {
        };
        return Stream.of(Arguments.of(mockConfig1, mockConfig2, customClassLoader));
    }

    @Test
    void registerConfig_nullConfig_throwsException() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            resolver.registerConfig(null, testClassLoader);
        });
        // The exact message is provided by ConfigMessages; we only verify that an exception is thrown
        assertNotNull(thrown.getMessage());
    }

    @Test
    void registerConfig_alreadyRegistered_throwsException() {
        // First registration should succeed
        resolver.registerConfig(mockConfig, testClassLoader);
        // Second registration with a different config instance should fail
        Config anotherMock = mock(Config.class);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> {
            resolver.registerConfig(anotherMock, testClassLoader);
        });
        assertNotNull(thrown.getMessage());
    }

    @Test
    void registerConfig_successful_registration() {
        resolver.registerConfig(mockConfig, testClassLoader);
        // The resolver should now return the same config for the given class loader
        Config retrieved = resolver.getConfig(testClassLoader);
        assertSame(mockConfig, retrieved, "The config retrieved should be the one that was registered");
    }

    /**
     * Successful registration with a custom (non‑null) class loader.
     */
    @ParameterizedTest(name = "[{index}] registerConfig with custom ClassLoader")
    @MethodSource("provideSuccessfulRegistration")
    void testRegisterConfig_SuccessfulRegistration(Config config, ClassLoader classLoader) {
        // Act
        resolver.registerConfig(config, classLoader);
        // Assert – the same config must be returned for the exact class loader used
        Config retrieved = resolver.getConfig(classLoader);
        assertSame(config, retrieved, "Config should be stored and retrievable with the same ClassLoader");
    }

    /**
     * Registering a {@code null} config must throw the exception defined by {@code ConfigMessages.msg.configIsNull()}.
     */
    @ParameterizedTest(name = "[{index}] registerConfig null Config throws")
    @MethodSource("provideNullConfig")
    void testRegisterConfig_NullConfig_ThrowsException(Config config, ClassLoader classLoader) {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            resolver.registerConfig(config, classLoader);
        });
        assertNotNull(thrown.getMessage(), "Exception message should be provided by ConfigMessages");
    }

    /**
     * Duplicate registration for the same class loader must raise the
     * {@code ConfigMessages.msg.configAlreadyRegistered()} exception.
     */
    @ParameterizedTest(name = "[{index}] duplicate registration throws")
    @MethodSource("provideDuplicateRegistration")
    void testRegisterConfig_DuplicateRegistration_ThrowsException(Config firstConfig, Config secondConfig, ClassLoader classLoader) {
        // First registration succeeds
        resolver.registerConfig(firstConfig, classLoader);
        // Second registration must fail
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> {
            resolver.registerConfig(secondConfig, classLoader);
        });
        assertNotNull(thrown.getMessage(), "Exception message should be provided by ConfigMessages");
    }

    /**
     * When the supplied {@code ClassLoader} argument is {@code null},
     * {@code registerConfig} must resolve the real class loader via {@code getRealClassLoader(null)}
     * and store the mapping under that loader.
     */
    @Test
    void testRegisterConfig_NullClassLoader_UsesRealClassLoader() throws Exception {
        // Arrange
        Config config = mock(Config.class);
        // The real class loader is whatever {@code getRealClassLoader(null)} returns.
        // Since the method is package‑private static we invoke it via reflection.
        ClassLoader realClassLoader = (ClassLoader) SmallRyeConfigProviderResolver.class.getDeclaredMethod("getRealClassLoader", ClassLoader.class).invoke(null, (ClassLoader) null);
        // Act
        resolver.registerConfig(config, null);
        // Assert – the config must be retrievable with the resolved real class loader
        Config retrieved = resolver.getConfig(realClassLoader);
        assertSame(config, retrieved, "Config should be stored under the real ClassLoader when null is supplied");
    }
}
