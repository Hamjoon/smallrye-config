package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code build()} method of {@link SmallRyeConfigBuilder}.
 * The test verifies that a {@link SmallRyeConfig} instance is created,
 * that default configuration sources are present (e.g. the system property
 * {@code java.version}), and that a non‑existent key yields an empty
 * {@code Optional}.
 */
public class SmallRyeConfigBuilder_build_66_STest {

    @Test
    public void testBuild() {
        // Create a builder with the default configuration sources (system properties,
        // environment variables, etc.) and build the configuration.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .addDefaultSources();          // <-- ensure default sources are registered
        SmallRyeConfig config = builder.build();

        // The builder must never return {@code null}.
        assertNotNull("Config should not be null", config);

        // Verify that a well‑known system property is available via the built config.
        // This proves that the default config sources have been wired correctly.
        String javaVersion = config.getValue("java.version", String.class);
        assertNotNull("java.version should be present", javaVersion);
        assertThat("java.version should not be empty", javaVersion,
                Matchers.not(Matchers.isEmptyOrNullString()));

        // Verify that a key that does not exist yields an empty Optional.
        assertFalse("Non‑existent key should not be present",
                config.getOptionalValue("this.key.does.not.exist", String.class).isPresent());
    }
}
