package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.source.SystemPropertiesConfigSource;
import io.smallrye.config.source.EnvironmentVariablesConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilder_getDefaultSources_13_STest {

    // Subclass that makes the protected method visible for the test
    private static class TestableBuilder extends SmallRyeConfigBuilder {
        List<ConfigSource> getDefaultSourcesPublic() {
            return super.getDefaultSources();
        }
    }

    @Test
    public void testGetDefaultSources() {
        TestableBuilder builder = new TestableBuilder();
        List<ConfigSource> sources = builder.getDefaultSourcesPublic();

        // The default sources list must not be empty
        assertThat("Default sources should not be empty", sources, is(not(empty())));

        // It must contain a SystemPropertiesConfigSource
        assertThat("Should contain SystemPropertiesConfigSource",
                sources, hasItem(instanceOf(SystemPropertiesConfigSource.class)));

        // It must contain an EnvironmentVariablesConfigSource
        assertThat("Should contain EnvironmentVariablesConfigSource",
                sources, hasItem(instanceOf(EnvironmentVariablesConfigSource.class)));
    }
}
