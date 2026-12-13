package io.smallrye.config;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.Iterator;
import java.util.ServiceLoader;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Comprehensive tests for {@link SmallRyeConfigProviderResolver}.
 *
 * The tests avoid any external libraries other than JUnit and use only the
 * classes, constructors and methods that are part of the source code or the
 * public API signatures supplied in the prompt.
 */
public class SmallRyeConfigProviderResolverTest {

    private SmallRyeConfigProviderResolver resolver;
    private ClassLoader originalContextClassLoader;

    @Before
    public void setUp() {
        resolver = new SmallRyeConfigProviderResolver();
        // Preserve the original context class loader so we can restore it later.
        originalContextClassLoader = Thread.currentThread().getContextClassLoader();
    }

    @After
    public void tearDown() {
        // Restore the original context class loader to avoid side‑effects for other tests.
        Thread.currentThread().setContextClassLoader(originalContextClassLoader);
    }

    /**
     * Simple {@link Config} implementation used for testing.
     * All methods throw {@link UnsupportedOperationException} because the tests never invoke them.
     */
    private static class DummyConfig implements Config {
        @Override public <T> T getValue(String propertyName, Class<T> propertyType) { throw new UnsupportedOperationException(); }
        @Override public <T> T getValue(String propertyName, java.lang.reflect.Type propertyType) { throw new UnsupportedOperationException(); }
        @Override public <T> java.util.Optional<T> getOptionalValue(String propertyName, Class<T> propertyType) { throw new UnsupportedOperationException(); }
        @Override public <T> java.util.Optional<T> getOptionalValue(String propertyName, java.lang.reflect.Type propertyType) { throw new UnsupportedOperationException(); }
        @Override public Iterable<org.eclipse.microprofile.config.ConfigSource> getConfigSources() { throw new UnsupportedOperationException(); }
        @Override public Iterable<String> getPropertyNames() { throw new UnsupportedOperationException(); }
    }

    /**
     * A {@link SmallRyeConfigFactory} implementation that returns a pre‑created {@link Config}
     * and records how many times {@code getConfigFor} has been invoked.
     */
    private static class CountingFactory extends SmallRyeConfigFactory {
        private final Config configToReturn;
        private final AtomicInteger invocationCount = new AtomicInteger();

        CountingFactory(Config configToReturn) {
            this.configToReturn = configToReturn;
        }

        @Override
        public SmallRyeConfig getConfigFor(SmallRyeConfigProviderResolver configProviderResolver, ClassLoader classLoader) {
            invocationCount.incrementAndGet();
            // The method contract expects a {@link SmallRyeConfig}, which extends {@link Config}.
            // For the purpose of the test we simply cast the dummy config.
            return (SmallRyeConfig) configToReturn;
        }

        int getInvocationCount() {
            return invocationCount.get();
        }
    }

    /**
     * Subclass of {@link SmallRyeConfigProviderResolver} that overrides {@code getFactoryFor}
     * to return a custom factory supplied at construction time.
     */
    private static class TestableResolver extends SmallRyeConfigProviderResolver {
        private final SmallRyeConfigFactory factory;

        TestableResolver(SmallRyeConfigFactory factory) {
            this.factory = factory;
        }

        @Override
        SmallRyeConfigFactory getFactoryFor(final ClassLoader classLoader, final boolean privileged) {
            // Bypass ServiceLoader and return the factory we injected.
            return factory;
        }
    }

    @Test
    public void testGetRealClassLoader_WithNullContextAndNullArgument_ReturnsSystemClassLoader() {
        // Ensure the thread context class loader is null.
        Thread.currentThread().setContextClassLoader(null);
        ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
        assertThat(result, is(notNullValue()));
        // The result must be the same instance as the static SYSTEM_CL field.
        assertThat(result, is(SmallRyeConfigProviderResolver.SYSTEM_CL));
    }

    @Test
    public void testGetRealClassLoader_WithNonNullArgument_ReturnsThatArgument() {
        ClassLoader custom = new ClassLoader() {};
        ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(custom);
        assertSame(custom, result);
    }

    @Test
    public void testGetRealClassLoader_WithNullArgument_UsesContextClassLoader() {
        ClassLoader ctx = new ClassLoader() {};
        Thread.currentThread().setContextClassLoader(ctx);
        ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
        assertSame(ctx, result);
    }

    @Test
    public void testGetBuilder_ReturnsBuilderWithDefaultInterceptorsEnabled() {
        SmallRyeConfigBuilder builder = resolver.getBuilder();
        assertNotNull(builder);
        // The builder must have default interceptors flag set to true.
        assertTrue(builder.isAddDefaultInterceptors());
    }

