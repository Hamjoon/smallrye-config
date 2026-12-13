package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConfigValue_getProfile_Test {

    /**
     * Provides a stream of profile strings (including {@code null}) together
     * with a human‑readable description. The expected value is the same as the
     * supplied profile because {@code getProfile()} is a simple accessor.
     */
    private static Stream<Arguments> profileProvider() {
        return Stream.of(// simple cases (already covered by explicit tests but kept for completeness)
        Arguments.of("dev", "Simple profile name \"dev\""), Arguments.of("prod-1", "Profile containing a hyphen and a digit"), Arguments.of("test%env", "Profile that includes a percent sign"), Arguments.of("   ", "Profile consisting only of whitespace"), // additional cases from the JSON payload
        Arguments.of("stage_2", "Profile containing an underscore"), Arguments.of("release.v1", "Profile containing a dot"), Arguments.of("ProdAlpha", "Profile with mixed case letters"), Arguments.of("12345", "Numeric‑only profile"), Arguments.of("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "Very long profile (200 'a' characters)"), Arguments.of("dev\nprod", "Profile containing a newline character"), Arguments.of("  dev  ", "Profile with leading and trailing whitespace"), Arguments.of("env%test%prod", "Profile containing multiple percent signs"), Arguments.of("prod$", "Profile with a dollar sign"), // explicit null after a previous non‑null value
        Arguments.of(null, "Explicitly set profile to null after having set a non‑null value"));
    }

    @Test
    void getProfileWhenSet() {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("my.prop").withProfile("dev").build();
        // then
        assertEquals("dev", configValue.getProfile(), "The profile returned by getProfile() should match the value supplied via the builder");
    }

    @Test
    void getProfileWhenNotSet() {
        // given – a ConfigValue built without calling withProfile()
        ConfigValue configValue = ConfigValue.builder().withName("my.prop").build();
        // then – the default is null (the builder does not initialise the field)
        assertNull(configValue.getProfile(), "When no profile is supplied the getProfile() method should return null");
    }

    @Test
    void getProfileWhenEmptyString() {
        // given – explicitly set an empty profile string
        ConfigValue configValue = ConfigValue.builder().withName("my.prop").withProfile("").build();
        // then – the empty string is returned unchanged
        assertEquals("", configValue.getProfile(), "An empty profile string should be returned as‑is by getProfile()");
    }

    @Test
    void getProfileIsImmutableAfterBuild() {
        // given – build a ConfigValue with a profile
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder().withName("my.prop").withProfile("test");
        ConfigValue configValue = builder.build();
        // when – attempt to change the builder after the ConfigValue has been built
        builder.withProfile("changed");
        ConfigValue another = builder.build();
        // then – the original instance keeps its original profile
        assertEquals("test", configValue.getProfile(), "The profile of the already built ConfigValue must not change when the builder is mutated later");
        // and the new instance reflects the new profile
        assertEquals("changed", another.getProfile(), "A new ConfigValue built after mutating the builder should reflect the updated profile");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("profileProvider")
    void getProfileVariousValues(String profile, String description) {
        // given – start from a fresh builder for each iteration
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder().withName("my.prop");
        // If the test case wants to set a null profile explicitly we still call
        // withProfile(null) because the builder API accepts a nullable argument.
        builder.withProfile(profile);
        ConfigValue configValue = builder.build();
        // then – the accessor must return exactly what was supplied (including null)
        assertEquals(profile, configValue.getProfile(), () -> "Profile mismatch for case: " + description);
    }
}
