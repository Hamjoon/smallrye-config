package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import io.smallrye.config.ConfigValidationException.Problem;
import static io.smallrye.config.ConfigValidationException.Problem;

@ExtendWith(MockitoExtension.class)
class ConfigValue_withConfigSourceName_Test {

    /**
     * Creates a {@link ConfigValue} with a rich set of metadata.  The caller can
     * decide which fields to customise; everything else receives a sensible default.
     */
    private ConfigValue createBaseConfigValue(String configSourceName, int ordinal, int position, int lineNumber, String profile, List<Problem> problems, String value) {
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder().withName("my.prop").withValue(value).withRawValue(value).withConfigSourceName(configSourceName).withConfigSourceOrdinal(ordinal).withConfigSourcePosition(position).withLineNumber(lineNumber).withProfile(profile);
        if (problems != null) {
            builder.withProblems(problems);
        }
        return builder.build();
    }

    /**
     * Asserts that all fields except the config‑source name (and possibly the value
     * when problems are present) are identical between the original and the
     * updated instance.
     */
    private void assertCommonFields(ConfigValue original, ConfigValue updated, boolean expectValueNull) {
        assertEquals(original.getName(), updated.getName(), "Name must be unchanged");
        assertEquals(original.getRawValue(), updated.getRawValue(), "Raw value must be unchanged");
        assertEquals(original.getConfigSourceOrdinal(), updated.getConfigSourceOrdinal(), "Config source ordinal must be unchanged");
        assertEquals(original.getConfigSourcePosition(), updated.getConfigSourcePosition(), "Config source position must be unchanged");
        assertEquals(original.getLineNumber(), updated.getLineNumber(), "Line number must be unchanged");
        assertEquals(original.getProfile(), updated.getProfile(), "Profile must be unchanged");
        assertEquals(original.getProblems(), updated.getProblems(), "Problems list must be unchanged");
        if (expectValueNull) {
            assertNull(updated.getValue(), "Value must be null when source has problems");
        } else {
            assertEquals(original.getValue(), updated.getValue(), "Value must be unchanged when there are no problems");
        }
    }

    static Stream<Arguments> noProblemsNameProvider() {
        return Stream.of(Arguments.of("new-source"), Arguments.of("another-source"));
    }

    @Test
    void withConfigSourceNameShouldReplaceConfigSourceName() {
        // given: a ConfigValue built with a specific config source name
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("1234").withConfigSourceName("OriginalSource").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        // when: we request a new instance with a different config source name
        ConfigValue updated = original.withConfigSourceName("NewSource");
        // then: the new instance reflects the new name
        assertEquals("NewSource", updated.getConfigSourceName(), "ConfigSourceName must be the one supplied to withConfigSourceName()");
        // and: other properties stay the same
        assertEquals(original.getName(), updated.getName(), "Name must be unchanged");
        assertEquals(original.getValue(), updated.getValue(), "Value must be unchanged");
        assertEquals(original.getRawValue(), updated.getRawValue(), "Raw value must be unchanged");
        assertEquals(original.getConfigSourceOrdinal(), updated.getConfigSourceOrdinal(), "ConfigSourceOrdinal must be unchanged");
        assertEquals(original.getConfigSourcePosition(), updated.getConfigSourcePosition(), "ConfigSourcePosition must be unchanged");
        // and: the original instance is not mutated
        assertEquals("OriginalSource", original.getConfigSourceName(), "Original instance must retain its original config source name");
    }

    @Test
    void withConfigSourceNameOnInstanceWithoutPriorSourceNameSetsIt() {
        // given: a ConfigValue that has never had a config source name set
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("5678").build();
        // when: we set a config source name
        ConfigValue withSource = original.withConfigSourceName("FirstSource");
        // then: the new instance contains the supplied name
        assertEquals("FirstSource", withSource.getConfigSourceName(), "ConfigSourceName should be set to the supplied value");
        // and: other fields are still equal to the original
        assertEquals(original.getName(), withSource.getName());
        assertEquals(original.getValue(), withSource.getValue());
        assertEquals(original.getRawValue(), withSource.getRawValue());
    }

