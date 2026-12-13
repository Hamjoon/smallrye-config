package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ConfigValue_getProfile_Test {

    // Helper method for potential future parameterized tests (e.g., generating many random profiles)
    static Stream<String> longProfilesProvider() {
        // Example: generate a 1000‑character string of 'a's
        return Stream.of("a".repeat(1000));
    }

    @Test
    void getProfile_returnsSetValue() {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("my.prop").withProfile("dev").build();
        // when
        String profile = configValue.getProfile();
        // then
        assertEquals("dev", profile, "The profile returned by getProfile() should match the value set via the builder");
    }

    @Test
    void getProfile_returnsNullWhenNotSet() {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("my.prop").// no profile supplied
        build();
        // when
        String profile = configValue.getProfile();
        // then
        assertNull(profile, "When no profile is supplied the getProfile() method should return null");
    }

    @Test
    void getProfile_isIndependentOfOtherFields() {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("my.prop").withValue("someValue").withConfigSourceName("source").withConfigSourceOrdinal(100).withProfile("test").build();
        // when
        String profile = configValue.getProfile();
        // then
        assertEquals("test", profile);
        // verify that other fields do not affect the profile
        assertEquals("my.prop", configValue.getName());
        assertEquals("someValue", configValue.getValue());
        assertEquals("source", configValue.getConfigSourceName());
        assertEquals(100, configValue.getConfigSourceOrdinal());
    }

    @ParameterizedTest(name = "profile=\"{0}\" → getProfile() returns \"{0}\"")
    @CsvSource({ // empty string
    "'',          ''", // leading/trailing whitespace
    "'  dev  ',   '  dev  '", // special characters
    "'prod!@#',   'prod!@#'" })
    void getProfile_variousStringValues(String inputProfile, String expectedProfile) {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("my.prop").withProfile(inputProfile).build();
        // when
        String actual = configValue.getProfile();
        // then
        assertEquals(expectedProfile, actual, () -> "Expected profile \"" + expectedProfile + "\" but got \"" + actual + "\"");
    }

    @Test
    void getProfile_nullExplicitlySetViaBuilder() {
        // given: explicitly set profile to null
        ConfigValue configValue = ConfigValue.builder().withName("my.prop").withProfile(null).build();
        // when
        String profile = configValue.getProfile();
        // then
        assertNull(profile, "Explicitly setting profile to null should result in getProfile() returning null");
    }

    @Test
    void getProfile_overriddenAfterBuild() {
        // given: initial profile via builder
        ConfigValue original = ConfigValue.builder().withName("my.prop").withProfile("dev").build();
        // when: override using the immutable withProfile method
        ConfigValue overridden = original.withProfile("staging");
        // then
        assertEquals("staging", overridden.getProfile(), "Profile should be overridden to the new value");
        assertEquals("dev", original.getProfile(), "Original ConfigValue should retain its original profile");
    }

    @Test
    void getProfile_longProfileString() {
        // given: a very long profile (1000 characters)
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            sb.append('a');
        }
        String longProfile = sb.toString();
        ConfigValue configValue = ConfigValue.builder().withName("my.prop").withProfile(longProfile).build();
        // when
        String actual = configValue.getProfile();
        // then
        assertEquals(longProfile, actual, "The long profile string should be returned unchanged by getProfile()");
        assertEquals(1000, actual.length(), "The length of the returned profile should be 1000 characters");
    }

    @Test
    void getProfile_setViaBuilderMethod() {
        // given: profile set through the builder's withProfile method (same as first test but explicit)
        ConfigValue configValue = ConfigValue.builder().withName("my.prop").withProfile("dev").build();
        // when
        String profile = configValue.getProfile();
        // then
        assertEquals("dev", profile, "Profile set via builder().withProfile(\"dev\") should be returned correctly");
    }

    @Test
    void getProfile_setViaWithProfileAfterBuild() {
        // given: build without profile, then set it using the immutable withProfile method
        ConfigValue base = ConfigValue.builder().withName("my.prop").build();
        ConfigValue withProfile = base.withProfile("prod");
        // when
        String profile = withProfile.getProfile();
        // then
        assertEquals("prod", profile, "Profile set via ConfigValue.withProfile(\"prod\") after building should be returned correctly");
    }

    @ParameterizedTest
    @MethodSource("longProfilesProvider")
    void getProfile_longProfileViaMethodSource(String longProfile) {
        ConfigValue configValue = ConfigValue.builder().withName("my.prop").withProfile(longProfile).build();
        assertEquals(longProfile, configValue.getProfile(), "Long profile supplied via MethodSource should be returned unchanged");
    }
}