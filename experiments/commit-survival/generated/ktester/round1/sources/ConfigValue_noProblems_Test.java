package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.jupiter.api.extension.ExtendWith;
import static io.smallrye.config.ConfigValidationException.Problem;

@ExtendWith(MockitoExtension.class)
class ConfigValue_noProblems_Test {

    /**
     * Asserts that the supplied list is immutable (adds must throw).
     */
    private static void assertImmutableList(List<?> list) {
        // Adding null works for any generic type and will still trigger
        // UnsupportedOperationException if the list is immutable.
        assertThrows(UnsupportedOperationException.class, () -> list.add(null), "Problems list should be immutable");
    }

    /**
     * Creates a mutable list with the given number of mock {@link Problem}s.
     */
    private static List<Problem> mutableProblemList(int count) {
        List<Problem> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            list.add(mock(Problem.class));
        }
        return list;
    }

    @Test
    void noProblemsOnAProblemFreeConfigValue() {
        // Build a ConfigValue that already has no problems
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("someValue").build();
        // Preconditions
        assertFalse(original.hasProblems(), "original should have no problems");
        assertEquals(List.of(), original.getProblems(), "problem list should be empty");
        // Invoke the method under test
        ConfigValue result = original.noProblems();
        // Verify that a *new* instance is returned
        assertNotSame(original, result, "noProblems should return a new instance");
        // The result must also be problem‑free
        assertFalse(result.hasProblems(), "result should have no problems");
        assertEquals(List.of(), result.getProblems(), "result problem list should be empty");
        // Equality contract – the two objects are considered equal (problems are ignored)
        assertEquals(original, result, "original and result should be equal");
        // The value and name must be preserved
        assertEquals(original.getName(), result.getName());
        assertEquals(original.getValue(), result.getValue());
    }

    @Test
    void noProblemsClearsExistingProblems() {
        // Create a mock Problem – we do not need any behaviour from it
        Problem mockProblem = mock(Problem.class);
        // Build a ConfigValue that contains a problem (the builder will nullify the value)
        ConfigValue withProblems = ConfigValue.builder().withName("my.prop").withValue("valueThatWillBeNullified").addProblem(mockProblem).build();
        // Verify the builder's contract: a ConfigValue that has problems reports hasProblems()
        assertTrue(withProblems.hasProblems(), "ConfigValue should report having problems");
        assertFalse(withProblems.getValue() != null, "Value should be null because problems are present");
        // Call noProblems() – this should produce a new ConfigValue without problems
        ConfigValue cleaned = withProblems.noProblems();
        // The new instance must not have any problems
        assertFalse(cleaned.hasProblems(), "Cleaned ConfigValue should have no problems");
        assertEquals(List.of(), cleaned.getProblems(), "Problem list must be empty after noProblems()");
        // The name must be preserved
        assertEquals(withProblems.getName(), cleaned.getName());
        // Because the original value was nullified by the presence of problems,
        // the cleaned instance will also have a null value (the builder does not restore it).
        assertNull(cleaned.getValue(), "Value remains null because the original value was lost");
        // Equality – problems are ignored in equals, so the two objects are equal
        assertEquals(withProblems, cleaned, "Objects should be equal despite the original having problems");
    }

    @Test
    void noProblems_onProblemFreeConfigValue_allFieldsPreserved() {
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("originalValue").withProfile("dev").withConfigSourceName("mySource").withConfigSourceOrdinal(100).withConfigSourcePosition(2).withLineNumber(10).withExtendedExpressionHandler("handler").build();
        // Preconditions
        assertFalse(original.hasProblems());
        assertEquals(0, original.getProblems().size());
        ConfigValue result = original.noProblems();
        // New instance
        assertNotSame(original, result, "noProblems must return a new instance");
        // Problems list empty & immutable
        assertFalse(result.hasProblems());
        assertEquals(0, result.getProblems().size());
        assertImmutableList(result.getProblems());
        // All fields must be identical
        assertEquals(original.getName(), result.getName());
        assertEquals(original.getValue(), result.getValue());
        assertEquals(original.getProfile(), result.getProfile());
        assertEquals(original.getConfigSourceName(), result.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), result.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), result.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), result.getLineNumber());
        assertEquals(original.getExtendedExpressionHandler(), result.getExtendedExpressionHandler());
    }

    @Test
    void noProblems_clearsExistingProblems_preservesOtherAttributes() {
        // Build a ConfigValue that *has* problems
        Problem p1 = mock(Problem.class);
        ConfigValue withProblems = ConfigValue.builder().withName("my.prop").withValue("originalValue").withProfile("prod").withConfigSourceName("sourceA").withConfigSourceOrdinal(200).withConfigSourcePosition(5).withLineNumber(42).addProblem(p1).build();
        // Builder nullifies the value when problems are present
        assertTrue(withProblems.hasProblems());
        assertNull(withProblems.getValue(), "Value should be null because problems were present during build");
        ConfigValue cleaned = withProblems.noProblems();
        // Problems cleared & immutable
        assertFalse(cleaned.hasProblems());
        assertEquals(0, cleaned.getProblems().size());
        assertImmutableList(cleaned.getProblems());
        // All other attributes must be preserved
        assertEquals(withProblems.getName(), cleaned.getName());
        assertEquals(withProblems.getProfile(), cleaned.getProfile());
        assertEquals(withProblems.getConfigSourceName(), cleaned.getConfigSourceName());
        assertEquals(withProblems.getConfigSourceOrdinal(), cleaned.getConfigSourceOrdinal());
        assertEquals(withProblems.getConfigSourcePosition(), cleaned.getConfigSourcePosition());
        assertEquals(withProblems.getLineNumber(), cleaned.getLineNumber());
        assertEquals(withProblems.getExtendedExpressionHandler(), cleaned.getExtendedExpressionHandler());
        // The value stays null (original value was lost when the ConfigValue was built)
        assertNull(cleaned.getValue());
    }

    @Test
    void noProblems_whenProblemsFieldWasNeverInitialised() {
        ConfigValue original = ConfigValue.builder().withName("simple.key").withValue("someValue").withConfigSourceName("defaultSource").withConfigSourceOrdinal(0).withConfigSourcePosition(0).withLineNumber(-1).build();
        // Preconditions: problems field is null -> getProblems() should return empty list
        assertFalse(original.hasProblems());
        assertEquals(0, original.getProblems().size());
        ConfigValue result = original.noProblems();
        // New instance, empty immutable problems list
        assertNotSame(original, result);
        assertFalse(result.hasProblems());
        assertEquals(0, result.getProblems().size());
        assertImmutableList(result.getProblems());
        // All other fields unchanged
        assertEquals(original.getName(), result.getName());
        assertEquals(original.getValue(), result.getValue());
        assertEquals(original.getProfile(), result.getProfile());
        assertEquals(original.getConfigSourceName(), result.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), result.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), result.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), result.getLineNumber());
        assertEquals(original.getExtendedExpressionHandler(), result.getExtendedExpressionHandler());
    }

    @Test
    void noProblems_onExplicitEmptyProblemsList() {
        ConfigValue original = ConfigValue.builder().withName("my.empty.prop").withValue("explicitEmpty").withProfile("test").withConfigSourceName("emptySource").withConfigSourceOrdinal(10).withConfigSourcePosition(1).withLineNumber(0).withProblems(// explicit empty problems list
        List.of()).build();
        // Preconditions
        assertFalse(original.hasProblems());
        assertEquals(0, original.getProblems().size());
        assertImmutableList(original.getProblems());
        ConfigValue result = original.noProblems();
        // Must be a *different* instance
        assertNotSame(original, result, "Result must be a different instance");
        // Problems list still empty and immutable
        assertFalse(result.hasProblems());
        assertEquals(0, result.getProblems().size());
        assertImmutableList(result.getProblems());
        // All other fields must be identical
        assertEquals(original.getName(), result.getName());
        assertEquals(original.getValue(), result.getValue());
        assertEquals(original.getProfile(), result.getProfile());
        assertEquals(original.getConfigSourceName(), result.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), result.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), result.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), result.getLineNumber());
        assertEquals(original.getExtendedExpressionHandler(), result.getExtendedExpressionHandler());
    }

    @Test
    void noProblems_clearsMultipleProblems_andMakesListImmutable() {
        List<Problem> mutableProblems = mutableProblemList(3);
        ConfigValue original = ConfigValue.builder().withName("complex.prop").withValue("originalWithProblems").withProfile("prod").withConfigSourceName("sourceB").withConfigSourceOrdinal(300).withConfigSourcePosition(7).withLineNumber(99).withExtendedExpressionHandler("handlerX").withProblems(mutableProblems).build();
        // Builder nullifies the value because problems are present
        assertTrue(original.hasProblems());
        assertNull(original.getValue());
        ConfigValue cleaned = original.noProblems();
        // Problems cleared, list immutable
        assertFalse(cleaned.hasProblems());
        assertEquals(0, cleaned.getProblems().size());
        assertImmutableList(cleaned.getProblems());
        // All other metadata unchanged
        assertEquals(original.getName(), cleaned.getName());
        assertEquals(original.getProfile(), cleaned.getProfile());
        assertEquals(original.getConfigSourceName(), cleaned.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), cleaned.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), cleaned.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), cleaned.getLineNumber());
        assertEquals(original.getExtendedExpressionHandler(), cleaned.getExtendedExpressionHandler());
        // New instance
        assertNotSame(original, cleaned);
    }

    @Test
    void noProblems_onProfiledNameKeepsProfileAndMakesProblemsImmutable() {
        ConfigValue original = ConfigValue.builder().withName("%dev.my.prop").withValue("profiledValue").withProfile("dev").withConfigSourceName("profileSource").withConfigSourceOrdinal(50).withConfigSourcePosition(3).withLineNumber(5).build();
        assertFalse(original.hasProblems());
        ConfigValue result = original.noProblems();
        // New instance, empty immutable problems list
        assertNotSame(original, result);
        assertFalse(result.hasProblems());
        assertEquals(0, result.getProblems().size());
        assertImmutableList(result.getProblems());
        // Name and derived profile unchanged
        assertEquals("%dev.my.prop", result.getName());
        assertEquals("dev", result.getProfile());
        // Other fields unchanged
        assertEquals(original.getConfigSourceName(), result.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), result.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), result.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), result.getLineNumber());
    }

    @Test
    void noProblems_isIdempotent_whenCalledTwice() {
        ConfigValue first = ConfigValue.builder().withName("idempotent.prop").withValue("someValue").build();
        ConfigValue afterFirstCall = first.noProblems();
        // First call must give a new instance with empty immutable problems list
        assertNotSame(first, afterFirstCall);
        assertFalse(afterFirstCall.hasProblems());
        assertEquals(0, afterFirstCall.getProblems().size());
        assertImmutableList(afterFirstCall.getProblems());
        // Second call on the result must return the *same* instance (idempotent)
        ConfigValue afterSecondCall = afterFirstCall.noProblems();
        assertSame(afterFirstCall, afterSecondCall, "Second call should return the same instance as the first call");
        assertFalse(afterSecondCall.hasProblems());
        assertEquals(0, afterSecondCall.getProblems().size());
        assertImmutableList(afterSecondCall.getProblems());
    }

    @Test
    void noProblems_returnsDifferentReferenceWhenOriginalHasNoProblems() {
        ConfigValue original = ConfigValue.builder().withName("any.prop").withValue("anyValue").build();
        ConfigValue result = original.noProblems();
        assertNotSame(original, result, "Result must be a different object reference");
        assertFalse(result.hasProblems());
        assertEquals(0, result.getProblems().size());
        assertImmutableList(result.getProblems());
        // Verify that all visible fields are equal
        assertEquals(original.getName(), result.getName());
        assertEquals(original.getValue(), result.getValue());
        assertEquals(original.getProfile(), result.getProfile());
        assertEquals(original.getConfigSourceName(), result.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), result.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), result.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), result.getLineNumber());
        assertEquals(original.getExtendedExpressionHandler(), result.getExtendedExpressionHandler());
    }
}
