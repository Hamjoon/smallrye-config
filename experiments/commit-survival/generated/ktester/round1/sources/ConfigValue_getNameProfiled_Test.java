package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class ConfigValue_getNameProfiled_Test {

    /**
     * Provides a stream of arguments: profile, name, expected result, description.
     */
    private static Stream<Arguments> nameProfiledCases() {
        return Stream.of(// Group: Profile is null
        Arguments.of(null, "my.property", "my.property", "Profile null – normal name should be unchanged"), Arguments.of(null, "", "", "Profile null – empty name should stay empty"), // Group: Profile is non‑null
        Arguments.of("dev", "my.property", "%dev.my.property", "Non‑null profile \"dev\" with normal name"), Arguments.of("prod", "database.url", "%prod.database.url", "Non‑null profile \"prod\" with dotted name"), Arguments.of(" ", "my.property", "% .my.property", "Profile is a single space character"), Arguments.of(" ", "", "% .", "Both profile (space) and name are empty strings"), Arguments.of(" ", "null", "% .null", "Profile is a space, name literal \"null\""), Arguments.of("", "my.property", "%.my.property", "Empty profile string should still add \"%\" prefix"), // Group: Profile null with null name
        Arguments.of(null, null, null, "Both profile and name are null – should return null"), // Group: Profile non‑null with null name
        Arguments.of("test", null, "%test.null", "Non‑null profile with null name – null is treated as string \"null\""), // Group: Profile non‑null with name starting with percent
        Arguments.of("dev", "%my.prop", "%dev.%my.prop", "Name already starts with '%' – profile still prepended"), // Group: Profile empty string with empty name
        Arguments.of("", "", "%.", "Both profile and name empty strings – result \"%.\""), // Group: Profile with special characters
        Arguments.of("@!#", "config", "%@!#.config", "Special characters in profile are concatenated unchanged"), // Group: Profile with whitespace characters (tab)
        Arguments.of("\t", "config", "%\t.config", "Tab character in profile should be preserved"), // Group: Unicode characters in profile and name
        Arguments.of("прод", "属性", "%прод.属性", "Unicode characters in both profile and name"), // Group: Name containing newline character
        Arguments.of("dev", "line1\nline2", "%dev.line1\nline2", "Newline inside name is preserved"), // Group: Name starting with a dot
        Arguments.of("dev", ".hidden", "%dev..hidden", "Name starts with dot – results in two consecutive dots"));
    }

    @Test
    void getNameProfiled_withoutProfile_returnsNameOnly() {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("my.prop").build();
        // when
        String result = configValue.getNameProfiled();
        // then
        assertEquals("my.prop", result, "When the profile is null, getNameProfiled() should return the plain name");
    }

    @Test
    void getNameProfiled_withProfile_prefixesProfile() {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("my.prop").withProfile("dev").build();
        // when
        String result = configValue.getNameProfiled();
        // then
        assertEquals("%dev.my.prop", result, "When a profile is set, getNameProfiled() should prefix the name with \"%<profile>.\"");
    }

    @Test
    void getNameProfiled_withEmptyProfile_behavesLikeNoProfile() {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("my.prop").withProfile("").build();
        // when
        String result = configValue.getNameProfiled();
        // then
        // An empty profile is still a non‑null value, therefore the method will prepend "%."
        // This is the contract of the implementation – we verify it explicitly.
        assertEquals("%.my.prop", result, "An empty profile string should still be treated as a profile and be prefixed with \"%\"");
    }

    @Test
    void getNameProfiled_isIdempotent_forSameInstance() {
        // given
        ConfigValue original = ConfigValue.builder().withName("my.prop").withProfile("test").build();
        // when
        String firstCall = original.getNameProfiled();
        String secondCall = original.getNameProfiled();
        // then
        assertEquals(firstCall, secondCall, "Repeated calls to getNameProfiled() must return the same result");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("nameProfiledCases")
    void getNameProfiled_variousInputs(String profile, String name, String expected, String description) {
        // Build the ConfigValue, applying nulls only when they are explicitly part of the case
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder();
        if (name != null) {
            builder.withName(name);
        } else {
            // Explicitly set null to ensure the builder records it (if supported)
            builder.withName(null);
        }
        if (profile != null) {
            builder.withProfile(profile);
        } else {
            // Explicitly set null profile
            builder.withProfile(null);
        }
        ConfigValue configValue = builder.build();
        // Act
        String actual = configValue.getNameProfiled();
        // Assert
        if (expected == null) {
            assertNull(actual, description);
        } else {
            assertEquals(expected, actual, description);
        }
    }
}
