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
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.Nested;

@ExtendWith(MockitoExtension.class)
class ConfigValue_noProblems_Test {

    @Nested
    class BehaviorTests {

        @Test
        void originalWithNonEmptyProblemsBecomesEmptyAfterNoProblems() {
            // Build a ConfigValue with a non‑empty problems list (value will be null).
            ConfigValidationException.Problem p1 = mockProblem();
            ConfigValidationException.Problem p2 = mockProblem();
            ConfigValue original = ConfigValue.builder().withName("prop.with.problems").// will be cleared by builder
            withValue("shouldBeNull").withProblems(List.of(p1, p2)).withRawValue("raw").withProfile("dev").withConfigSourceName("mySource").withConfigSourceOrdinal(200).withConfigSourcePosition(5).withLineNumber(42).build();
            // Verify pre‑conditions
            assertTrue(((io.smallrye.config.ConfigValue) original).hasProblems());
            assertTrue(original.getProblems().size() == 2);
            assertNull(original.getValue(), "Value must be null when problems are present");
            // Invoke noProblems()
            ConfigValue cleaned = ((io.smallrye.config.ConfigValue) original).noProblems();
            // Expectations
            assertTrue(cleaned.getProblems().isEmpty(), "Problems list must be empty");
            assertFalse(((io.smallrye.config.ConfigValue) cleaned).hasProblems(), "hasProblems() must be false");
            assertEquals(original.getName(), cleaned.getName(), "Name must be unchanged");
            assertEquals(original.getRawValue(), cleaned.getRawValue(), "Raw value must be unchanged");
            assertEquals(original.getProfile(), cleaned.getProfile(), "Profile must be unchanged");
            assertEquals(original.getConfigSourceName(), cleaned.getConfigSourceName(), "Config source name unchanged");
            assertEquals(original.getConfigSourceOrdinal(), cleaned.getConfigSourceOrdinal(), "Config source ordinal unchanged");
            assertEquals(original.getConfigSourcePosition(), cleaned.getConfigSourcePosition(), "Config source position unchanged");
            assertEquals(original.getLineNumber(), cleaned.getLineNumber(), "Line number unchanged");
            // value stays null (builder does not restore it)
            assertNull(cleaned.getValue(), "Value must stay null after clearing problems");
            // new instance but logically equal (equals should ignore problems)
            assertNotSame(original, cleaned, "Returned instance must be a new object");
            assertEquals(original, cleaned, "Logical equality must hold after clearing problems");
        }

        @Test
        void originalWithoutProblemsRemainsEqualAfterNoProblems() {
            ConfigValue original = ConfigValue.builder().withName("clean.prop").withValue("value").withRawValue("raw").withProfile("test").withConfigSourceName("src").withConfigSourceOrdinal(150).withConfigSourcePosition(2).withLineNumber(// no problems set
            10).build();
            // Sanity check
            assertFalse(((io.smallrye.config.ConfigValue) original).hasProblems());
            assertTrue(original.getProblems().isEmpty());
            ConfigValue after = ((io.smallrye.config.ConfigValue) original).noProblems();
            assertTrue(after.getProblems().isEmpty(), "Problems list must stay empty");
            assertFalse(((io.smallrye.config.ConfigValue) after).hasProblems());
            assertEquals(original.getValue(), after.getValue(), "Value unchanged");
            assertEquals(original.getName(), after.getName(), "Name unchanged");
            assertEquals(original.getRawValue(), after.getRawValue(), "Raw value unchanged");
            assertEquals(original.getProfile(), after.getProfile(), "Profile unchanged");
            assertEquals(original.getConfigSourceName(), after.getConfigSourceName(), "Config source name unchanged");
            assertEquals(original.getConfigSourceOrdinal(), after.getConfigSourceOrdinal(), "Config source ordinal unchanged");
            assertEquals(original.getConfigSourcePosition(), after.getConfigSourcePosition(), "Config source position unchanged");
            assertEquals(original.getLineNumber(), after.getLineNumber(), "Line number unchanged");
            assertNotSame(original, after, "Returned instance must be a new object");
            assertEquals(original, after, "Logical equality must hold");
        }

