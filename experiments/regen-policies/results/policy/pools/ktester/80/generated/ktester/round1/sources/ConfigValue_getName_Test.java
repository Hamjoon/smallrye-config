package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigValue_getName_Test {

    /**
     * Provides a set of name inputs together with the expected output.
     *
     * <p>The data mirrors the JSON test cases supplied in the task description.
     */
    private static Stream<Arguments> nameProvider() {
        return Stream.of(// Typical non‑empty property name
        Arguments.of("my.property.name", "my.property.name", "Verify that getName() returns the exact name set via the builder for a typical non‑empty property name."), // Empty string name
        Arguments.of("", "", "Verify that getName() correctly returns an empty string when the ConfigValue is built with an empty name."), // Name containing profile markers and special characters
        Arguments.of("%dev.my%property", "%dev.my%property", "Verify that getName() returns the name unchanged even when it contains profile markers and special characters."), // Explicit null name (edge‑case)
        Arguments.of(null, null, "Verify that getName() returns null when the ConfigValue is constructed with a null name (allowed by the builder for edge‑case testing)."));
    }

    @Test
    void getName_returnsNameProvidedInBuilder() {
        // given
        String expectedName = "my.prop";
        ConfigValue configValue = ConfigValue.builder().withName(expectedName).build();
        // when
        String actualName = configValue.getName();
        // then
        assertEquals(expectedName, actualName, "ConfigValue#getName() should return the name set via the builder");
    }

    @Test
    void getName_returnsNullWhenNameNotSet() {
        // given: builder without calling withName()
        ConfigValue configValue = ConfigValue.builder().build();
        // when
        String actualName = configValue.getName();
        // then
        assertNull(actualName, "ConfigValue#getName() should return null when no name was supplied");
    }

    @Test
    void getName_reflectsClonedInstanceNameChange() {
        // given
        ConfigValue original = ConfigValue.builder().withName("original.name").build();
        // when: clone and change the name
        ConfigValue cloned = original.from().withName("cloned.name").build();
        // then
        assertEquals("original.name", original.getName(), "Original instance must keep its original name");
        assertEquals("cloned.name", cloned.getName(), "Cloned instance must reflect the new name set via the builder");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("nameProvider")
    void getName_variousScenarios(String inputName, String expectedName, String description) {
        // given: build a ConfigValue with the supplied name (may be null)
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder();
        if (inputName != null) {
            builder.withName(inputName);
        } else {
            // Explicitly set null to ensure the builder accepts it
            builder.withName(null);
        }
        ConfigValue configValue = builder.build();
        // when
        String actualName = configValue.getName();
        // then
        assertEquals(expectedName, actualName, "ConfigValue#getName() should return the expected value for input: " + inputName);
    }
}