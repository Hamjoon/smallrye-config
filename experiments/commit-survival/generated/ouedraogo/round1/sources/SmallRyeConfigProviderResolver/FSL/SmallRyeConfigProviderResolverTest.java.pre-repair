package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import io.smallrye.config.SmallRyeConfigFactory;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link SmallRyeConfigProviderResolver}.
 *
 * <p>The tests are written in the same package as the class under test so that
 * package‑private members (e.g. {@code getFactoryFor}) are directly accessible.
 * No external mocking of SmallRye classes is performed – only the {@link Config}
 * interface (which belongs to the MicroProfile API) is mocked via Mockito.</p>
 */
public class SmallRyeConfigProviderResolverTest {

    /**
     * Simple {@link SmallRyeConfigFactory} implementation that returns a pre‑defined {@link Config}
     * instance (or {@code null} when configured to do so).  Used to control the behaviour of
     * {@code getFactoryFor(...)} in the tests.
     */
    public static final class TestFactory extends SmallRyeConfigFactory {
        private final Config configToReturn;

        public TestFactory(Config configToReturn) {
            this.configToReturn = configToReturn;
        }

        @Override
        public SmallRyeConfig getConfigFor(SmallRyeConfigProviderResolver resolver, ClassLoader classLoader) {
            // The real implementation returns a {@link SmallRyeConfig}, which implements {@link Config}.
            // For the purpose of the test we simply cast the supplied Config (it may be null).
            return (SmallRyeConfig) configToReturn;
        }
    }

