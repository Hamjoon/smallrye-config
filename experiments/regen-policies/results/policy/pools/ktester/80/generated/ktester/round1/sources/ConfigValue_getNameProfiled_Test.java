package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ConfigValue_getNameProfiled_Test {

    /**
     * Supplies the additional test cases taken from the JSON description.
     */
    private static Stream<Arguments> provideAdditionalCases() {
        return Stream.of(// Case: name empty, profile non‑null -> "%test."
        Arguments.of(// name
        "", // profile
        "test", // expected
        "%test.", "When the name itself is empty and profile is non‑null, the result should be \"%test.\""), // Case: special characters in both profile and name
        Arguments.of(// name
        "special%name", // profile
        "prod", // expected
        "%prod.special%name", "When both profile and name contain special characters, they should be concatenated as‑is."));
    }

    @Test
    void getNameProfiled_whenProfileIsNull_returnsNameUnchanged() {
        // given
        String name = "my.property";
        ConfigValue configValue = ConfigValue.builder().withName(// profile defaults to null
        name).build();
        // when
        String result = configValue.getNameProfiled();
        // then
        assertEquals(name, result, "When the profile is null, getNameProfiled() should return the original name unchanged.");
    }

    @Test
    void getNameProfiled_whenProfileIsSet_returnsPrefixedName() {
        // given
        String name = "my.property";
        String profile = "dev";
        ConfigValue configValue = ConfigValue.builder().withName(name).withProfile(profile).build();
        // when
        String result = configValue.getNameProfiled();
        // then
        String expected = "%" + profile + "." + name;
        assertEquals(expected, result, "When a profile is set, getNameProfiled() should prefix the name with \"%<profile>.\".");
    }

    @Test
    void getNameProfiled_whenProfileIsEmptyString_returnsDotPrefixedName() {
        // given
        String name = "my.property";
        // empty profile is a valid (non‑null) value
        String profile = "";
        ConfigValue configValue = ConfigValue.builder().withName(name).withProfile(profile).build();
        // when
        String result = configValue.getNameProfiled();
        // then
        // "%" + "" + "." + name
        String expected = "%." + name;
        assertEquals(expected, result, "An empty profile should still be treated as a profile, resulting in \"%." + name + "\".");
    }

    /**
     * Parameterised test that covers the remaining edge‑cases described in the JSON
     * test specification (empty name, special characters, etc.).
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideAdditionalCases")
    void getNameProfiled_variousScenarios(String name, String profile, String expected, String description) {
        // given
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder().withName(name);
        if (profile != null) {
            builder.withProfile(profile);
        }
        ConfigValue configValue = builder.build();
        // when
        String result = configValue.getNameProfiled();
        // then
        assertEquals(expected, result, description);
    }
}