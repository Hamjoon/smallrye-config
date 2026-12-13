package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link ConfigValue#withProfile(String)}.
 */
public class ConfigValue_withProfile_18_SBTest {

    @Test
    public void testWithProfile() {
        // Arrange – create a mock ConfigSource (used only to verify that the builder
        // accepts a ConfigSource even if the resulting ConfigValue does not expose it)
        // and a fully‑populated ConfigValue using the builder methods that are
        // actually present in the current SmallRye Config API.
        ConfigSource mockSource = Mockito.mock(ConfigSource.class);
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                // the builder in the current version does not expose a withSourceName method,
                // so we omit it – the source name will be null (the default).
                .withSourceOrdinal(100)
                // the builder also does not expose a withConfigSource method; the mock is kept
                // only to illustrate that a ConfigSource can be supplied if the API changes.
                .withProfile("default")
                .build();

        // Act – create a new ConfigValue with a different profile
        ConfigValue withNewProfile = original.withProfile("newProfile");

        // Assert – the new instance must be different but keep all other data unchanged
        assertNotSame("withProfile should return a new ConfigValue instance", original, withNewProfile);
        assertThat(withNewProfile.getName(), equalTo(original.getName()));
        assertThat(withNewProfile.getValue(), equalTo(original.getValue()));
        assertThat(withNewProfile.getRawValue(), equalTo(original.getRawValue()));
        // source name is null because we did not set it; it must stay null
        assertThat(withNewProfile.getSourceName(), equalTo(original.getSourceName()));
        assertThat(withNewProfile.getSourceOrdinal(), equalTo(original.getSourceOrdinal()));
        // the profile must be the one supplied to withProfile
        assertThat(withNewProfile.getProfile(), equalTo("newProfile"));
        // the original ConfigValue must retain its original profile (immutability)
        assertThat(original.getProfile(), equalTo("default"));
    }
}
