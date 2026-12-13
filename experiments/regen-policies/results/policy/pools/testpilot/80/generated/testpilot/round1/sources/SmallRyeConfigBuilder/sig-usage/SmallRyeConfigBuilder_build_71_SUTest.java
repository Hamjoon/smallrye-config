package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SmallRyeConfigBuilder_build_71_SUTest {

    @Test
    public void testBuild() {
        // Build a configuration using the default sources and interceptors.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDefaultInterceptors()
                .build();

        // The builder must return a non‑null SmallRyeConfig instance.
        assertNotNull("Config should not be null", config);
        assertTrue("Config should be an instance of SmallRyeConfig", config instanceof SmallRyeConfig);

        // Verify that a well‑known property supplied by the default sources is accessible.
        String javaVersion = config.getValue("java.version", String.class);
        assertNotNull("java.version should be present", javaVersion);
        assertThat("java.version should not be empty", javaVersion, Matchers.not(Matchers.isEmptyOrNullString()));

        // Verify that an unknown key yields an empty Optional (i.e. no exception is thrown).
        assertFalse("Unknown key should not be present",
                config.getOptionalValue("non.existent.property", String.class).isPresent());
    }
}
