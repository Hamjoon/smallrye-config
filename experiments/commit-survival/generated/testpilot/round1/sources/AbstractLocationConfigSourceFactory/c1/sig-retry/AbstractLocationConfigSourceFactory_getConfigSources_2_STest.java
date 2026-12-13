package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceFactory;
import org.junit.Test;
import org.mockito.Mockito;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceFactory_getConfigSources_2_STest {

    @Test
    public void testGetConfigSources() {
        // The context is not used by our TestFactory, but we provide a mock to satisfy the signature.
        ConfigSourceContext context = Mockito.mock(ConfigSourceContext.class);

        // Create a concrete factory that supplies a known location and a dummy ConfigSource.
        TestFactory factory = new TestFactory();

        // Invoke the method under test.
        Iterable<ConfigSource> iterable = factory.getConfigSources(context);

        // Convert the Iterable to a List for easier assertions.
        List<ConfigSource> sources = new ArrayList<>();
        iterable.forEach(sources::add);

        // Verify that exactly one ConfigSource is returned and that it has the expected properties.
        assertEquals("Exactly one ConfigSource should be produced", 1, sources.size());

        ConfigSource cs = sources.get(0);
        assertEquals("The ConfigSource name must match the supplied location", "testLocation", cs.getName());
        assertEquals("The ConfigSource ordinal must match the factory's ordinal", 123, cs.getOrdinal());
    }

    /**
     * Minimal concrete implementation of {@link AbstractLocationConfigSourceFactory}
     * used solely for testing {@link AbstractLocationConfigSourceFactory#getConfigSources(ConfigSourceContext)}.
     */
    static class TestFactory extends AbstractLocationConfigSourceFactory {

        @Override
        protected Optional<String> getLocation(ConfigSourceContext context) {
            // For the purpose of the test we always return a fixed location.
            return Optional.of("testLocation");
        }

        @Override
        protected ConfigSource getConfigSource(String location, int ordinal) {
            // Return a very small ConfigSource implementation that reports the supplied
            // location as its name and the supplied ordinal.
            return new ConfigSource() {
                @Override
                public Map<String, String> getProperties() {
                    return Collections.emptyMap();
                }

                @Override
                public String getValue(String key) {
                    return null;
                }

                @Override
                public String getName() {
                    return location;
                }

                @Override
                public int getOrdinal() {
                    return ordinal;
                }
            };
        }

        @Override
        protected int getOrdinal() {
            // Use a distinct ordinal so we can assert it later.
            return 123;
        }
    }
}
