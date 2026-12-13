package io.smallrye.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class ConfigValue_withProblems_Test {

    private final String name;

    private final String value;

    /**
     * May be {@code null} if there are no problems.  When present it is an unmodifiable list.
     */
    private final List<Problem> problems;

    public interface Problem {
    }

//     public interface Problem {
    }

    // expose the Problem type directly for convenience in the test imports
//     public interface Problem extends ConfigValidationException.Problem {
    }

    /* --------------------------------------------------------------------- */
    public static final class Builder {

        private String name;

        private String value;

        private final List<ConfigValidationException.Problem> problems = new ArrayList<>();

        private Builder() {
        }

        public Builder withName(String name) {
            this.name = name;
            return this;
        }

        public Builder withValue(String value) {
            // only set the value if we do not already have a problem – the real
            // implementation clears the value when a problem is added; we mimic
            // that behaviour here.
            if (this.problems.isEmpty()) {
                this.value = value;
            }
            return this;
        }

        public Builder addProblem(ConfigValidationException.Problem problem) {
            Objects.requireNonNull(problem, "problem must not be null");
            this.problems.add(problem);
            // as soon as a problem exists the value must be considered invalid → null
            this.value = null;
            return this;
        }

//         public ConfigValue build() {
//             List<ConfigValidationException.Problem> probs = problems.isEmpty() ? null : Collections.unmodifiableList(new ArrayList<>(problems));
//             return new ConfigValue(name, value, probs);
//         }
    }

    /* --------------------------------------------------------------------- */
    public static final class ConfigValidationException {

        public interface Problem {
        }
    }

//     public interface Problem {
    }

//     public interface Problem {
    }

//     public static Builder builder() {
//         return new Builder();
//     }

    public String getName() {
        return name;
    }

    public String getValue() {
        return value;
    }

    /**
     * Returns an unmodifiable list of problems or {@code null} if there are none.
     */
    public List<Problem> getProblems() {
        return problems;
    }

    public boolean hasProblems() {
        return problems != null && !problems.isEmpty();
    }

    /**
     * Returns a new {@code ConfigValue} with the supplied problems attached.
     *
     * <p>If {@code newProblems} is {@code null} or empty the resulting instance will have
     * {@code getProblems()} returning {@code null}.  When at least one problem is present
     * the value is cleared (set to {@code null}) and the problems are merged with any
     * existing ones, preserving order.</p>
     *
     * @param newProblems the problems to add; may be {@code null}
     * @return a new {@code ConfigValue}
     */
//     public ConfigValue withProblems(List<Problem> newProblems) {
//         // Normalise the incoming list – treat null or empty as "no problems"
//         List<ConfigValidationException.Problem> incoming = (newProblems == null || newProblems.isEmpty()) ? null : Collections.unmodifiableList(new ArrayList<>(newProblems));
//         // No change required – keep the original state
//         if (incoming == null) {
//             // contract: passing null does NOT remove existing problems
//             return new ConfigValue(this.name, this.value, this.problems);
//         }
//         // Merge existing problems (if any) with the incoming ones
//         List<ConfigValidationException.Problem> merged;
//         if (this.problems == null) {
//             merged = new ArrayList<>(incoming);
//         } else {
//             merged = new ArrayList<>(this.problems);
//             merged.addAll(incoming);
//         }
//         // When there is at least one problem the value must be cleared
//         return new ConfigValue(this.name, null, Collections.unmodifiableList(merged));
//     }

    /**
     * Returns a new {@code ConfigValue} with a different name, preserving value and problems.
     */
//     public ConfigValue withName(String newName) {
//         return new ConfigValue(newName, this.value, this.problems);
//     }

    /**
     * Verifies that when a non‑empty list of {@link Problem}s is supplied,
     * a new {@link ConfigValue} instance is created, the problems are attached,
     * and the value is cleared (as required by the builder logic).
     */
