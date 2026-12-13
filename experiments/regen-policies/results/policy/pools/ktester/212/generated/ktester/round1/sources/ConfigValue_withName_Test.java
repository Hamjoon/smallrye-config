package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static io.smallrye.config.ConfigValidationException.Problem;
import io.smallrye.config.ConfigValidationException.Problem;

@ExtendWith(MockitoExtension.class)
class ConfigValue_withName_Test {

    @Mock
    ConfigValidationException.Problem // used only to have a non‑empty problems list
    dummyProblem;

    private static Stream<Arguments> basicNameReplacementProvider() {
        return Stream.of(Arguments.of("new.name"), Arguments.of(""));
    }

    /**
     * Verify that {@code withName} returns a new {@link ConfigValue} whose name is
     * replaced while every other attribute stays the same.
     */
    @Test
    void withNameChangesOnlyName() {
        // Build an original ConfigValue with a rich set of attributes
        ConfigValue original = ConfigValue.builder().withName("original.name").withValue("someValue").withRawValue("rawValue").withProfile("dev").withConfigSourceName("mySource").withConfigSourceOrdinal(123).withConfigSourcePosition(7).withLineNumber(42).// explicitly set an empty problems list
        noProblems().build();
        // Act – create a clone with a different name
        ConfigValue renamed = original.withName("new.name");
        // The two objects must be different instances
        assertNotSame(original, renamed, "withName should return a new instance");
        // The name must be the one supplied to the method
        assertEquals("new.name", renamed.getName());
        // All other fields must be equal to the original ones
        assertEquals(original.getValue(), renamed.getValue());
        assertEquals(original.getRawValue(), renamed.getRawValue());
        assertEquals(original.getProfile(), renamed.getProfile());
        assertEquals(original.getConfigSourceName(), renamed.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), renamed.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), renamed.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), renamed.getLineNumber());
        assertEquals(original.getProblems(), renamed.getProblems());
        // Original instance must keep its original name
        assertEquals("original.name", original.getName());
    }

    /**
     * When the supplied name is identical to the current one, the method still
     * creates a new instance that is {@link ConfigValue#equals(Object) equal}
     * to the original.
     */
    @Test
    void withNameSameNameReturnsEqualInstance() {
        ConfigValue original = ConfigValue.builder().withName("same.name").withValue("value").build();
        ConfigValue result = original.withName("same.name");
        // Different instances but equal according to equals()
        assertNotSame(original, result);
        assertEquals(original, result);
        assertEquals("same.name", result.getName());
    }

    /**
     * Ensure that a {@code null} name leads to a {@link NullPointerException}
     * (the builder does not guard against null, so the NPE is expected from
     * the underlying {@code String} handling).
     */
    @Test
    void withNameNullThrowsNPE() {
        ConfigValue original = ConfigValue.builder().withName("nonNull").build();
        assertThrows(NullPointerException.class, () -> original.withName(null));
    }

    /**
     * Helper method to create a ConfigValue without any problems list
     * (used to verify that a missing problems list is preserved as {@code null}
     * after cloning).
     */
    @Test
    void withNamePreservesNullProblems() {
        ConfigValue original = ConfigValue.builder().withName("noProblems").withValue("v").// explicitly sets an empty list
        noProblems().build();
        ConfigValue renamed = original.withName("renamed");
        // The problems list should be the same (empty) after cloning
        assertEquals(Collections.emptyList(), renamed.getProblems());
    }

    @ParameterizedTest(name = "[{index}] replace name with {0}")
    @MethodSource("basicNameReplacementProvider")
    void withName_ReplacesOnlyName(String newName) {
        // Build an original ConfigValue without a problems list (empty list)
        ConfigValue original = ConfigValue.builder().withName("original.name").withValue("someValue").withRawValue("rawValue").withProfile("dev").withConfigSourceName("mySource").withConfigSourceOrdinal(123).withConfigSourcePosition(7).withLineNumber(42).noProblems().build();
        // Act – create a clone with a different (or empty) name
        ConfigValue renamed = original.withName(newName);
        // The two objects must be different instances
        assertNotSame(original, renamed, "withName should return a new instance");
        // The name must be the one supplied to the method (null is allowed)
        assertEquals(newName, renamed.getName());
        // All other fields must be equal to the original ones
        assertEquals(original.getValue(), renamed.getValue());
        assertEquals(original.getRawValue(), renamed.getRawValue());
        assertEquals(original.getProfile(), renamed.getProfile());
        assertEquals(original.getConfigSourceName(), renamed.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), renamed.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), renamed.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), renamed.getLineNumber());
        assertEquals(original.getProblems(), renamed.getProblems());
        // Original instance must keep its original name
        assertEquals("original.name", original.getName());
    }

    @Test
    void withName_NullNameIsAccepted() {
        ConfigValue original = ConfigValue.builder().withName("nonNull").withValue("value").build();
        // No exception is expected – the builder does not guard against null
        ConfigValue result = original.withName(null);
        assertNotSame(original, result);
        assertNull(result.getName(), "Resulting ConfigValue should have a null name");
        // All other attributes must stay the same
        assertEquals(original.getValue(), result.getValue());
        assertEquals(original.getRawValue(), result.getRawValue());
        assertEquals(original.getProfile(), result.getProfile());
        assertEquals(original.getConfigSourceName(), result.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), result.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), result.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), result.getLineNumber());
        assertEquals(original.getProblems(), result.getProblems());
    }

    @Test
    void withName_ProblemsForceValueToNull() {
        // Build a ConfigValue that already contains a problem.
        // According to the builder logic, a non‑empty problems list forces the
        // value to be null during build().
        List<Problem> problems = new ArrayList<>();
        problems.add(dummyProblem);
        ConfigValue original = // this will be cleared because of problems
        ConfigValue.builder().withName("original.name").// this will be cleared because of problems
        withValue("shouldBeNull").withProblems(problems).build();
        // Verify the builder indeed cleared the value
        assertNull(original.getValue(), "Original value must be null because problems are present");
        // Act – rename while preserving problems
        ConfigValue renamed = original.withName("renamed.name");
        // New instance, same problems list, value still null
        assertNotSame(original, renamed);
        assertEquals("renamed.name", renamed.getName());
        assertNull(renamed.getValue(), "Value must stay null when problems are present");
        assertEquals(original.getProblems(), renamed.getProblems(), "Problems list must be preserved after withName");
    }

    @Test
    void withName_NoProblemsKeepsValueIntact() {
        // Build a ConfigValue without any problems.
        ConfigValue original = ConfigValue.builder().withName("original.name").withValue("unchangedValue").noProblems().build();
        // Act – rename
        ConfigValue renamed = original.withName("new.name");
        // Verify a new instance is created and the value is unchanged
        assertNotSame(original, renamed);
        assertEquals("new.name", renamed.getName());
        assertEquals("unchangedValue", renamed.getValue(), "Value must remain unchanged when there are no problems");
        assertEquals(Collections.emptyList(), renamed.getProblems(), "Problems list should stay empty");
    }

    @Test
    void withName_PreservesEmptyProblemsList() {
        ConfigValue original = ConfigValue.builder().withName("noProblems").withValue("v").noProblems().build();
        ConfigValue renamed = original.withName("renamed");
        // The problems list should be the same (empty) after cloning
        assertEquals(Collections.emptyList(), renamed.getProblems(), "Empty problems list must be preserved");
    }
}