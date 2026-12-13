package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.util.List;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.Config;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
// <-- added
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class ConfigValue_withProfile_Test {

    /**
     * Provides a variety of profile strings, including empty, whitespace,
     * commas, leading percent sign, Unicode and escaped quotes.
     */
    static Stream<Arguments> profileStringsProvider() {
        return Stream.of(// ordinary profile
        arguments("dev"), // empty string
        arguments(""), // leading/trailing spaces
        arguments("   dev   "), // comma‑separated
        arguments("dev,prod"), // leading percent
        arguments("%prod"), // Unicode snowman
        arguments("\u2603"), // a single double‑quote character
        arguments("\""));
    }

    @Test
    void withProfileAddsProfileAndKeepsOtherFields() {
        // Build an initial ConfigValue with a set of known attributes
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("value").withRawValue("rawValue").withConfigSourceName("mySource").withConfigSourceOrdinal(200).withConfigSourcePosition(5).withLineNumber(10).build();
        // Apply a profile
        ConfigValue profiled = original.withProfile("dev");
        // The new instance must contain the supplied profile
        assertEquals("dev", profiled.getProfile(), "Profile should be set to the supplied value");
        // All other attributes must be identical to the original instance
        assertEquals(original.getName(), profiled.getName(), "Name must be unchanged");
        assertEquals(original.getValue(), profiled.getValue(), "Value must be unchanged");
        assertEquals(original.getRawValue(), profiled.getRawValue(), "Raw value must be unchanged");
        assertEquals(original.getConfigSourceName(), profiled.getConfigSourceName(), "Config source name must be unchanged");
        assertEquals(original.getConfigSourceOrdinal(), profiled.getConfigSourceOrdinal(), "Config source ordinal must be unchanged");
        assertEquals(original.getConfigSourcePosition(), profiled.getConfigSourcePosition(), "Config source position must be unchanged");
        assertEquals(original.getLineNumber(), profiled.getLineNumber(), "Line number must be unchanged");
        assertEquals(original.getProblems(), profiled.getProblems(), "Problems list must be unchanged");
    }

    @Test
    void withProfileDoesNotMutateOriginalInstance() {
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("value").build();
        // Original should have no profile initially
        assertNull(original.getProfile(), "Original instance must start with a null profile");
        // Invoke withProfile
        ConfigValue profiled = original.withProfile("test");
        // Original must remain unchanged
        assertNull(original.getProfile(), "Original instance must remain unchanged after withProfile");
        // New instance must contain the profile
        assertEquals("test", profiled.getProfile(), "New instance must contain the supplied profile");
    }

    @Test
    void withProfileOverridesExistingProfile() {
        // Build a ConfigValue that already has a profile
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("value").withProfile("old").build();
        // Apply a different profile
        ConfigValue overridden = original.withProfile("new");
        // The new instance must reflect the latest profile, not the original one
        assertEquals("new", overridden.getProfile(), "Profile should be overridden by the new value");
        // Ensure other fields are still the same
        assertEquals(original.getName(), overridden.getName());
        assertEquals(original.getValue(), overridden.getValue());
    }

    @Test
    void withProfileAcceptsNull() {
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("value").build();
        ConfigValue result = original.withProfile(null);
        // Null profile should be accepted and stored as null
        assertNull(result.getProfile(), "Resulting profile should be null when null is supplied");
        // Other fields must stay intact
        assertEquals(original.getName(), result.getName());
        assertEquals(original.getValue(), result.getValue());
    }

    @ParameterizedTest(name = "withProfile should store profile ''{0}'' and keep other fields")
    @MethodSource("profileStringsProvider")
    void withProfilePreservesAllFields(String profile) {
        // Build a fully populated ConfigValue (no problems)
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("123").withRawValue("raw123").withConfigSourceName("sourceA").withConfigSourceOrdinal(300).withConfigSourcePosition(7).withLineNumber(42).noProblems().build();
        ConfigValue result = original.withProfile(profile);
        // New instance must be distinct
        assertNotSame(original, result, "withProfile must return a new ConfigValue instance");
        // Profile handling
        assertEquals(profile, result.getProfile(), "The profile field must contain exactly the supplied string");
        // All other metadata must be identical
        assertEquals(original.getName(), result.getName());
        assertEquals(original.getValue(), result.getValue());
        assertEquals(original.getRawValue(), result.getRawValue());
        assertEquals(original.getConfigSourceName(), result.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), result.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), result.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), result.getLineNumber());
        assertEquals(original.getProblems(), result.getProblems());
        // Original must stay unchanged (immutability)
        assertNull(original.getProfile(), "Original instance must keep its original profile (null)");
    }

//     @Test
//     void withProfileCopiesProblemsReference() {
//         // Mock a Problem instance (the concrete type is not important for this test)
//         Problem mockProblem = Mockito.mock(Problem.class);
//         ConfigValue original = // creates a non‑empty problems list
//         ConfigValue.builder().withName("my.prop").withValue("value").// creates a non‑empty problems list
//         addProblem(mockProblem).build();
//         ConfigValue result = original.withProfile("test");
//         // The problems list should be the same (unmodifiable) instance
//         assertSame(original.getProblems(), result.getProblems(), "Problems list reference must be preserved when copying");
//         // Ensure other fields are still equal
//         assertEquals(original.getName(), result.getName());
//         assertEquals(original.getValue(), result.getValue());
//     }

    @Test
    void withProfilePropagatesNullValue() {
        // Build a ConfigValue without a value (value == null)
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue(null).build();
        ConfigValue result = original.withProfile("stage");
        assertNull(result.getValue(), "Null value must be propagated to the new instance");
        assertEquals("stage", result.getProfile());
        assertEquals(original.getName(), result.getName());
    }

    @Test
    void withProfilePreservesDefaultLineNumber() {
        // Do not set lineNumber → defaults to -1
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("value").build();
        ConfigValue result = original.withProfile("qa");
        assertEquals(-1, original.getLineNumber(), "Original line number should be the default -1");
        assertEquals(-1, result.getLineNumber(), "Resulting line number must preserve the default -1");
    }

    @Test
    void withProfileUpdatesNameProfiled() {
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("value").build();
        String newProfile = "dev";
        ConfigValue result = original.withProfile(newProfile);
        // Expected profiled name: "%dev.my.prop"
        String expectedProfiledName = "%" + newProfile + "." + original.getName();
        assertEquals(expectedProfiledName, result.getNameProfiled(), "getNameProfiled() must reflect the newly set profile");
    }
}