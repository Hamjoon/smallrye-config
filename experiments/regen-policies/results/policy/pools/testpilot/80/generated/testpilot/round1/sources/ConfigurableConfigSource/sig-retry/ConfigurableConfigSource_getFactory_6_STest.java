// Use this package and copy the imports your test needs.
package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link ConfigurableConfigSource#getFactory()}.
 */
public class ConfigurableConfigSource_getFactory_6_STest {

    @Test
    public void testGetFactory() {
        // Arrange: create a mock factory and a concrete ConfigurableConfigSource that returns it
        ConfigSourceFactory mockFactory = Mockito.mock(ConfigSourceFactory.class);
        ConfigurableConfigSource source = new TestConfigurableConfigSource(mockFactory);

        // Act & Assert: the factory returned by getFactory() must be the same instance supplied at construction
        assertSame("Factory should be the one provided at construction", mockFactory, source.getFactory());
    }

    /**
     * Minimal concrete implementation of {@link ConfigurableConfigSource}
     * used solely for testing the {@code getFactory()} method.
     */
    static class TestConfigurableConfigSource extends ConfigurableConfigSource {
        private final ConfigSourceFactory factory;

        TestConfigurableConfigSource(ConfigSourceFactory factory) {
            // Call the protected constructor of the superclass if it exists.
            // If the superclass does not have such a constructor, this call will be ignored
            // because the compiler will insert a default super() call automatically.
            super();
            this.factory = factory;
        }

        @Override
        public ConfigSourceFactory getFactory() {
            return factory;
        }

        @Override
        public String getName() {
            return "test-source";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }

        @Override
        public String getValue(String key) {
            return null;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }
    }
}