    @Test
    void withConfigSourceNameIsIdempotentWhenSameNameIsUsed() {
        // given: a ConfigValue with a known config source name
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("abc").withConfigSourceName("SameSource").build();
        // when: we call withConfigSourceName using the same name
        ConfigValue same = original.withConfigSourceName("SameSource");
        // then: the resulting instance is equal to the original (all fields match)
        assertEquals(original, same, "Instances should be equal when the same config source name is supplied");
        // but they are distinct objects (the method creates a new instance)
        assertNotSame(original, same, "A new ConfigValue instance should be created even if values are identical");
    }

    @ParameterizedTest(name = "withConfigSourceName replaces name with \"{0}\" when there are no problems")
    @MethodSource("noProblemsNameProvider")
    void withConfigSourceName_ReplacesNameWhenNoProblems(String newSourceName) {
        // given: a ConfigValue without validation problems
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("original-value").withRawValue("original-value").withConfigSourceName("original-source").noProblems().build();
        // when: a new config source name is supplied
        ConfigValue updated = original.withConfigSourceName(newSourceName);
        // then: the new instance reflects the supplied name
        assertEquals(newSourceName, updated.getConfigSourceName(), "ConfigSourceName must be the one supplied to withConfigSourceName()");
        // and: all other fields are untouched
        assertCommonFields(original, updated, false);
        // and: a new object is created (immutability)
        assertNotSame(original, updated, "Method must return a new ConfigValue instance");
        // and: the original instance stays unchanged
        assertEquals("original-source", original.getConfigSourceName(), "Original instance must retain its original config source name");
    }

    @Test
    void withConfigSourceName_PreservesExistingProblemsAndNullifiesValue() {
        // given: a ConfigValue that already contains a validation problem
        Problem problem = mock(Problem.class);
        List<Problem> problems = new ArrayList<>();
        problems.add(problem);
        // Use withProblems() instead of addProblem() so that the original value is retained.
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("original-value").withRawValue("original-value").withConfigSourceName("original-source").withProblems(// keep the problem list without null‑ifying the value
        problems).build();
        // when: we change the config source name
        ConfigValue updated = original.withConfigSourceName("problem-source");
        // then: the new instance keeps the original problem(s)
        assertNotNull(updated.getProblems(), "Problems list must not be null");
        assertTrue(updated.getProblems().contains(problem), "Original problem must be present");
        // and: the value is null because build() null‑ifies it when problems exist
        assertNull(updated.getValue(), "Value must be null when problems are present");
        // and: other metadata is unchanged
        assertCommonFields(original, updated, true);
        // and: original instance still holds its original (non‑null) value
        assertEquals("original-value", original.getValue(), "Original instance must retain its original non‑null value");
    }

    @Test
    void withConfigSourceName_AllowsNullName() {
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("v").withConfigSourceName("original").noProblems().build();
        ConfigValue updated = original.withConfigSourceName(null);
        assertNull(updated.getConfigSourceName(), "ConfigSourceName should be null when null is supplied");
        assertCommonFields(original, updated, false);
    }

    @Test
    void withConfigSourceName_AllowsEmptyString() {
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("v").withConfigSourceName("original").noProblems().build();
        ConfigValue updated = original.withConfigSourceName("");
        assertEquals("", updated.getConfigSourceName(), "ConfigSourceName should be the empty string when supplied");
        assertCommonFields(original, updated, false);
    }

    @Test
    void withConfigSourceName_AllowsWhitespaceOnly() {
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("v").withConfigSourceName("original").noProblems().build();
        ConfigValue updated = original.withConfigSourceName("   ");
        assertEquals("   ", updated.getConfigSourceName(), "ConfigSourceName should preserve whitespace‑only strings");
        assertCommonFields(original, updated, false);
    }

    @Test
    void withConfigSourceName_AllowsSpecialCharacters() {
        String special = "!@#$%^&*()_+|~=`{}[]:\\;\'\",.<>?";
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("v").withConfigSourceName("original").noProblems().build();
        ConfigValue updated = original.withConfigSourceName(special);
        assertEquals(special, updated.getConfigSourceName(), "ConfigSourceName must equal the supplied special‑character string");
        assertCommonFields(original, updated, false);
    }

