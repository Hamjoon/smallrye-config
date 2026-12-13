package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.List;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.util.ArrayList;

@ExtendWith(MockitoExtension.class)
class ConfigValue_withProblems_Test {

    /**
     * Verify that {@code withProblems(List<Problem>)} adds the supplied problems,
     * nullifies the value (as per builder logic) and that the original instance
     * remains unchanged.
     */
    @Test
    void withProblemsAddsProblemsAndNullifiesValue() {
        ConfigValue original = io.smallrye.config.ConfigValue.builder().withName("my.prop").withValue("originalValue").build();
        ConfigValidationException.Problem problem = mock(ConfigValidationException.Problem.class);
        List<ConfigValidationException.Problem> problemList = Collections.singletonList(problem);
        ConfigValue withProblems = ((io.smallrye.config.ConfigValue) original).withProblems(problemList);
        assertNull(withProblems.getValue(), "Value must be null when problems are present");
        assertTrue(((io.smallrye.config.ConfigValue) withProblems).hasProblems(), "ConfigValue should report having problems");
        List<ConfigValidationException.Problem> problems = ((io.smallrye.config.ConfigValue) withProblems).getProblems();
        assertEquals(1, problems.size(), "Exactly one problem should be stored");
        assertSame(problem, problems.get(0), "Stored problem should be the one supplied");
        assertEquals("originalValue", original.getValue(), "Original ConfigValue must retain its value");
        assertFalse(((io.smallrye.config.ConfigValue) original).hasProblems(), "Original ConfigValue must not have problems");
    }

    /**
     * Verify that passing {@code null} to {@code withProblems} does not modify the
     * ConfigValue and does not introduce any problems.
     */
    @Test
    void withProblemsNullInputIsNoOp() {
        ConfigValue original = io.smallrye.config.ConfigValue.builder().withName("my.prop").withValue("someValue").noProblems().build();
        ConfigValue result = ((io.smallrye.config.ConfigValue) original).withProblems(null);
        assertEquals(original.getName(), result.getName());
        assertEquals(original.getValue(), result.getValue());
        assertEquals(original.getRawValue(), result.getRawValue());
        assertEquals(((io.smallrye.config.ConfigValue) original).hasProblems(), ((io.smallrye.config.ConfigValue) result).hasProblems(), "Problem presence must be unchanged");
        assertTrue(((io.smallrye.config.ConfigValue) result).getProblems() == null || ((io.smallrye.config.ConfigValue) result).getProblems().isEmpty(), "Resulting ConfigValue must have no problems");
    }

    @Test
    void withProblemsEmptyListDoesNotNullifyValue() {
        ConfigValue original = io.smallrye.config.ConfigValue.builder().withName("empty.list.test").withValue("keepMe").build();
        ConfigValue result = ((io.smallrye.config.ConfigValue) original).withProblems(Collections.emptyList());
        assertEquals("keepMe", result.getValue(), "Value must remain unchanged for empty problem list");
        List<ConfigValidationException.Problem> problems = ((io.smallrye.config.ConfigValue) result).getProblems();
        assertTrue(problems == null || problems.isEmpty(), "Problems list should be empty");
        assertEquals("keepMe", original.getValue(), "Original ConfigValue must stay unchanged");
    }

    @Test
    void withProblemsNonEmptyListNullifiesValueAndStoresProblem() {
        ConfigValue original = io.smallrye.config.ConfigValue.builder().withName("non.empty.test").withValue("original").build();
        ConfigValidationException.Problem problem = mock(ConfigValidationException.Problem.class);
        when(problem.getMessage()).thenReturn("invalid configuration");
        List<ConfigValidationException.Problem> list = Collections.singletonList(problem);
        ConfigValue result = ((io.smallrye.config.ConfigValue) original).withProblems(list);
        assertNull(result.getValue(), "Value must be null when problems are present");
        List<ConfigValidationException.Problem> stored = ((io.smallrye.config.ConfigValue) result).getProblems();
        assertNotNull(stored, "Problems list must not be null");
        assertEquals(1, stored.size(), "Exactly one problem should be stored");
        assertSame(problem, stored.get(0), "Stored problem should be the supplied instance");
        assertEquals("invalid configuration", stored.get(0).getMessage(), "Problem message must match");
    }

