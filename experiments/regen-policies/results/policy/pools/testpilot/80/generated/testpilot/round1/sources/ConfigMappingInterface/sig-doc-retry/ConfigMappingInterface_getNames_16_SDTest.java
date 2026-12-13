package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigMappingInterface#getNames(ConfigMappingInterface)}.
 */
public class ConfigMappingInterface_getNames_16_SDTest {

    // a dummy class to act as the mapping class
    static class DummyConfig {}

    /**
     * Minimal implementation of {@link ConfigMappingInterface.Property} that only
     * provides the {@code getPath()} and {@code getName()} methods required by
     * {@link ConfigMappingInterface#getNames(ConfigMappingInterface)}.
     */
    static final class TestProperty implements ConfigMappingInterface.Property {
        private final String path;
        private final String name;

        TestProperty(String path, String name) {
            this.path = path;
            this.name = name;
        }

        @Override
        public String getPath() {
            return path;
        }

        @Override
        public String getName() {
            return name;
        }
    }

    /**
     * Minimal concrete subclass of {@link ConfigMappingInterface} that supplies the
     * mapping class, naming strategy and the array of {@link Property} objects.
     */
    static final class TestConfigMappingInterface extends ConfigMappingInterface {
        private final Class<?> mappingClass;
        private final ConfigMapping.NamingStrategy namingStrategy;
        private final Property[] properties;

        TestConfigMappingInterface(Class<?> mappingClass,
                                   ConfigMapping.NamingStrategy namingStrategy,
                                   Property... properties) {
            this.mappingClass = mappingClass;
            this.namingStrategy = namingStrategy;
            this.properties = properties;
        }

        @Override
        public Class<?> getMappingClass() {
            return mappingClass;
        }

        @Override
        public ConfigMapping.NamingStrategy getNamingStrategy() {
            return namingStrategy;
        }

        @Override
        public Property[] getProperties() {
            return properties;
        }
    }

    @Test
    public void testGetNames() {
        // -----------------------------------------------------------------
        // Prepare a concrete ConfigMappingInterface with two properties:
        //   - one at the root (empty path) named "rootProp"
        //   - one in a nested path "nested" named "nestedProp"
        // -----------------------------------------------------------------
        ConfigMappingInterface cfg = new TestConfigMappingInterface(
                DummyConfig.class,
                ConfigMapping.NamingStrategy.KEBAB_CASE,
                new TestProperty("", "rootProp"),
                new TestProperty("nested", "nestedProp")
        );

        // -----------------------------------------------------------------
        // Invoke the method under test
        // -----------------------------------------------------------------
        Map<String, Map<String, Set<String>>> result = ConfigMappingInterface.getNames(cfg);

        // -----------------------------------------------------------------
        // Verify the structure of the returned map
        // -----------------------------------------------------------------
        assertNotNull("Result map must not be null", result);
        assertEquals("There must be exactly one top‑level entry (the mapping class)", 1, result.size());

        String expectedClassName = DummyConfig.class.getName();
        Map<String, Set<String>> inner = result.get(expectedClassName);
        assertNotNull("Inner map for the mapping class must be present", inner);
        assertEquals("Inner map must contain two distinct paths", 2, inner.size());

        // root (empty) path
        Set<String> rootNames = inner.get("");
        assertNotNull("Root path entry must be present", rootNames);
        assertThat(rootNames, containsInAnyOrder("rootProp"));

        // nested path
        Set<String> nestedNames = inner.get("nested");
        assertNotNull("Nested path entry must be present", nestedNames);
        assertThat(nestedNames, containsInAnyOrder("nestedProp"));
    }
}
