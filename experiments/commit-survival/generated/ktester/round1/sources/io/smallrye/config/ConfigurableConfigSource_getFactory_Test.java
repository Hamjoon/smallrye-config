package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Set;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class ConfigurableConfigSource_getFactory_Test {

    /**
     * Mocked factory that will be passed to the {@link ConfigurableConfigSource} constructor.
     */
    @Mock
    ConfigSourceFactory mockFactory;

    /**
     * Instance under test.
     */
    ConfigurableConfigSource configSource;

    @BeforeEach
    void setupBeforeEach() {
        // MockitoExtension already initializes @Mock fields, but we keep explicit init for safety.
        MockitoAnnotations.openMocks(this);
        // Create the ConfigurableConfigSource with the mocked factory.
        configSource = new ConfigurableConfigSource(mockFactory);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        configSource = null;
        mockFactory = null;
    }

    @Test
    void getFactory_shouldReturnFactoryProvidedInConstructor() {
        // When
        ConfigSourceFactory returnedFactory = configSource.getFactory();
        // Then
        assertNotNull(returnedFactory, "Factory should not be null");
        assertSame(mockFactory, returnedFactory, "Returned factory must be the same instance passed to the constructor");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getFactory_returnsNullWhenConstructedWithNull() {
        // Given a ConfigurableConfigSource built with a null factory
        ConfigurableConfigSource cs = new ConfigurableConfigSource(null);
        // When
        ConfigSourceFactory result = cs.getFactory();
        // Then
        assertNull(result, "Factory should be null when constructed with null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getFactory_returnsSameInstanceOnMultipleCalls() {
        // When calling the getter twice
        ConfigSourceFactory first = configSource.getFactory();
        ConfigSourceFactory second = configSource.getFactory();
        // Then both references must be identical
        assertSame(first, second, "Multiple calls must return the identical factory instance");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getFactory_eachInstanceHasItsOwnFactory() {
        // Two distinct mock factories
        ConfigSourceFactory factoryA = mock(ConfigSourceFactory.class);
        ConfigSourceFactory factoryB = mock(ConfigSourceFactory.class);
        ConfigurableConfigSource csA = new ConfigurableConfigSource(factoryA);
        ConfigurableConfigSource csB = new ConfigurableConfigSource(factoryB);
        // Verify that each source returns its own factory
        assertSame(factoryA, csA.getFactory(), "First source must return its own factory");
        assertSame(factoryB, csB.getFactory(), "Second source must return its own factory");
        assertNotSame(csA.getFactory(), csB.getFactory(), "Factories of two different sources must not be the same instance");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getFactory_returnsExactSubclassInstance() {
        // Create an anonymous subclass of ConfigSourceFactory.
        ConfigSourceFactory subclassFactory = new ConfigSourceFactory() {

            @Override
            public Set<ConfigSource> getConfigSources(ConfigSourceContext context) {
                // Return an empty set – the actual content is irrelevant for this test.
                return Set.of();
            }
        };
        ConfigurableConfigSource cs = new ConfigurableConfigSource(subclassFactory);
        // The getter must return the exact subclass instance (no up‑casting loss).
        assertSame(subclassFactory, cs.getFactory(), "Getter should return the exact subclass instance that was injected");
        // Additionally, assert that the returned object's runtime class is the anonymous subclass.
        assertTrue(cs.getFactory().getClass().isAnonymousClass(), "Returned factory should be an anonymous subclass");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getFactory_returnsProxyObjectUnmodified() {
        // Build a simple proxy that implements ConfigSourceFactory.
        InvocationHandler handler = (proxy, method, args) -> {
            // For the purpose of this test we do not need any real behaviour.
            // Return default values for primitive return types.
            if (method.getReturnType().isPrimitive()) {
                if (method.getReturnType() == boolean.class)
                    return false;
                if (method.getReturnType() == byte.class)
                    return (byte) 0;
                if (method.getReturnType() == short.class)
                    return (short) 0;
                if (method.getReturnType() == int.class)
                    return 0;
                if (method.getReturnType() == long.class)
                    return 0L;
                if (method.getReturnType() == float.class)
                    return 0f;
                if (method.getReturnType() == double.class)
                    return 0d;
                if (method.getReturnType() == char.class)
                    return '\0';
            }
            return null;
        };
        ConfigSourceFactory proxyFactory = (ConfigSourceFactory) Proxy.newProxyInstance(ConfigSourceFactory.class.getClassLoader(), new Class<?>[] { ConfigSourceFactory.class }, handler);
        ConfigurableConfigSource cs = new ConfigurableConfigSource(proxyFactory);
        // The getter must return the exact proxy instance.
        assertSame(proxyFactory, cs.getFactory(), "Getter should return the proxy object unchanged");
        // Verify that the returned object is indeed a Proxy.
        assertTrue(Proxy.isProxyClass(cs.getFactory().getClass()), "Returned factory should be a dynamic proxy");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getFactory_doesNotInvokeAnyMethodOnInjectedFactory() {
        // When
        ConfigSourceFactory result = configSource.getFactory();
        // Then – the result is the mock itself and there were zero interactions.
        assertSame(mockFactory, result, "Returned instance must be the mock passed in the constructor");
        verifyNoInteractions(mockFactory);
    }
}