package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getPropertiesSources_16_STest {

    /**
     * Subclass that makes the protected {@code getPropertiesSources()} method visible for testing
     * and also exposes {@code addConfigSource(ConfigSource)} which may be protected in some versions.
     */
    private static class TestableBuilder extends SmallRyeConfigBuilder {
        List<ConfigSource> getPropertiesSourcesPublic() {
            return super.getPropertiesSources();
        }

        TestableBuilder addConfigSourcePublic(ConfigSource configSource) {
            super.addConfigSource(configSource);
            return this;
        }
    }

    /**
     * Simple {@link ConfigSource} implementation used for the test.
     */
    private static class DummyConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;

        DummyConfigSource(String name, int ordinal) {
            this.name = name;
            this.ordinal = ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

    @Test
    public void testGetPropertiesSources() {
        // Arrange: create a builder and add a single dummy config source
        TestableBuilder builder = new TestableBuilder();
        DummyConfigSource dummy = new DummyConfigSource("my-dummy-source", 200);
        builder.addConfigSourcePublic(dummy); // add our source explicitly

        // Act: retrieve the list of property sources via the exposed method
        List<ConfigSource> sources = builder.getPropertiesSourcesPublic();

        // Assert: the list should contain exactly the dummy source we added
        assertNotNull("The returned list must not be null", sources);
        assertEquals("There should be exactly one ConfigSource in the list", 1, sources.size());
        assertSame("The ConfigSource in the list must be the dummy we added", dummy, sources.get(0));
        assertEquals("The name of the ConfigSource must match", "my-dummy-source", sources.get(0).getName());
        assertEquals("The ordinal of the ConfigSource must match", 200, sources.get(0).getOrdinal());
    }
}