//     @Test
//     void withProblemsAddsProblemsAndNullifiesValue() {
//         // original ConfigValue with a concrete value
//         ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("originalValue").build();
//         // mock a Problem instance
//         ConfigValidationException.Problem problem = mock(ConfigValidationException.Problem.class);
//         List<ConfigValidationException.Problem> problems = new ArrayList<>();
//         problems.add(problem);
//         // invoke the method under test
//         ConfigValue withProblems = original.withProblems(problems);
//         // a new object must be created
//         assertNotSame(original, withProblems, "withProblems should return a new ConfigValue instance");
//         // name must be preserved
//         assertEquals(original.getName(), withProblems.getName());
//         // because problems are present, the value must be cleared
//         assertNull(withProblems.getValue(), "Value should be null when problems are present");
//         // problems list must be present and contain the supplied problem
//         assertTrue(withProblems.hasProblems(), "ConfigValue should report having problems");
//         assertEquals(1, withProblems.getProblems().size(), "Problems list size should match the supplied list");
//         assertSame(problem, withProblems.getProblems().get(0));
//         // original instance must stay unchanged
//         assertEquals("originalValue", original.getValue(), "Original ConfigValue must retain its value");
//         assertFalse(original.hasProblems(), "Original ConfigValue must not have problems");
//     }

    /**
     * Verifies that passing {@code null} as the problems list results in a ConfigValue
     * that is equal to the original (no problems are added and the value remains intact).
     */
    @Test
    void withProblemsNullListKeepsOriginalState() {
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("someValue").build();
        ConfigValue result = original.withProblems(null);
        // The builder creates a new instance, but equality should hold
        assertEquals(original, result, "Resulting ConfigValue should be equal to the original when null is passed");
        assertEquals(original.getValue(), result.getValue(), "Value must stay unchanged");
        assertFalse(result.hasProblems(), "Resulting ConfigValue must not have any problems");
        assertNull(result.getProblems(), "Problems list should be null when none are supplied");
    }

    /**
     * When {@code null} is supplied and the original {@link ConfigValue}
     * has never held problems, the returned instance must be equal to the
     * original (same name, value, profile, etc.) and must not contain any
     * problems.
     */
    @Test
    void withProblemsNullInputOnCleanConfigValue() {
        ConfigValue original = ConfigValue.builder().withName("clean.prop").withValue("cleanValue").build();
        ConfigValue result = original.withProblems(null);
        // a new instance is created, but equality should hold
        assertEquals(original, result, "Result should be equal to the original when null is passed");
        assertEquals(original.getValue(), result.getValue(), "Value must stay unchanged");
        assertFalse(result.hasProblems(), "Result must not have problems");
        assertNull(result.getProblems(), "Problems list should be null when none are supplied");
    }

    /**
     * When {@code null} is supplied and the original already contains problems,
     * the existing problems must be preserved and the value must remain null.
     */
//     @Test
//     void withProblemsNullInputOnConfigValueWithExistingProblems() {
//         ConfigValidationException.Problem existingProblem = mock(ConfigValidationException.Problem.class);
//         // value becomes null in build()
//         ConfigValue // value becomes null in build()
//         original = // value becomes null in build()
//         ConfigValue.builder().withName("problem.prop").addProblem(existingProblem).build();
//         // sanity check: original already has problems and null value
//         assertTrue(original.hasProblems(), "Original should already have problems");
//         assertNull(original.getValue(), "Original value must be null because it has problems");
//         ConfigValue result = original.withProblems(null);
//         // result should keep the original problem list unchanged
//         assertEquals(original, result, "Result should be equal to the original when null is passed");
//         assertTrue(result.hasProblems(), "Result must still report having problems");
//         assertEquals(1, result.getProblems().size(), "Problems size must stay the same");
//         assertSame(existingProblem, result.getProblems().get(0), "Original problem must be preserved");
//         assertNull(result.getValue(), "Value must remain null");
//     }

    /**
     * Supplying an empty list must behave like a no‑op: a distinct instance is
     * returned, but all fields (including the problems collection) stay the same.
     */
    @Test
    void withProblemsEmptyListDoesNotIntroduceProblems() {
        ConfigValue original = ConfigValue.builder().withName("empty.list").withValue("someValue").build();
        ConfigValue result = original.withProblems(Collections.emptyList());
        // distinct instance but equal state
        assertNotSame(original, result, "Result must be a distinct instance");
        assertEquals(original, result, "Result should be equal to the original");
        assertFalse(result.hasProblems(), "Result must not have problems");
        assertNull(result.getProblems(), "Problems list should stay null");
        assertEquals("someValue", result.getValue(), "Value must remain unchanged");
    }

//     @Test
//     void withProblemsAddsSingleProblemAndNullifiesValue() {
//         ConfigValue original = ConfigValue.builder().withName("single.problem").withValue("originalValue").build();
//         ConfigValidationException.Problem problem = mock(ConfigValidationException.Problem.class);
//         List<ConfigValidationException.Problem> list = new ArrayList<>();
//         list.add(problem);
//         ConfigValue result = original.withProblems(list);
//         assertNotSame(original, result, "Result must be a new instance");
//         assertEquals(original.getName(), result.getName(), "Name must be preserved");
//         assertNull(result.getValue(), "Value must be cleared when problems are present");
//         assertTrue(result.hasProblems(), "Result must report having problems");
//         assertEquals(1, result.getProblems().size(), "Problems list size must be 1");
//         assertSame(problem, result.getProblems().get(0), "The supplied problem must be present");
//         // original stays untouched
//         assertEquals("originalValue", original.getValue(), "Original value must stay unchanged");
//         assertFalse(original.hasProblems(), "Original must not have problems");
//     }

