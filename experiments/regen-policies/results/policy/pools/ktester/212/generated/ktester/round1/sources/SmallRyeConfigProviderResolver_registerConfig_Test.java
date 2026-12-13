package io.smallrye.config;

import org.eclipse.microprofile.config.Config;
import org.junit.jupiter.api.*;
import java.net.URL;
import java.net.URLClassLoader;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigProviderResolver_registerConfig_Test {

    private SmallRyeConfigProviderResolver resolver;

    /**
     * Simple holder for parameterized test arguments.
     */
    private static class ArgumentsHolder {

        final Config config;

        final ClassLoader classLoader;

        final boolean expectException;

        ArgumentsHolder(Config config, ClassLoader classLoader, boolean expectException) {
            this.config = config;
            this.classLoader = classLoader;
            this.expectException = expectException;
        }

        @Override
        public String toString() {
            return "config=" + config + ", classLoader=" + classLoader + ", expectException=" + expectException;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh resolver for every test to avoid cross‑test contamination.
        resolver = new SmallRyeConfigProviderResolver();
    }

    @AfterEach
    void teardownAfterEach() {
        // The resolver does not hold external resources that need explicit cleanup.
        resolver = null;
    }

    /**
     * Provides arguments for the {@code registerConfig_duplicateWithNullClassLoader}
     * scenario – first a successful registration with a null loader, then a duplicate.
     */
    private static Stream<ArgumentsHolder> duplicateNullClassLoaderProvider() {
        Config first = mock(Config.class);
        Config second = mock(Config.class);
        return Stream.of(// first registration – no exception
        new ArgumentsHolder(first, null, false), // second registration – expect exception
        new ArgumentsHolder(second, null, true));
    }

    /**
     * Retrieves the internal map key (the effective ClassLoader) for a given Config
     * using reflection. This is only used in the null‑ClassLoader test to assert that
     * the resolver stored the config under the resolved real ClassLoader.
     */
    private ClassLoader getInternalKeyForConfig(Config config) {
        try {
            var field = SmallRyeConfigProviderResolver.class.getDeclaredField("configsForClassLoader");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            var map = (java.util.Map<ClassLoader, Config>) field.get(resolver);
            for (var entry : map.entrySet()) {
                if (entry.getValue() == config) {
                    return entry.getKey();
                }
            }
            fail("Config not found in internal map");
            // unreachable
            return null;
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void registerConfig_nullConfig_throwsException() {
        // given
        Config nullConfig = null;
        ClassLoader anyClassLoader = Thread.currentThread().getContextClassLoader();
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> resolver.registerConfig(nullConfig, anyClassLoader));
        // The exact exception type is defined inside ConfigMessages; we only assert that an exception is raised.
        assertNotNull(thrown.getMessage());
    }

    @Test
    void registerConfig_successful_thenGetConfigReturnsSameInstance() {
        // given
        Config config = mock(Config.class);
        ClassLoader classLoader = new URLClassLoader(new URL[0]);
        // when
        resolver.registerConfig(config, classLoader);
        // then
        Config retrieved = resolver.getConfig(classLoader);
        assertSame(config, retrieved, "The Config retrieved should be the same instance that was registered");
    }

    @Test
    void registerConfig_duplicateRegistration_throwsException() {
        // given
        Config firstConfig = mock(Config.class);
        Config secondConfig = mock(Config.class);
        ClassLoader classLoader = new URLClassLoader(new URL[0]);
        // first registration succeeds
        resolver.registerConfig(firstConfig, classLoader);
        // when / then – second registration for the same ClassLoader must fail
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> resolver.registerConfig(secondConfig, classLoader));
        assertNotNull(thrown.getMessage());
    }

    @Test
    void registerConfig_nullClassLoader_successful() {
        Config config = mock(Config.class);
        ClassLoader real = SmallRyeConfigProviderResolver.getRealClassLoader(null);
        resolver.registerConfig(config, null);
        Config retrieved = resolver.getConfig(null);
        assertSame(config, retrieved, "Config retrieved with null ClassLoader should be the one registered");
        // additionally verify that the internal map key is the resolved real class loader
        assertSame(real, getInternalKeyForConfig(config), "Internal map should store the config under the resolved real ClassLoader");
    }

    @Test
    void registerConfig_duplicateNullClassLoader_throwsException() {
        Config first = mock(Config.class);
        Config second = mock(Config.class);
        resolver.registerConfig(first, null);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> resolver.registerConfig(second, null));
        assertNotNull(thrown.getMessage(), "Duplicate registration with null ClassLoader must raise an exception");
    }

    @Test
    void registerConfig_successfulDifferentClassLoaders() {
        Config configA = mock(Config.class);
        Config configB = mock(Config.class);
        ClassLoader loaderA = new URLClassLoader(new URL[0]);
        ClassLoader loaderB = new URLClassLoader(new URL[0]);
        resolver.registerConfig(configA, loaderA);
        resolver.registerConfig(configB, loaderB);
        assertSame(configA, resolver.getConfig(loaderA), "Config A should be returned for loaderA");
        assertSame(configB, resolver.getConfig(loaderB), "Config B should be returned for loaderB");
    }

    @Test
    void registerConfig_reuseConfigDifferentLoader() {
        Config shared = mock(Config.class);
        ClassLoader loaderA = new URLClassLoader(new URL[0]);
        ClassLoader loaderB = new URLClassLoader(new URL[0]);
        resolver.registerConfig(shared, loaderA);
        resolver.registerConfig(shared, loaderB);
        assertSame(shared, resolver.getConfig(loaderA));
        assertSame(shared, resolver.getConfig(loaderB));
    }

    @Test
    void registerConfig_afterRelease_allowsNewRegistration() {
        Config first = mock(Config.class);
        Config second = mock(Config.class);
        ClassLoader loader = new URLClassLoader(new URL[0]);
        resolver.registerConfig(first, loader);
        // release the first configuration
        resolver.releaseConfig(loader);
        // now a new registration must succeed
        assertDoesNotThrow(() -> resolver.registerConfig(second, loader), "Registration after release should not throw");
        assertSame(second, resolver.getConfig(loader), "After release, the newly registered Config must be returned");
    }

    @ParameterizedTest(name = "[{index}] duplicateNullClassLoader – expectException={2}")
    @MethodSource("duplicateNullClassLoaderProvider")
    void registerConfig_duplicateWithNullClassLoader(ArgumentsHolder holder) {
        if (!holder.expectException) {
            assertDoesNotThrow(() -> resolver.registerConfig(holder.config, holder.classLoader));
        } else {
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> resolver.registerConfig(holder.config, holder.classLoader));
            assertNotNull(thrown.getMessage());
        }
    }
}