        @Test
        void profileFieldsPreservedAfterNoProblems() {
            ConfigValue original = ConfigValue.builder().withName("%dev.my.prop").withValue("123").withRawValue("123").withProfile("dev").noProblems().build();
            ConfigValue after = ((io.smallrye.config.ConfigValue) original).noProblems();
            assertTrue(after.getProblems().isEmpty());
            assertEquals("%dev.my.prop", after.getName(), "Profiled name unchanged");
            assertEquals("dev", after.getProfile(), "Profile unchanged");
        }

        @Test
        void originalProblemsFieldNullBecomesEmptyAfterNoProblems() {
            // Build without ever touching problems (builder never called withProblems/addProblem/noProblems)
            ConfigValue original = ConfigValue.builder().withName("null.problems").withValue("val").build();
            // Using reflection to verify that the internal field is indeed null (optional sanity check)
            // Not required for the test logic, but demonstrates the scenario.
            // The builder does not set problems, so it stays null inside ConfigValue.
            ConfigValue after = ((io.smallrye.config.ConfigValue) original).noProblems();
            assertTrue(after.getProblems().isEmpty(), "Problems list must be empty after call");
            assertNotNull(after.getProblems(), "Problems list must be non‑null");
            assertEquals(original.getName(), after.getName(), "Name unchanged");
            assertEquals(original.getValue(), after.getValue(), "Value unchanged");
            assertNotSame(original, after, "New instance expected");
            assertEquals(original, after, "Logical equality must hold");
        }

        @Test
        void lineNumberAndConfigSourceMetadataPreserved() {
            ConfigValue original = ConfigValue.builder().withName("meta.prop").withValue("val").withConfigSourceName("mySource").withConfigSourceOrdinal(250).withConfigSourcePosition(3).withLineNumber(42).build();
            ConfigValue after = ((io.smallrye.config.ConfigValue) original).noProblems();
            assertEquals(42, after.getLineNumber(), "Line number unchanged");
            assertEquals("mySource", after.getConfigSourceName(), "Config source name unchanged");
            assertEquals(250, after.getConfigSourceOrdinal(), "Config source ordinal unchanged");
            assertEquals(3, after.getConfigSourcePosition(), "Config source position unchanged");
            assertTrue(after.getProblems().isEmpty());
            assertNotSame(original, after);
            assertEquals(original, after);
        }
    }

    @Nested
    class IdempotenceTests {

        @Test
        void noProblemsIsIdempotent() {
            ConfigValue original = ConfigValue.builder().withName("idempotent.prop").withValue("val").build();
            ConfigValue first = ((io.smallrye.config.ConfigValue) original).noProblems();
            ConfigValue second = ((io.smallrye.config.ConfigValue) first).noProblems();
            // Both results must be different objects from each other and from the original
            assertNotSame(original, first, "First call must return a new instance");
            assertNotSame(first, second, "Second call must return a new instance");
            assertNotSame(original, second, "Second call must not be the original");
            // All must report empty problems and be logically equal
            assertTrue(first.getProblems().isEmpty());
            assertTrue(second.getProblems().isEmpty());
            assertEquals(original, first, "First result equals original");
            assertEquals(original, second, "Second result equals original");
            assertEquals(first, second, "Both results are equal to each other");
        }
    }

    @Nested
    class EmptyListImmutabilityTests {

        @Test
        void problemsListIsImmutable() {
            ConfigValue cv = ConfigValue.builder().withName("immutable.prop").withValue("val").noProblems().build();
            List<ConfigValidationException.Problem> problems = cv.getProblems();
            assertTrue(problems.isEmpty(), "Problems list should be empty");
            assertThrows(UnsupportedOperationException.class, () -> problems.add(mockProblem()), "Adding to the problems list must throw UnsupportedOperationException");
        }

        @Test
        void sameEmptyListInstanceIsUsedWhenAlreadyEmpty() {
            ConfigValue original = ConfigValue.builder().withName("same.empty").withValue("val").noProblems().build();
            ConfigValue after = ((io.smallrye.config.ConfigValue) original).noProblems();
            assertSame(Collections.emptyList(), after.getProblems(), "The problems list must be the exact singleton returned by Collections.emptyList()");
        }
    }

