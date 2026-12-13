package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilder_getDefaultSources_14_SBTest {

    /**
     * Subclass that overrides the protected source‑retrieval methods so we can inject
     * deterministic {@link ConfigSource} instances and expose {@code getDefaultSources()}
     * as a public method.
     */
    private static class TestBuilder extends SmallRyeConfigBuilder {
        private final List<ConfigSource> systemSources = new ArrayList<>();
        private final List<ConfigSource> propertiesSources = new ArrayList<>();

        @Override
        protected List<ConfigSource> getSystemSources() {
            return systemSources;
        }

        @Override
        protected List<ConfigSource> getPropertiesSources() {
            return propertiesSources;
        }

        /** expose the protected method for the test */
        public List<ConfigSource> exposeGetDefaultSources() {
            return super.getDefaultSources();
        }

        /** helpers to add mock sources */
        void addSystemSource(ConfigSource source) {
            systemSources.add(source);
        }

        void addPropertiesSource(ConfigSource source) {
            propertiesSources.add(source);
        }
    }

    @Test
    public void testGetDefaultSources() {
        // arrange – create a builder with known sources
        TestBuilder builder = new TestBuilder();

        ConfigSource sysSource = Mockito.mock(ConfigSource.class);
        ConfigSource propSource = Mockito.mock(ConfigSource.class);

        builder.addSystemSource(sysSource);
        builder.addPropertiesSource(propSource);

        // act – retrieve the combined default sources
        List<ConfigSource> defaultSources = builder.exposeGetDefaultSources();

        // assert – the list should contain the system source first, then the properties source
        assertThat("Default sources list should have exactly two entries", defaultSources, hasSize(2));
        assertThat(defaultSources, contains(sysSource, propSource));
    }
}
