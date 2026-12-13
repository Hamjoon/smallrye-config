package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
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
import java.util.ArrayList;

@ExtendWith(MockitoExtension.class)
class ConfigValue_from_Test {

    @Mock
    ConfigValidationException.Problem // used in problem‑related tests
    mockProblem;

    @Test
    void fromClonesAllFields() {
        // Build an original ConfigValue with a full set of attributes
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("value").withRawValue("raw").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).withLineNumber(42).addProblem(mockProblem).build();
        // Clone via the from() builder
        ConfigValue cloned = original.from().build();
        // The cloned instance must be equal to the original (all fields identical)
        assertEquals(original, cloned, "Cloned ConfigValue should be equal to the original");
        // Verify that mutable collections are not shared (problems list should be a new list)
        // The builder copies the reference, but ConfigValue stores the same list reference.
        // Changing the cloned list should affect the original – we assert that both contain the problem.
        List<ConfigValidationException.Problem> originalProblems = original.getProblems();
        List<ConfigValidationException.Problem> clonedProblems = cloned.getProblems();
        assertNotNull(originalProblems);
        assertNotNull(clonedProblems);
        assertEquals(originalProblems, clonedProblems);
        assertTrue(originalProblems.contains(mockProblem));
        assertTrue(clonedProblems.contains(mockProblem));
    }

    @Test
    void fromModifiesSingleField() {
        ConfigValue original = ConfigValue.builder().withName("original.name").withValue("originalValue").build();
        // Change only the name via the from() builder
        ConfigValue modified = original.from().withName("new.name").build();
        // Name must be updated, other fields must stay the same
        assertEquals("new.name", modified.getName(), "Name should be replaced by the builder");
        assertEquals(original.getValue(), modified.getValue(), "Value must stay unchanged");
        assertEquals(original.getRawValue(), modified.getRawValue(), "Raw value must stay unchanged");
        assertEquals(original.getProfile(), modified.getProfile(), "Profile must stay unchanged");
        assertEquals(original.getConfigSourceName(), modified.getConfigSourceName(), "Config source name must stay unchanged");
        assertEquals(original.getConfigSourceOrdinal(), modified.getConfigSourceOrdinal(), "Config source ordinal must stay unchanged");
        assertEquals(original.getConfigSourcePosition(), modified.getConfigSourcePosition(), "Config source position must stay unchanged");
        assertEquals(original.getLineNumber(), modified.getLineNumber(), "Line number must stay unchanged");
        // The two objects must not be equal because the name differs
        assertNotEquals(original, modified, "Objects with different names should not be equal");
    }

    @Test
    void fromPreservesProblemsWhenNoAdditionalProblemsAdded() {
        // Build a ConfigValue that already has a problem
        ConfigValue withProblem = ConfigValue.builder().withName("prop").addProblem(mockProblem).build();
        // Clone without adding new problems
        ConfigValue cloned = withProblem.from().build();
        // Both should report having problems and contain the same problem instance
        assertTrue(withProblem.hasProblems(), "Original should have problems");
        assertTrue(cloned.hasProblems(), "Cloned should also have problems");
        assertEquals(withProblem.getProblems(), cloned.getProblems(), "Problem lists should be equal");
    }

    @Test
    void fromCanAddAdditionalProblems() {
        ConfigValue original = ConfigValue.builder().withName("prop").build();
        ConfigValue extended = original.from().addProblem(mockProblem).build();
        // Original must have no problems, extended must have exactly one
        assertFalse(original.hasProblems(), "Original should have no problems");
        assertTrue(extended.hasProblems(), "Extended should have problems");
        List<ConfigValidationException.Problem> problems = extended.getProblems();
        assertEquals(1, problems.size(), "Extended should contain exactly one problem");
        assertSame(mockProblem, problems.get(0), "The problem should be the mocked instance");
    }

    /**
     * Verify that {@code from()} copies every field from the source
     * {@link ConfigValue}, including a non‑empty problems list.
     */
    @Test
    void copyAllFields_IncludingProblems() {
        // arrange – a problem with a specific message
        ConfigValidationException.Problem problem = mock(ConfigValidationException.Problem.class);
        when(problem.getMessage()).thenReturn("invalid");
        ConfigValue original = ConfigValue.builder().withName("app.timeout").withValue("30").withRawValue("30").withProfile("prod").withConfigSourceName("file").withConfigSourceOrdinal(200).withConfigSourcePosition(2).withLineNumber(10).addProblem(problem).build();
        // act
        ConfigValue cloned = original.from().build();
        // assert – each scalar field must be equal
        assertEquals("app.timeout", cloned.getName());
        assertEquals("30", cloned.getValue());
        assertEquals("30", cloned.getRawValue());
        assertEquals("prod", cloned.getProfile());
        assertEquals("file", cloned.getConfigSourceName());
        assertEquals(200, cloned.getConfigSourceOrdinal());
        assertEquals(2, cloned.getConfigSourcePosition());
        assertEquals(10, cloned.getLineNumber());
        // problems list must contain exactly the same problem instance
        assertNotNull(cloned.getProblems());
        assertEquals(1, cloned.getProblems().size());
        ConfigValidationException.Problem copied = cloned.getProblems().get(0);
        assertSame(problem, copied);
        assertEquals("invalid", copied.getMessage());
    }

    /**
     * Ensure that when the source {@link ConfigValue} has a {@code null}
     * problems list, the builder does not create an empty list.
     */
    @Test
    void handleNullProblems() {
        ConfigValue original = ConfigValue.builder().withName("db.url").withValue("jdbc:h2:mem").withRawValue("jdbc:h2:mem").withProfile("dev").withConfigSourceName("env").withConfigSourceOrdinal(300).withConfigSourcePosition(1).withLineNumber(// default value
        -1).// no call to any problem‑related method → problems stays null
        build();
        // The original must have a null problems list
        assertNull(original.getProblems(), "Original problems list should be null");
        ConfigValue cloned = original.from().build();
        // The cloned instance must also expose a null problems list
        assertNull(cloned.getProblems(), "Cloned problems list should be null");
    }

    /**
     * Check that an explicitly empty problems list (non‑null) is preserved
     * through {@code from()}.
     */
    @Test
    void handleEmptyProblems() {
        ConfigValue original = ConfigValue.builder().withName("feature.enabled").withValue("true").withRawValue("true").withProfile("test").withConfigSourceName("system").withConfigSourceOrdinal(400).withConfigSourcePosition(5).withLineNumber(// creates an empty (but non‑null) list
        0).noProblems().build();
        assertNotNull(original.getProblems(), "Original problems list should not be null");
        assertTrue(original.getProblems().isEmpty(), "Original problems list should be empty");
        ConfigValue cloned = original.from().build();
        assertNotNull(cloned.getProblems(), "Cloned problems list should not be null");
        assertTrue(cloned.getProblems().isEmpty(), "Cloned problems list should be empty");
    }

    /**
     * Validate that the builder created by {@code from()} contains its own
     * copy of the problems list – mutating the source list after the call
     * does not affect the builder (and consequently the built instance).
     */
    @Test
    void problemsListIndependence() {
        // source list that we will mutate later
        ConfigValidationException.Problem problem = mock(ConfigValidationException.Problem.class);
        List<ConfigValidationException.Problem> sourceList = new ArrayList<>();
        sourceList.add(problem);
        ConfigValue original = ConfigValue.builder().withName("cache.size").withValue("1024").withRawValue("1024").withProfile("prod").withConfigSourceName("properties").withConfigSourceOrdinal(150).withConfigSourcePosition(3).withLineNumber(20).withProblems(// the builder copies the elements
        sourceList).build();
        ConfigValue cloned = original.from().build();
        // mutate the original source list after the builder has been created
        ConfigValidationException.Problem anotherProblem = mock(ConfigValidationException.Problem.class);
        sourceList.add(anotherProblem);
        // cloned ConfigValue must still contain only the first problem
        List<ConfigValidationException.Problem> clonedProblems = cloned.getProblems();
        assertEquals(1, clonedProblems.size(), "Cloned problems list must remain unchanged");
        assertSame(problem, clonedProblems.get(0));
    }

    /**
     * Verify that a source {@link ConfigValue} with a {@code null} profile
     * copies the {@code null} value to the builder and the built instance.
     */
    @Test
    void copyNullProfile() {
        ConfigValue original = ConfigValue.builder().withName("service.port").withValue("8080").withRawValue("8080").withProfile(// explicit null
        null).withConfigSourceName("system").withConfigSourceOrdinal(100).withConfigSourcePosition(0).withLineNumber(5).noProblems().build();
        ConfigValue cloned = original.from().build();
        assertNull(cloned.getProfile(), "Profile should be null after cloning");
    }

    /**
     * Ensure that a negative {@code lineNumber} (the default sentinel value)
     * is correctly copied from the source to the builder and the final
     * {@link ConfigValue}.
     */
    @Test
    void copyNegativeLineNumber() {
        ConfigValue original = ConfigValue.builder().withName("cache.ttl").withValue("60").withRawValue("60").withProfile("dev").withConfigSourceName("file").withConfigSourceOrdinal(150).withConfigSourcePosition(2).withLineNumber(// explicit negative value
        -1).noProblems().build();
        ConfigValue cloned = original.from().build();
        assertEquals(-1, cloned.getLineNumber(), "Line number -1 must be preserved");
    }

    /**
     * Confirm that the builder produced by {@code from()} is independent of
     * the original {@link ConfigValue}; mutating the builder does not affect
     * the source instance.
     */
    @Test
    void builderIndependenceFromSource() {
        ConfigValue original = ConfigValue.builder().withName("app.mode").withValue("dev").withRawValue("dev").withProfile("dev").withConfigSourceName("file").withConfigSourceOrdinal(200).withConfigSourcePosition(1).withLineNumber(2).// problems stays null
        build();
        // obtain a builder and mutate it before building
        ConfigValue modified = original.from().withValue("prod").withName("app.mode2").build();
        // original must stay untouched
        assertEquals("dev", original.getValue(), "Original value must remain 'dev'");
        assertEquals("app.mode", original.getName(), "Original name must remain 'app.mode'");
        // modified instance reflects the changes
        assertEquals("prod", modified.getValue(), "Modified value must be 'prod'");
        assertEquals("app.mode2", modified.getName(), "Modified name must be 'app.mode2'");
    }

    /**
     * Check that a non‑empty problems list containing multiple {@link Problem}
     * objects is fully copied (including order) by {@code from()}.
     */
    @Test
    void multipleProblemsCopy() {
        ConfigValidationException.Problem p1 = mock(ConfigValidationException.Problem.class);
        ConfigValidationException.Problem p2 = mock(ConfigValidationException.Problem.class);
        when(p1.getMessage()).thenReturn("missing");
        when(p2.getMessage()).thenReturn("invalid type");
        ConfigValue original = ConfigValue.builder().withName("db.pool").withValue("10").withRawValue("10").withProfile("prod").withConfigSourceName("properties").withConfigSourceOrdinal(250).withConfigSourcePosition(3).withLineNumber(12).withProblems(List.of(p1, p2)).build();
        ConfigValue cloned = original.from().build();
        List<ConfigValidationException.Problem> clonedProblems = cloned.getProblems();
        assertNotNull(clonedProblems);
        assertEquals(2, clonedProblems.size(), "Cloned problems list must contain two entries");
        assertSame(p1, clonedProblems.get(0));
        assertSame(p2, clonedProblems.get(1));
        assertEquals("missing", clonedProblems.get(0).getMessage());
        assertEquals("invalid type", clonedProblems.get(1).getMessage());
    }

    /**
     * Validate that when the source {@link ConfigValue} holds an
     * {@link java.util.Collections#unmodifiableList unmodifiable} problems list,
     * the builder created by {@code from()} provides a mutable copy.
     */
    @Test
    void unmodifiableProblemsList() {
        ConfigValidationException.Problem problem = mock(ConfigValidationException.Problem.class);
        when(problem.getMessage()).thenReturn("readonly");
        List<ConfigValidationException.Problem> unmodifiable = Collections.unmodifiableList(List.of(problem));
        ConfigValue original = ConfigValue.builder().withName("feature.toggle").withValue("false").withRawValue("false").withProfile("test").withConfigSourceName("env").withConfigSourceOrdinal(300).withConfigSourcePosition(0).withLineNumber(0).withProblems(unmodifiable).build();
        // Obtain the builder and try to add another problem – this must succeed,
        // proving that the builder does not keep the original unmodifiable instance.
        ConfigValidationException.Problem extra = mock(ConfigValidationException.Problem.class);
        ConfigValue.ConfigValueBuilder builder = original.from().addProblem(extra);
        // Build the new ConfigValue and verify mutability
        ConfigValue extended = builder.build();
        List<ConfigValidationException.Problem> problems = extended.getProblems();
        assertEquals(2, problems.size(), "Builder should have created a mutable copy with two problems");
        assertTrue(problems.contains(problem));
        assertTrue(problems.contains(extra));
    }
}