    @Test
    void withProblemsMergesWithExistingProblems() {
        ConfigValidationException.Problem first = mock(ConfigValidationException.Problem.class);
        when(first.getMessage()).thenReturn("first problem");
        ConfigValue original = io.smallrye.config.ConfigValue.builder().withName("merge.test").withValue("some").addProblem(first).build();
        ConfigValidationException.Problem second = mock(ConfigValidationException.Problem.class);
        when(second.getMessage()).thenReturn("second problem");
        List<ConfigValidationException.Problem> newProblems = Collections.singletonList(second);
        ConfigValue result = ((io.smallrye.config.ConfigValue) original).withProblems(newProblems);
        assertNull(result.getValue(), "Value must be null after merging problems");
        List<ConfigValidationException.Problem> stored = ((io.smallrye.config.ConfigValue) result).getProblems();
        assertNotNull(stored);
        assertEquals(2, stored.size(), "Two problems should be present after merge");
        assertEquals("first problem", stored.get(0).getMessage());
        assertEquals("second problem", stored.get(1).getMessage());
    }

    @Test
    void withProblemsListContainingNullElement() {
        ConfigValue original = io.smallrye.config.ConfigValue.builder().withName("null.element.test").withValue("value").build();
        ConfigValidationException.Problem valid = mock(ConfigValidationException.Problem.class);
        // No need to stub getMessage() – the test only checks presence in the list
        List<ConfigValidationException.Problem> mixed = new ArrayList<>();
        mixed.add(null);
        mixed.add(valid);
        ConfigValue result = ((io.smallrye.config.ConfigValue) original).withProblems(mixed);
        assertNull(result.getValue(), "Value must be null when problem list contains any element");
        List<ConfigValidationException.Problem> stored = ((io.smallrye.config.ConfigValue) result).getProblems();
        assertNotNull(stored);
        assertEquals(2, stored.size(), "Problems list size must reflect the null entry as well");
        assertNull(stored.get(0), "First element should be null");
        assertSame(valid, stored.get(1), "Second element must be the valid problem");
    }

    @Test
    void withProblemsDefensiveCopyOfInputList() {
        ConfigValidationException.Problem p = mock(ConfigValidationException.Problem.class);
        // No need to stub getMessage() – we only verify the list contents
        List<ConfigValidationException.Problem> mutable = new ArrayList<>();
        mutable.add(p);
        ConfigValue original = io.smallrye.config.ConfigValue.builder().withName("defensive.copy").withValue("keep").build();
        ConfigValue result = ((io.smallrye.config.ConfigValue) original).withProblems(mutable);
        // mutate the original list after the call
        ConfigValidationException.Problem extra = mock(ConfigValidationException.Problem.class);
        mutable.add(extra);
        List<ConfigValidationException.Problem> stored = ((io.smallrye.config.ConfigValue) result).getProblems();
        assertNotNull(stored);
        assertEquals(1, stored.size(), "ConfigValue must have captured a defensive copy of the list");
        assertSame(p, stored.get(0), "Stored problem must be the original one");
    }

    @Test
    void withProblemsReturnsNewInstance() {
        ConfigValue original = io.smallrye.config.ConfigValue.builder().withName("new.instance").withValue("value").build();
        ConfigValidationException.Problem p = mock(ConfigValidationException.Problem.class);
        List<ConfigValidationException.Problem> list = Collections.singletonList(p);
        ConfigValue result = ((io.smallrye.config.ConfigValue) original).withProblems(list);
        assertNotSame(original, result, "withProblems must create a new ConfigValue instance");
        assertNull(result.getValue());
        assertTrue(((io.smallrye.config.ConfigValue) result).hasProblems());
    }

