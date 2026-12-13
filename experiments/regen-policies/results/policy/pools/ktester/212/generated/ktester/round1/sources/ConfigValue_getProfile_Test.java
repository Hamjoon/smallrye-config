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

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// non‑empty profile
        Arguments.of("dev", "dev"), // empty string profile
        Arguments.of("", ""), // null profile (builder not called)
        Arguments.of(null, null));
    }

    private static Stream<Arguments> edgeCasesProvider() {
        String longProfile = "a".repeat(500);
        return Stream.of(// single space
        Arguments.of(" ", " "), // special characters
        Arguments.of("%dev!", "%dev!"), // Unicode characters
        Arguments.of("dévélöp", "dévélöp"), // newline inside string (the literal contains a backslash-n)
        Arguments.of("dev\nprod", "dev\nprod"), // long profile (500 'a')
        Arguments.of(longProfile, longProfile));
    }

    @Test
    void getProfileWhenProfileIsSet() {
        // given
        String expectedProfile = "dev";
        ConfigValue configValue = ConfigValue.builder().withName("my.prop").withProfile(expectedProfile).build();
        // when
        String actualProfile = configValue.getProfile();
        // then
        assertEquals(expectedProfile, actualProfile, "ConfigValue#getProfile() should return the profile that was set via the builder");
    }

    @Test
    void getProfileWhenProfileIsNotSet() {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("my.prop").build();
        // when
        String actualProfile = configValue.getProfile();
        // then
        assertNull(actualProfile, "ConfigValue#getProfile() should return null when no profile has been defined");
    }

    @ParameterizedTest(name = "{index}: profile={0}")
    @MethodSource("basicFunctionalityProvider")
    void getProfileBasicFunctionality(String profileInput, String expected) {
        // given – build a ConfigValue with the supplied profile (may be null)
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder().withName("my.prop");
        if (profileInput != null) {
            builder.withProfile(profileInput);
        }
        ConfigValue configValue = builder.build();
        // when
        String actual = configValue.getProfile();
        // then
        assertEquals(expected, actual, () -> "Expected profile \"" + expected + "\" but got \"" + actual + "\"");
    }

    @ParameterizedTest(name = "{index}: edge profile={0}")
    @MethodSource("edgeCasesProvider")
    void getProfileEdgeCases(String profileInput, String expected) {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("my.prop").withProfile(profileInput).build();
        // when
        String actual = configValue.getProfile();
        // then
        assertEquals(expected, actual, () -> "Edge case profile should be returned unchanged");
    }

    @Test
    void withProfileShouldReturnNewInstanceWhenSettingNull() {
        // given – original instance has a non‑null profile
        ConfigValue original = ConfigValue.builder().withName("my.prop").withProfile("dev").build();
        // when – call mutator with null
        ConfigValue mutated = original.withProfile(null);
        // then – mutated instance reports null, original remains unchanged
        assertNull(mutated.getProfile(), "Mutated ConfigValue should have a null profile after withProfile(null)");
        assertEquals("dev", original.getProfile(), "Original ConfigValue must remain unchanged after withProfile(null)");
    }

    @Test
    void withProfileShouldReturnNewInstanceWhenOriginalIsNull() {
        // given – original instance has no profile (null)
        ConfigValue original = ConfigValue.builder().withName("my.prop").build();
        // when – set a new profile
        ConfigValue mutated = original.withProfile("test");
        // then – mutated instance reports the new profile, original stays null
        assertEquals("test", mutated.getProfile(), "Mutated ConfigValue should contain the newly set profile");
        assertNull(original.getProfile(), "Original ConfigValue must still have a null profile");
    }

    @Test
    void withProfileShouldReplaceExistingProfile() {
        // given – original instance with profile "dev"
        ConfigValue original = ConfigValue.builder().withName("my.prop").withProfile("dev").build();
        // when – replace with "prod"
        ConfigValue mutated = original.withProfile("prod");
        // then – mutated reports "prod", original still reports "dev"
        assertEquals("prod", mutated.getProfile(), "Mutated ConfigValue should contain the new profile value");
        assertEquals("dev", original.getProfile(), "Original ConfigValue must retain its original profile");
    }
}
