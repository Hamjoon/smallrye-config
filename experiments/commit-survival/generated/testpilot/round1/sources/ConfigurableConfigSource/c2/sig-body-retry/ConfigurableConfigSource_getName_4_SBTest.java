package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import org.eclipse.microprofile.config.spi.ConfigSource;

/**
 * Test for {@link ConfigurableConfigSource#getName()}.
 */
public class ConfigurableConfigSource_getName_4_SBTest {

    @Test
    public void testGetName() {
        // a dummy factory whose class name we will compare against
        class DummyFactory implements ConfigSourceFactory {
            @Override
            public Iterable<ConfigSource> getConfigSources(ClassLoader classLoader, Map<String, String> properties) {
                // No config sources are needed for this test
                return Collections.emptyList();
            }
        }
        DummyFactory dummyFactory = new DummyFactory();

        // create a concrete instance of ConfigurableConfigSource.
        // Only the abstract methods required by the class are implemented minimally.
        ConfigurableConfigSource source = new ConfigurableConfigSource(dummyFactory) {
            @Override
            public int getOrdinal() {
                return 0;
            }

            @Override
            public String getValue(String name) {
                return null;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.emptySet();
            }
        };

        // verify that getName() returns the fully‑qualified class name of the factory
        assertEquals(DummyFactory.class.getName(), source.getName());
    }
}
