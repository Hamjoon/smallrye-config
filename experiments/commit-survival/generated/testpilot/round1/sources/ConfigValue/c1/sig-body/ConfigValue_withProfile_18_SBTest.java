package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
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
        // Arrange – create a mock ConfigSource and a fully‑populated ConfigValue
        ConfigSource mockSource = Mockito.mock(ConfigSource.class);
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                .withSourceName("source")
                .withSourceOrdinal(100)
                .withConfigSource(mockSource)
                .withProfile("default")
                .build();

        // Act – create a new ConfigValue with a different profile
        ConfigValue withNewProfile = original.withProfile("newProfile");

        // Assert – the new instance must be different but keep all other data unchanged
        assertNotSame("withProfile should return a new ConfigValue instance", original, withNewProfile);
        assertThat(withNewProfile.getName(), equalTo(original.getName()));
        assertThat(withNewProfile.getValue(), equalTo(original.getValue()));
        assertThat(withNewProfile.getRawValue(), equalTo(original.getRawValue()));
        assertThat(withNewProfile.getSourceName(), equalTo(original.getSourceName()));
        assertThat(withNewProfile.getSourceOrdinal(), equalTo(original.getSourceOrdinal()));
        assertThat(withNewProfile.getConfigSource(), sameInstance(original.getConfigSource()));
        // the profile must be the one supplied to withProfile
        assertThat(withNewProfile.getProfile(), equalTo("newProfile"));
        // the original ConfigValue must retain its original profile (immutability)
        assertThat(original.getProfile(), equalTo("default"));
    }
}