    @Nested
    class NullNameExceptionTest {

        @Test
        void nullNameCausesNullPointerExceptionOnNoProblems() {
            // Build a ConfigValue with a null name – the builder itself does not throw,
            // but the constructor (invoked via from().build()) validates the name.
            ConfigValue withNullName = ConfigValue.builder().withName(null).withValue("val").build();
            // The instance creation succeeds because the validation occurs later.
            // Calling noProblems() triggers the validation that leads to NPE.
            assertThrows(NullPointerException.class, () -> ((io.smallrye.config.ConfigValue) withNullName).noProblems(), "Calling noProblems() on a ConfigValue with a null name must throw NullPointerException");
        }
    }

    /**
     * Builds a {@link ConfigValue} with the supplied arguments.
     */
    private ConfigValue buildConfigValue(String name, String value, String rawValue, String profile, String configSourceName, int configSourceOrdinal, int configSourcePosition, int lineNumber, List<ConfigValidationException.Problem> problems) {
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder().withName(name).withValue(value).withRawValue(rawValue).withProfile(profile).withConfigSourceName(configSourceName).withConfigSourceOrdinal(configSourceOrdinal).withConfigSourcePosition(configSourcePosition).withLineNumber(lineNumber);
        if (problems != null) {
            builder.withProblems(problems);
        }
        return builder.build();
    }

    /**
     * Returns a mock {@link ConfigValidationException.Problem}.
     */
    private ConfigValidationException.Problem mockProblem() {
        return mock(ConfigValidationException.Problem.class);
    }

    /**
     * Verify that a {@link ConfigValue} built with {@code noProblems()} indeed has an empty
     * problems list and retains its other properties (name, value, etc.).
     */
    @Test
    void builderNoProblemsCreatesEmptyProblemList() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("1234").noProblems().build();
        // The builder explicitly set an empty problem list.
        assertTrue(cv.getProblems().isEmpty(), "Problems list should be empty");
        assertFalse(((io.smallrye.config.ConfigValue) cv).hasProblems(), "hasProblems() must be false");
        assertEquals("1234", cv.getValue(), "Value should be preserved");
        assertEquals("my.prop", cv.getName(), "Name should be preserved");
    }

    /**
     * When the original {@link ConfigValue} contains problems, calling {@code noProblems()}
     * must return a new instance without problems. Because the original builder had problems,
     * the original value is {@code null}; the returned instance also has a {@code null}
     * value (the builder does not restore a value that was cleared during construction).
     */
    @Test
    void noProblemsClearsExistingProblems() {
        // Create a mock Problem instance – the concrete implementation is not relevant for the test.
        ConfigValidationException.Problem mockProblem = mock(ConfigValidationException.Problem.class);
        List<ConfigValidationException.Problem> problemList = Collections.singletonList(mockProblem);
        // Build a ConfigValue that *does* have problems. The builder will set the value to null.
        ConfigValue withProblems = ConfigValue.builder().withName("problem.prop").withProblems(problemList).build();
        // Sanity check: the built instance should report problems.
        assertTrue(((io.smallrye.config.ConfigValue) withProblems).hasProblems(), "Original ConfigValue must report having problems");
        assertTrue(withProblems.getProblems().size() > 0, "Original problems list should not be empty");
        assertNull(withProblems.getValue(), "Value should be null when problems are present");
        // Invoke the method under test.
        ConfigValue cleared = ((io.smallrye.config.ConfigValue) withProblems).noProblems();
        // The returned instance must have no problems and an empty list.
        assertFalse(((io.smallrye.config.ConfigValue) cleared).hasProblems(), "Returned ConfigValue must report having no problems");
        assertTrue(cleared.getProblems().isEmpty(), "Returned problems list must be empty");
        // The value remains null because the original builder cleared it when problems existed.
        assertNull(cleared.getValue(), "Value should stay null after clearing problems");
        // Name and other metadata should be preserved.
        assertEquals("problem.prop", cleared.getName(), "Name should be preserved after clearing problems");
    }
}