    @Test
    void withProblemsMultipleProblemsOrderPreserved() {
        ConfigValidationException.Problem p1 = mock(ConfigValidationException.Problem.class);
        ConfigValidationException.Problem p2 = mock(ConfigValidationException.Problem.class);
        ConfigValidationException.Problem p3 = mock(ConfigValidationException.Problem.class);
        when(p1.getMessage()).thenReturn("first");
        when(p2.getMessage()).thenReturn("second");
        when(p3.getMessage()).thenReturn("third");
        List<ConfigValidationException.Problem> list = List.of(p1, p2, p3);
        ConfigValue original = io.smallrye.config.ConfigValue.builder().withName("order.test").withValue("v").build();
        ConfigValue result = ((io.smallrye.config.ConfigValue) original).withProblems(list);
        assertNull(result.getValue());
        List<ConfigValidationException.Problem> stored = ((io.smallrye.config.ConfigValue) result).getProblems();
        assertEquals(3, stored.size());
        assertEquals("first", stored.get(0).getMessage());
        assertEquals("second", stored.get(1).getMessage());
        assertEquals("third", stored.get(2).getMessage());
    }

    @Test
    void withProblemsDuplicateProblemObjects() {
        ConfigValidationException.Problem dup = mock(ConfigValidationException.Problem.class);
        when(dup.getMessage()).thenReturn("duplicate");
        List<ConfigValidationException.Problem> list = List.of(dup, dup);
        ConfigValue original = io.smallrye.config.ConfigValue.builder().withName("duplicate.test").withValue("v").build();
        ConfigValue result = ((io.smallrye.config.ConfigValue) original).withProblems(list);
        List<ConfigValidationException.Problem> stored = ((io.smallrye.config.ConfigValue) result).getProblems();
        assertEquals(2, stored.size());
        assertSame(dup, stored.get(0));
        assertSame(dup, stored.get(1));
        assertEquals("duplicate", stored.get(0).getMessage());
        assertEquals("duplicate", stored.get(1).getMessage());
    }

    @Test
    void withProblemsEmptyListOnConfigValueWithExistingProblemsKeepsExisting() {
        ConfigValidationException.Problem existing = mock(ConfigValidationException.Problem.class);
        // No need to stub getMessage() – we only verify that the same instance is kept
        ConfigValue original = io.smallrye.config.ConfigValue.builder().withName("existing.problems").addProblem(existing).build();
        ConfigValue result = ((io.smallrye.config.ConfigValue) original).withProblems(Collections.emptyList());
        assertNull(result.getValue(), "Value should stay null when original already had problems");
        List<ConfigValidationException.Problem> stored = ((io.smallrye.config.ConfigValue) result).getProblems();
        assertNotNull(stored);
        assertEquals(1, stored.size());
        assertSame(existing, stored.get(0));
    }

    @Test
    void withProblemsOnNoProblemsConfigValueThrowsUnsupportedOperationException() {
        // given – a ConfigValue created via noProblems() (immutable empty list)
        ConfigValue original = io.smallrye.config.ConfigValue.builder().withName("immutable.test").noProblems().build();
        ConfigValidationException.Problem p = mock(ConfigValidationException.Problem.class);
        List<ConfigValidationException.Problem> list = Collections.singletonList(p);
        // when / then – invoking withProblems must throw because the builder tries to add to an immutable list
        assertThrows(UnsupportedOperationException.class, () -> ((io.smallrye.config.ConfigValue) original).withProblems(list), "withProblems on a ConfigValue built with noProblems() should throw UnsupportedOperationException");
    }

    @Test
    void withProblemsOnNoProblemsConfigValueDoesNotThrow() {
        ConfigValue original = io.smallrye.config.ConfigValue.builder().withName("immutable.test").noProblems().build();
        ConfigValidationException.Problem p = mock(ConfigValidationException.Problem.class);
        List<ConfigValidationException.Problem> list = Collections.singletonList(p);
        ConfigValue result = ((io.smallrye.config.ConfigValue) original).withProblems(list);
        // The operation should succeed – value becomes null and the problem is stored
        assertNull(result.getValue(), "Value must be null after adding problems");
        List<ConfigValidationException.Problem> stored = ((io.smallrye.config.ConfigValue) result).getProblems();
        assertNotNull(stored);
        assertEquals(1, stored.size());
        assertSame(p, stored.get(0));
    }
}