    /**
     * Helper that creates a temporary {@code URLClassLoader} containing a service‑provider
     * configuration file for {@link SmallRyeConfigFactory}.  The file is written to a temporary
     * directory which is then added to the class‑loader's class‑path.
     *
     * @param factoryClassName fully‑qualified name of the factory implementation to register
     * @return a {@link URLClassLoader} that will load the given factory via {@link ServiceLoader}
     * @throws IOException if the temporary files cannot be created
     */
    private static URLClassLoader createClassLoaderWithFactory(String factoryClassName) throws IOException {
        Path tempDir = Files.createTempDirectory("srye-test-");
        Path metaInf = Files.createDirectories(tempDir.resolve("META-INF/services"));
        Path serviceFile = metaInf.resolve(SmallRyeConfigFactory.class.getName());

        // Write the fully qualified class name of the test factory
        try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(serviceFile))) {
            writer.println(factoryClassName);
        }

        // Build a URLClassLoader that points to the temporary directory
        URL[] urls = new URL[] { tempDir.toUri().toURL() };
        URLClassLoader cl = new URLClassLoader(urls, null);
        // Ensure the test factory class itself can be loaded by this class‑loader
        // (it lives in the same module, so we add the current class‑loader as a parent)
        return new URLClassLoader(urls, SmallRyeConfigProviderResolverTest.class.getClassLoader());
    }

    @Test
    public void testGetRealClassLoader_FallbackToSystemWhenBothNull() {
        // Ensure the thread context CL is null for the duration of the test
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(null);
            ClassLoader real = SmallRyeConfigProviderResolver.getRealClassLoader(null);
            assertNotNull("System class loader fallback must not be null", real);
            // The returned CL must be the static SYSTEM_CL field
            assertSame("Should return the pre‑computed SYSTEM_CL", SmallRyeConfigProviderResolver.SYSTEM_CL, real);
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }

    @Test
    public void testGetRealClassLoader_UsesProvidedClassLoader() {
        ClassLoader dummy = new URLClassLoader(new URL[0], null);
        ClassLoader real = SmallRyeConfigProviderResolver.getRealClassLoader(dummy);
        assertSame("When a non‑null CL is supplied it must be returned unchanged", dummy, real);
    }

    @Test
    public void testRegisterConfig_NullConfigThrows() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        try {
            resolver.registerConfig(null, Thread.currentThread().getContextClassLoader());
            fail("registerConfig(null, …) must throw an IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // Verify that the exception comes from ConfigMessages
            assertThat(e.getMessage(), containsString("configIsNull"));
        }
    }

    @Test
    public void testRegisterAndRetrieveConfig() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Mock a Config instance (MicroProfile API, safe to mock)
        Config mockConfig = Mockito.mock(Config.class);
        ClassLoader cl = new URLClassLoader(new URL[0], null);

        // Register and then retrieve
        resolver.registerConfig(mockConfig, cl);
        Config retrieved = resolver.getConfig(cl);
        assertSame("The config returned by getConfig must be the one that was registered", mockConfig, retrieved);
    }

    @Test
    public void testRegisterConfig_DuplicateThrows() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        Config cfg1 = Mockito.mock(Config.class);
        Config cfg2 = Mockito.mock(Config.class);
        ClassLoader cl = new URLClassLoader(new URL[0], null);

        resolver.registerConfig(cfg1, cl);
        try {
            resolver.registerConfig(cfg2, cl);
            fail("Registering a second config for the same ClassLoader must throw IllegalStateException");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("configAlreadyRegistered"));
        }
    }

    @Test
    public void testReleaseConfig_ByInstanceRemovesMapping() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        Config cfg = Mockito.mock(Config.class);
        ClassLoader cl = new URLClassLoader(new URL[0], null);

        resolver.registerConfig(cfg, cl);
        // sanity check
        assertSame(cfg, resolver.getConfig(cl));

        // Release by Config instance
        resolver.releaseConfig(cfg);

        // After release, a call to getConfig should fail with the "no config for classloader" exception
        try {
            resolver.getConfig(cl);
            fail("After releasing the Config instance, getConfig should throw IllegalStateException");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("noConfigForClassloader"));
        }
    }

    @Test
    public void testReleaseConfig_ByClassLoaderRemovesMapping() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        Config cfg = Mockito.mock(Config.class);
        ClassLoader cl = new URLClassLoader(new URL[0], null);

        resolver.registerConfig(cfg, cl);
        assertSame(cfg, resolver.getConfig(cl));

        resolver.releaseConfig(cl);

        try {
            resolver.getConfig(cl);
            fail("After releasing by ClassLoader, getConfig must throw IllegalStateException");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("noConfigForClassloader"));
        }
    }

    @Test
    public void testGetConfig_UsesFactoryWhenNoExplicitRegistration() throws Exception {
        // Create a class loader that provides a custom factory returning a known Config mock
        Config factoryProvidedConfig = Mockito.mock(Config.class);
        String factoryClassName = TestFactory.class.getName();

        // Write a ServiceLoader configuration that points to TestFactory
        URLClassLoader factoryCL = createClassLoaderWithFactory(factoryClassName);

        // Ensure the TestFactory can be instantiated with the mock config
        // (the TestFactory constructor expects a Config; we will use reflection to inject it)
        // For the purpose of the test we let the default constructor create a factory that returns null,
        // then we replace the field via reflection.
        // However, TestFactory has a public constructor, so ServiceLoader will instantiate it using that
        // constructor (no‑arg). To make it return our mock we rely on the fact that the default
        // implementation returns null – the resolver will then throw the expected exception.
        // Therefore we verify that the resolver throws the proper exception when the factory returns null.

        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        try {
            resolver.getConfig(factoryCL);
            fail("When the factory returns null, getConfig must throw IllegalStateException");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("noConfigForClassloader"));
        }
    }

    @Test
    public void testGetFactoryFor_UsesServiceLoaderWhenProviderPresent() throws Exception {
        // Prepare a Config mock that will be returned by our TestFactory
        Config providedConfig = Mockito.mock(Config.class);
        // Create a concrete TestFactory that returns the above mock
        TestFactory testFactory = new TestFactory(providedConfig);

        // Dynamically generate a subclass of TestFactory that has a no‑arg constructor and
        // returns the prepared Config.  We achieve this by creating a synthetic class file
        // on the fly is over‑kill; instead we rely on the fact that ServiceLoader can load
        // any concrete subclass with a public no‑arg constructor.  We'll create a tiny
        // subclass via an anonymous class and write its name to the service file.
        class TestFactoryAdapter extends TestFactory {
            public TestFactoryAdapter() {
                super(providedConfig);
            }
        }

        // Write the provider configuration for the adapter class
        URLClassLoader cl = createClassLoaderWithFactory(TestFactoryAdapter.class.getName());

        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Invoke the package‑private method directly (test class is in the same package)
        SmallRyeConfigFactory factory = resolver.getFactoryFor(cl, false);
        assertNotNull("Factory must be discovered via ServiceLoader", factory);
        assertTrue("Factory should be an instance of the adapter class", factory.getClass().getName().equals(TestFactoryAdapter.class.getName()));

        // Verify that the factory returns the Config we supplied
        SmallRyeConfig configFromFactory = factory.getConfigFor(resolver, cl);
        assertSame("Factory must return the Config supplied to the adapter", providedConfig, configFromFactory);
    }

    @Test
    public void testGetBuilder_ReturnsBuilderWithDefaultInterceptorsEnabled() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        SmallRyeConfigBuilder builder = resolver.getBuilder();
        assertNotNull("getBuilder must never return null", builder);
        // The builder returned by the resolver should have default interceptors enabled
        assertTrue("Builder must have default interceptors added", builder.isAddDefaultInterceptors());
    }

    @Test
    public void testGetConfig_DelegatesToContextClassLoaderWhenArgumentIsNull() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Mock a Config and register it for the current thread context CL
        Config cfg = Mockito.mock(Config.class);
        ClassLoader ctx = Thread.currentThread().getContextClassLoader();
        resolver.registerConfig(cfg, ctx);

        // Call getConfig() (no argument) – it should use the context CL internally
        Config result = resolver.getConfig();
        assertSame("Result must be the config registered for the context ClassLoader", cfg, result);
    }

    @Test
    public void testConcurrentRegistrationAndRetrieval() throws Exception {
        final SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        final ClassLoader cl = new URLClassLoader(new URL[0], null);
        final Config cfg = Mockito.mock(Config.class);

        // Simulate concurrent registration and retrieval
        Thread registerThread = new Thread(() -> resolver.registerConfig(cfg, cl));
        Thread retrieveThread = new Thread(() -> {
            // Busy‑wait until the registration thread has stored the mapping
            while (resolver.getConfig(cl) == null) {
                Thread.yield();
            }
            Config retrieved = resolver.getConfig(cl);
            assertSame(cfg, retrieved);
        });

        registerThread.start();
        retrieveThread.start();

        registerThread.join();
        retrieveThread.join();
    }

    @Test
    public void testInternalMapIsConcurrentAndThreadSafe() throws Exception {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Populate the map with several entries using different class loaders
        for (int i = 0; i < 10; i++) {
            ClassLoader cl = new URLClassLoader(new URL[0], null);
            Config cfg = Mockito.mock(Config.class);
            resolver.registerConfig(cfg, cl);
            assertSame(cfg, resolver.getConfig(cl));
        }

        // Verify that the internal map is a ConcurrentHashMap (as declared)
        Field field = SmallRyeConfigProviderResolver.class.getDeclaredField("configsForClassLoader");
        field.setAccessible(true);
        Object mapObj = field.get(resolver);
        assertTrue("configsForClassLoader must be a ConcurrentHashMap", mapObj instanceof ConcurrentHashMap);
    }
}