    @Test
    void withConfigSourceName_PreservesOrdinalAndPosition() {
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("v").withConfigSourceName("original").withConfigSourceOrdinal(250).withConfigSourcePosition(5).noProblems().build();
        ConfigValue updated = original.withConfigSourceName("new-ordinal-source");
        assertEquals(250, updated.getConfigSourceOrdinal(), "Config source ordinal must be preserved");
        assertEquals(5, updated.getConfigSourcePosition(), "Config source position must be preserved");
        assertCommonFields(original, updated, false);
    }

    @Test
    void withConfigSourceName_PreservesLineNumberAndProfile() {
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("v").withConfigSourceName("original").withLineNumber(42).withProfile("dev").noProblems().build();
        ConfigValue updated = original.withConfigSourceName("profile-source");
        assertEquals(42, updated.getLineNumber(), "Line number must be preserved");
        assertEquals("dev", updated.getProfile(), "Profile must be preserved");
        assertCommonFields(original, updated, false);
    }

    @Test
    void withConfigSourceName_HandlesVeryLongName() {
        // 5 000 characters generated by repeating "abc"
        StringBuilder sb = new StringBuilder();
        // Ensure we reach at least 5 000 characters
        int repetitions = (int) Math.ceil(5000.0 / 3);
        for (int i = 0; i < repetitions; i++) {
            sb.append("abc");
        }
        String longName = sb.toString();
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("v").withConfigSourceName("original").noProblems().build();
        ConfigValue updated = original.withConfigSourceName(longName);
        assertEquals(longName, updated.getConfigSourceName(), "ConfigSourceName must contain the full long string without truncation");
        assertTrue(updated.getConfigSourceName().length() >= 5000, "Length of the config source name must be at least 5 000 characters");
        assertCommonFields(original, updated, false);
    }

    @Test
    void withConfigSourceName_IsIdempotentWhenSameNameIsUsed() {
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("abc").withConfigSourceName("original-source").noProblems().build();
        ConfigValue same = original.withConfigSourceName("original-source");
        // The two objects are equal in content but not the same reference
        assertEquals(original, same, "Instances should be equal when the same config source name is supplied");
        assertNotSame(original, same, "Method must create a new ConfigValue even when the name does not change");
        // All fields other than the name are still identical
        assertCommonFields(original, same, false);
    }

    @Test
    void withConfigSourceName_PreservesExplicitEmptyProblemsList() {
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("v").withConfigSourceName("original").// creates an explicit empty list
        noProblems().build();
        ConfigValue updated = original.withConfigSourceName("empty-problems-source");
        assertNotNull(updated.getProblems(), "Problems list should be non‑null (empty) after copying from a source that used noProblems()");
        assertTrue(updated.getProblems().isEmpty(), "Problems list must be empty");
        assertCommonFields(original, updated, false);
    }

    @Test
    void withConfigSourceName_HandlesNullProblemsListGracefully() {
        // Build without ever touching the problems field – it stays null internally
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("v").withConfigSourceName("original").// no call to noProblems() or withProblems()
        build();
        ConfigValue updated = original.withConfigSourceName("null-problems-source");
        // The implementation may return null or an empty list; both are acceptable.
        // We simply verify that no NPE is thrown and that the value is still present.
        assertDoesNotThrow(() -> updated.getProblems(), "getProblems() must not throw even if the original problems field was null");
        assertEquals("v", updated.getValue(), "Value must remain unchanged when there are no problems");
        assertCommonFields(original, updated, false);
    }

    @Test
    void withConfigSourceName_DoesNotMutateOriginalObject() {
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("original-value").withRawValue("original-value").withConfigSourceName("original-source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).withLineNumber(10).withProfile("test").noProblems().build();
        ConfigValue updated = original.withConfigSourceName("immutable-test");
        // Verify that every field of the original remains exactly as it was
        assertEquals("original-source", original.getConfigSourceName());
        assertEquals("original-value", original.getValue());
        assertEquals(100, original.getConfigSourceOrdinal());
        assertEquals(1, original.getConfigSourcePosition());
        assertEquals(10, original.getLineNumber());
        assertEquals("test", original.getProfile());
        assertTrue(original.getProblems().isEmpty());
        // Verify that the updated instance carries the new name but otherwise matches
        assertEquals("immutable-test", updated.getConfigSourceName());
        assertCommonFields(original, updated, false);
    }
}
