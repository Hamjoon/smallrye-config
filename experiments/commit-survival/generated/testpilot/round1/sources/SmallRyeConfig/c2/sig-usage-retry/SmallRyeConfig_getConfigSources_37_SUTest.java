package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.source.MapConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Map;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Minimal replacement for the {@code org.eclipse.microprofile.config.inject.ConfigMapping}
 * annotation so that the test can compile without pulling in the full MP Config
 * annotation processor. The real annotation is only used as a marker with a
 * {@code prefix()} attribute, which is sufficient for the {@code getConfigSources}
 * method under test.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@interface ConfigMapping {
    String prefix();
}

public class SmallRyeConfig_getConfigSources_37_SUTest {

    @ConfigMapping(prefix = "my")
    interface MyConfig {
        String prop();
    }

    @ConfigMapping(prefix = "other")
    interface OtherConfig {
        String prop();
    }

    @Test
    public void testGetConfigSources() {
        // Create two distinct config sources, each containing a property with a different prefix
        MapConfigSource sourceMy = new MapConfigSource("sourceMy", Map.of("my.prop", "value1"));
        MapConfigSource sourceOther = new MapConfigSource("sourceOther", Map.of("other.prop", "value2"));

        // Build the SmallRyeConfig instance with the two sources
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(sourceMy, sourceOther)
                .build();

        // Helper to turn the Iterable<ConfigSource> into a List for easier assertions
        Function<Iterable<ConfigSource>, List<ConfigSource>> toList = iterable ->
                StreamSupport.stream(iterable.spliterator(), false)
                        .collect(Collectors.toList());

        // 1. Verify that getConfigSources(MyConfig.class) returns only the source that matches the "my" prefix
        List<ConfigSource> mySources = toList.apply(config.getConfigSources(MyConfig.class));
        assertThat("Expected exactly one config source for MyConfig", mySources, hasSize(1));
        assertThat(mySources, contains(sourceMy));

        // 2. Verify that getConfigSources(OtherConfig.class) returns only the source that matches the "other" prefix
        List<ConfigSource> otherSources = toList.apply(config.getConfigSources(OtherConfig.class));
        assertThat("Expected exactly one config source for OtherConfig", otherSources, hasSize(1));
        assertThat(otherSources, contains(sourceOther));

        // 3. Verify that a class with a non‑existent prefix yields an empty iterable
        @ConfigMapping(prefix = "missing")
        interface MissingConfig {
            String prop();
        }
        List<ConfigSource> missingSources = toList.apply(config.getConfigSources(MissingConfig.class));
        assertThat("Expected no config sources for a missing prefix", missingSources, empty());
    }
}
