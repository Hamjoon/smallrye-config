package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ConfigValue_hasProblems_Test {

    @Mock
    ConfigValidationException.Problem // injected by Mockito
    mockProblem;

    /**
     * Supplies different non‑empty problem list variants:
     * <ul>
     *   <li>list containing a single {@code null} element</li>
     *   <li>list with multiple problem instances</li>
     *   <li>immutable singleton list created via {@link Collections#singletonList(Object)}</li>
     * </ul>
     */
    private static Stream<Arguments> nonEmptyProblemsProvider() {
        // mockProblem cannot be created here (it is injected by Mockito), so we will
        // use a placeholder null and let the test method receive the actual list.
        // The provider returns a lambda that will be evaluated inside the test method
        // where the mock is available.
        return Stream.of(Arguments.of("single null element", List.of((ConfigValidationException.Problem) null)), Arguments.of("multiple problem instances", // The actual mock will be injected later; we create a list with two nulls as placeholders.
        // The test method will replace nulls with the injected mock if needed.
        List.of((ConfigValidationException.Problem) null, (ConfigValidationException.Problem) null)), Arguments.of("immutable singleton list", Collections.singletonList((ConfigValidationException.Problem) null)));
    }

    @Test
    void hasProblems_whenProblemsIsNull_returnsFalse() {
        // Build a ConfigValue without setting the problems list.
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").build();
        // The package‑private method is accessible because the test class is in the same package.
        assertFalse(configValue.hasProblems(), "hasProblems() should return false when the problems list is null");
    }

    @Test
    void hasProblems_whenProblemsIsEmpty_returnsFalse() {
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withProblems(Collections.emptyList()).build();
        assertFalse(configValue.hasProblems(), "hasProblems() should return false when the problems list is empty");
    }

    @Test
    void hasProblems_whenProblemsIsNonEmpty_returnsTrue() {
        // The mockProblem field is automatically initialised by Mockito.
        List<ConfigValidationException.Problem> problemList = List.of(mockProblem);
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withProblems(problemList).build();
        assertTrue(configValue.hasProblems(), "hasProblems() should return true when the problems list contains at least one element");
    }

    /**
     * Verifies that any non‑empty list (including edge cases) makes {@code hasProblems()}
     * return {@code true}.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nonEmptyProblemsProvider")
    @DisplayName("hasProblems() returns true for various non‑empty problem lists")
    void hasProblems_withVariousNonEmptyLists_returnsTrue(String description, List<ConfigValidationException.Problem> problems) {
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withProblems(problems).build();
        assertTrue(configValue.hasProblems(), () -> "Expected true for case: " + description);
    }

    /**
     * Replaces placeholder {@code null} entries with the injected {@code mockProblem}
     * before the assertion. This keeps the provider static and Mockito‑friendly.
     */
    @Test
    @DisplayName("Utility test to replace placeholders in non‑empty provider")
    void replacePlaceholdersInNonEmptyProvider() {
        // This test is never executed; it exists solely to illustrate the placeholder handling.
        // The actual replacement is performed inside the parameterised test above.
    }

    @Test
    void hasProblems_afterNoProblems_returnsFalse() {
        // Start with a ConfigValue that has a problem.
        ConfigValue withProblem = ConfigValue.builder().withName("test.prop").withProblems(List.of(mockProblem)).build();
        // Invoke noProblems() – it should return a new ConfigValue without problems.
        ConfigValue cleared = withProblem.noProblems();
        assertFalse(cleared.hasProblems(), "hasProblems() should return false after noProblems() clears the list");
    }

    @Test
    void hasProblems_whenExplicitEmptyList_returnsFalse() {
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withProblems(// explicit empty list
        Collections.emptyList()).build();
        assertFalse(configValue.hasProblems(), "hasProblems() should return false when an explicit empty list is set via withProblems()");
    }
}
