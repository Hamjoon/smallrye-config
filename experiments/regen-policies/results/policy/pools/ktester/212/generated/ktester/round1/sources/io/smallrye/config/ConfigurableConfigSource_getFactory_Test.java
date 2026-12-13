package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.List;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class ConfigurableConfigSource_getFactory_Test {

    /**
     * Mocked factory that will be injected into the {@link ConfigurableConfigSource}.
     */
    @Mock
    ConfigSourceFactory mockFactory;

    /**
     * Instance under test.
     */
    ConfigurableConfigSource configurableConfigSource;

    /**
     * Holds the auto‑closeable returned by {@link MockitoAnnotations#openMocks(Object)}.
     */
    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for this test instance.
        mocks = MockitoAnnotations.openMocks(this);
        // Create the object under test using the mocked factory.
        configurableConfigSource = new ConfigurableConfigSource(mockFactory);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release Mockito resources.
        if (mocks != null) {
            mocks.close();
        }
        // Help GC – not strictly required but keeps the test tidy.
        configurableConfigSource = null;
    }

    @Test
    @DisplayName("getFactory() returns the factory supplied via the constructor")
    void testGetFactoryReturnsSuppliedFactory() {
        // GIVEN – the ConfigurableConfigSource has been constructed with mockFactory
        // (setup performed in @BeforeEach)
        // WHEN
        ConfigSourceFactory returnedFactory = configurableConfigSource.getFactory();
        // THEN
        assertNotNull(returnedFactory, "Factory should not be null");
        assertSame(mockFactory, returnedFactory, "The factory returned by getFactory() must be the same instance passed to the constructor");
    }

    @Test
    @DisplayName("getFactory() works when a real (non‑mock) factory implementation is used")
    void testGetFactoryWithRealFactoryImplementation() {
        // GIVEN a concrete (non‑mock) factory implementation
        ConfigSourceFactory realFactory = new ConfigSourceFactory() {

            @Override
            public List<ConfigSource> getConfigSources(ConfigSourceContext context) {
                // For the purpose of this test we do not need any real ConfigSource instances.
                return Collections.emptyList();
            }
        };
        ConfigurableConfigSource sourceWithRealFactory = new ConfigurableConfigSource(realFactory);
        // WHEN
        ConfigSourceFactory result = sourceWithRealFactory.getFactory();
        // THEN
        assertSame(realFactory, result, "When a concrete factory is supplied, getFactory() must return that exact instance");
    }

    @Test
    @DisplayName("getFactory() returns null when constructed with a null factory")
    void testGetFactoryReturnsNullWhenFactoryIsNull() {
        // GIVEN a ConfigurableConfigSource created with a null factory
        ConfigurableConfigSource sourceWithNullFactory = new ConfigurableConfigSource(null);
        // WHEN
        ConfigSourceFactory result = sourceWithNullFactory.getFactory();
        // THEN
        assertNull(result, "Factory should be null when the constructor receives a null argument");
    }
}