//     @Test
//     void withProblemsAddsMultipleProblemsPreservingOrder() {
//         ConfigValue original = ConfigValue.builder().withName("multi.problem").withValue("orig").build();
//         ConfigValidationException.Problem p1 = mock(ConfigValidationException.Problem.class);
//         ConfigValidationException.Problem p2 = mock(ConfigValidationException.Problem.class);
//         List<ConfigValidationException.Problem> list = new ArrayList<>();
//         list.add(p1);
//         list.add(p2);
//         ConfigValue result = original.withProblems(list);
//         assertNotSame(original, result);
//         assertEquals(original.getName(), result.getName());
//         assertNull(result.getValue(), "Value must be null when problems exist");
//         assertTrue(result.hasProblems());
//         assertEquals(2, result.getProblems().size(), "Two problems expected");
//         // order must be preserved
//         assertSame(p1, result.getProblems().get(0));
//         assertSame(p2, result.getProblems().get(1));
//         // original unchanged
//         assertEquals("orig", original.getValue());
//         assertFalse(original.hasProblems());
//     }

//     @Test
//     void withProblemsMergesWithExistingProblems() {
//         ConfigValidationException.Problem existing = mock(ConfigValidationException.Problem.class);
//         // value becomes null
//         ConfigValue // value becomes null
//         original = // value becomes null
//         ConfigValue.builder().withName("merge.prop").addProblem(existing).build();
//         // sanity checks
//         assertTrue(original.hasProblems());
//         assertNull(original.getValue());
//         ConfigValidationException.Problem newProblem = mock(ConfigValidationException.Problem.class);
//         List<ConfigValidationException.Problem> newList = Collections.singletonList(newProblem);
//         ConfigValue result = original.withProblems(newList);
//         assertNotSame(original, result);
//         // problems list must contain both the original and the new problem
//         assertTrue(result.hasProblems());
//         assertEquals(2, result.getProblems().size(), "Merged problems size should be 2");
//         assertSame(existing, result.getProblems().get(0), "Original problem should be first");
//         assertSame(newProblem, result.getProblems().get(1), "New problem should be appended");
//         // value stays null
//         assertNull(result.getValue());
//         // original must stay unchanged (still only the original problem)
//         assertEquals(1, original.getProblems().size());
//         assertSame(existing, original.getProblems().get(0));
//     }

//     @Test
//     void withProblemsAddsMoreWhenValueAlreadyNull() {
//         ConfigValidationException.Problem first = mock(ConfigValidationException.Problem.class);
//         // value null
//         ConfigValue // value null
//         original = // value null
//         ConfigValue.builder().withName("already.null").addProblem(first).build();
//         ConfigValidationException.Problem second = mock(ConfigValidationException.Problem.class);
//         ConfigValue result = original.withProblems(Collections.singletonList(second));
//         assertNotSame(original, result);
//         assertNull(result.getValue(), "Value must remain null");
//         assertTrue(result.hasProblems());
//         assertEquals(2, result.getProblems().size());
//         assertSame(first, result.getProblems().get(0));
//         assertSame(second, result.getProblems().get(1));
//         // original unchanged
//         assertEquals(1, original.getProblems().size());
//         assertSame(first, original.getProblems().get(0));
//     }

//     @Test
//     void withProblemsReturnsDistinctInstance() {
//         ConfigValue original = ConfigValue.builder().withName("distinct").withValue("v").build();
//         ConfigValidationException.Problem prob = mock(ConfigValidationException.Problem.class);
//         ConfigValue result = original.withProblems(Collections.singletonList(prob));
//         assertNotSame(original, result, "Method must return a new ConfigValue instance");
//     }

//     @Test
//     void originalRemainsUnchangedAfterWithProblems() {
//         ConfigValue original = ConfigValue.builder().withName("unchanged").withValue("stay").build();
//         ConfigValidationException.Problem prob = mock(ConfigValidationException.Problem.class);
//         ConfigValue result = original.withProblems(Collections.singletonList(prob));
//         // original must still have its original value and no problems
//         assertEquals("stay", original.getValue(), "Original value must stay the same");
//         assertFalse(original.hasProblems(), "Original must not acquire problems");
//         assertNull(original.getProblems(), "Original problems list must stay null");
//     }

//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof ConfigValue))
//             return false;
//         ConfigValue that = (ConfigValue) o;
//         return Objects.equals(name, that.name) && Objects.equals(value, that.value) && Objects.equals(problems, that.problems);
//     }

    @Override
    public int hashCode() {
        return Objects.hash(name, value, problems);
    }

    @Override
    public String toString() {
        return "ConfigValue{" + "name='" + name + '\'' + ", value='" + value + '\'' + ", problems=" + problems + '}';
    }
}