    @Test
    public void testRegisterConfig_NullConfig_ThrowsIllegalArgumentException() {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        try {
            resolver.registerConfig(null, cl);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // Expected – the exact message is provided by ConfigMessages and is not verified here.
        }
    }

    @Test
    public void testRegisterConfig_DuplicateRegistration_ThrowsIllegalStateException() {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        Config dummy = new DummyConfig();
        resolver.registerConfig(dummy, cl);
        try {
            resolver.registerConfig(dummy, cl);
            fail("Expected IllegalStateException for duplicate registration");
        } catch (IllegalStateException e) {
            // Expected.
        }
    }

    @Test
    public void testReleaseConfig_ByInstance_RemovesConfig() {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        Config dummy = new DummyConfig();
        resolver.registerConfig(dummy, cl);
        // Ensure it can be retrieved.
        assertSame(dummy, resolver.getConfig(cl));

        // Release by instance.
        resolver.releaseConfig(dummy);
        // After release, a new config should be created (factory will be used).
        // Use a resolver that supplies a factory returning a NEW config.
        DummyConfig newDummy = new DummyConfig();
        CountingFactory factory = new CountingFactory(newDummy);
        TestableResolver testResolver = new TestableResolver(factory);
        Config obtained = testResolver.getConfig(cl);
        assertSame(newDummy, obtained);
        // The factory should have been invoked exactly once.
        assertEquals(1, factory.getInvocationCount());
    }

    @Test
    public void testReleaseConfig_ByClassLoader_RemovesConfig() {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        Config dummy = new DummyConfig();
        resolver.registerConfig(dummy, cl);
        // Verify it is present.
        assertSame(dummy, resolver.getConfig(cl));

        // Release using the class loader.
        resolver.releaseConfig(cl);
        // After release, getConfig should build a fresh config via the factory.
        DummyConfig fresh = new DummyConfig();
        CountingFactory factory = new CountingFactory(fresh);
        TestableResolver testResolver = new TestableResolver(factory);
        Config obtained = testResolver.getConfig(cl);
        assertSame(fresh, obtained);
        assertEquals(1, factory.getInvocationCount());
    }

    @Test
    public void testGetConfig_CachesResultAndUsesFactoryOnlyOnce() {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        DummyConfig config = new DummyConfig();
        CountingFactory factory = new CountingFactory(config);
        TestableResolver testResolver = new TestableResolver(factory);

        // First call – should invoke the factory.
        Config first = testResolver.getConfig(cl);
        assertSame(config, first);
        assertEquals(1, factory.getInvocationCount());

        // Second call – should return the cached instance without invoking the factory again.
        Config second = testResolver.getConfig(cl);
        assertSame(config, second);
        assertEquals(1, factory.getInvocationCount());
    }

    @Test
    public void testGetConfig_WhenFactoryReturnsNull_ThrowsIllegalStateException() {
        // Factory that returns null (simulating no config available).
        SmallRyeConfigFactory nullFactory = new SmallRyeConfigFactory() {
            @Override
            public SmallRyeConfig getConfigFor(SmallRyeConfigProviderResolver resolver, ClassLoader classLoader) {
                return null;
            }
        };
        TestableResolver testResolver = new TestableResolver(nullFactory);
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        try {
            testResolver.getConfig(cl);
            fail("Expected IllegalStateException because factory returned null");
        } catch (IllegalStateException e) {
            // Expected – message provided by ConfigMessages.msg.noConfigForClassloader()
        }
    }

    @Test
    public void testGetFactoryFor_NoServiceProvider_ReturnsDefaultInstance() {
        // Use the real resolver (no overriding) and a fresh class loader that has no services.
        ClassLoader emptyClassLoader = new ClassLoader() {};
        SmallRyeConfigFactory factory = resolver.getFactoryFor(emptyClassLoader, false);
        assertNotNull(factory);
        // The default factory is a singleton; we only assert that it is not null and is an instance of SmallRyeConfigFactory.
        assertThat(factory, instanceOf(SmallRyeConfigFactory.class));
    }

    @Test
    public void testGetConfig_UsesContextClassLoaderWhenArgumentIsNull() {
        // Prepare a resolver that will return a known config regardless of the class loader.
        DummyConfig config = new DummyConfig();
        CountingFactory factory = new CountingFactory(config);
        TestableResolver testResolver = new TestableResolver(factory);

        // Ensure the thread context class loader is a distinct object.
        ClassLoader ctx = new ClassLoader() {};
        Thread.currentThread().setContextClassLoader(ctx);

        Config obtained = testResolver.getConfig(); // calls getConfig() with no argument
        assertSame(config, obtained);
        // The factory should have been called with the real class loader derived from the context.
        assertEquals(1, factory.getInvocationCount());
    }
}
