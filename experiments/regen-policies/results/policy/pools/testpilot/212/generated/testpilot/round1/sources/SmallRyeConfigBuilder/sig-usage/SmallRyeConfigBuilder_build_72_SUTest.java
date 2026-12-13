package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SmallRyeConfigBuilder_build_72_SUTest {

    @Test
    public void testBuild() {
        // Build a configuration using the default sources and interceptors
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDefaultInterceptors()
                .build();

        // The builder must return a non‑null SmallRyeConfig instance
        assertNotNull("Config should not be null", config);
        assertTrue("Config should be an instance of SmallRyeConfig", config instanceof SmallRyeConfig);

        // Verify that a well‑known property supplied by the default sources (system properties) is accessible
        String javaVersion = config.getValue("java.version", String.class);
        assertNotNull("java.version should be available from default sources", javaVersion);
        assertThat("java.version should not be empty", javaVersion,
                Matchers.not(Matchers.isEmptyOrNullString()));
    }
}
