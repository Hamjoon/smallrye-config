package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import static org.junit.Assert.*;

import java.util.List;
import java.util.Collections;
import java.util.ArrayList;

/**
 * Tests the protected {@code getDefaultSources()} method of {@link SmallRyeConfigBuilder}.
 * The test creates a concrete subclass that overrides the two protected source‑retrieval
 * methods so that we can control the data returned and verify that the default list is
 * the concatenation of system sources followed by properties sources.
 */
public class SmallRyeConfigBuilder_getDefaultSources_14_SBTest {

    /** Simple {@link ConfigSource} implementation used for the test. */
    private static class DummyConfigSource implements ConfigSource {
        private final String name;

        DummyConfigSource(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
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
        public java.util.Map<String, String> getProperties() {
            return Collections.emptyMap();
        }
    }

    /** Subclass that exposes {@code getDefaultSources()} and supplies deterministic sources. */
    private static class TestBuilder extends SmallRyeConfigBuilder {
        private final List<ConfigSource> systemSources;
        private final List<ConfigSource> propertiesSources;

        TestBuilder(List<ConfigSource> systemSources, List<ConfigSource> propertiesSources) {
            this.systemSources = systemSources;
            this.propertiesSources = propertiesSources;
        }

        @Override
        protected List<ConfigSource> getSystemSources() {
            return systemSources;
        }

        @Override
        protected List<ConfigSource> getPropertiesSources() {
            return propertiesSources;
        }

        /** Public wrapper for the protected method under test. */
        public List<ConfigSource> exposeGetDefaultSources() {
            return super.getDefaultSources();
        }
    }

    @Test
    public void testGetDefaultSources() {
        // Arrange: create distinct dummy sources for system and properties
        ConfigSource sysSource = new DummyConfigSource("system");
        ConfigSource propSource = new DummyConfigSource("properties");

        List<ConfigSource> sysList = new ArrayList<>();
        sysList.add(sysSource);
        List<ConfigSource> propList = new ArrayList<>();
        propList.add(propSource);

        TestBuilder builder = new TestBuilder(sysList, propList);

        // Act: invoke the method under test
        List<ConfigSource> defaultSources = builder.exposeGetDefaultSources();

        // Assert: the result should contain both sources in the correct order
        assertNotNull("Default sources list must not be null", defaultSources);
        assertEquals("Default sources list should contain exactly two entries", 2, defaultSources.size());
        assertSame("First entry must be the system source", sysSource, defaultSources.get(0));
        assertSame("Second entry must be the properties source", propSource, defaultSources.get(1));
    }
}
