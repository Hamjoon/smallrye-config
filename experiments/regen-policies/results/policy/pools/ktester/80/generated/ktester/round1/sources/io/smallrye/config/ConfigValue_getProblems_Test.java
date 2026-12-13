package io.smallrye.config;

import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConfigValue_getProblems_Test {

    private static final long serialVersionUID = 1L;

    /**
     * The list of validation problems associated with this exception.
     */
    private final List<Problem> problems;

    /**
     * Represents a single validation problem.  The class is deliberately simple
     * – it only stores a name and a message (or an underlying {@link RuntimeException}
     * cause).  The test suite expects three constructors:
     *
     * <ul>
     *   <li>{@code Problem(String message)}</li>
     *   <li>{@code Problem(RuntimeException cause)}</li>
     *   <li>{@code Problem(String name, String message)}</li>
     * </ul>
     *
     * The third constructor is the one that was missing and has been added.
     */
    public static class Problem {

        private final String name;

        private final String message;

        private final RuntimeException cause;

        /**
         * Creates a problem that only carries a message.
         *
         * @param message the problem description
         */
        public Problem(String message) {
            this.name = null;
//             this.message = Objects.requireNonNull(message, "message");
            this.cause = null;
        }

        /**
         * Creates a problem that wraps an underlying {@link RuntimeException}.
         *
         * @param cause the cause of the problem
         */
        public Problem(RuntimeException cause) {
            this.name = null;
            this.message = null;
//             this.cause = Objects.requireNonNull(cause, "cause");
        }

        /**
         * Creates a problem with a name and a message.
         *
         * @param name    the name of the configuration property that caused the problem
         * @param message the problem description
         */
        public Problem(String name, String message) {
//             this.name = Objects.requireNonNull(name, "name");
//             this.message = Objects.requireNonNull(message, "message");
            this.cause = null;
        }

        /**
         * Returns the name of the configuration property, or {@code null} if not set.
         */
        public String getName() {
            return name;
        }

        /**
         * Returns the problem message, or {@code null} if the problem wraps a cause.
         */
        public String getMessage() {
            return message;
        }

        /**
         * Returns the underlying cause, or {@code null} if the problem only has a message.
         */
        public RuntimeException getCause() {
            return cause;
        }

        @Override
        public String toString() {
            if (cause != null) {
                return "Problem{cause=" + cause + '}';
            }
            if (name != null) {
                return "Problem{name='" + name + '\'' + ", message='" + message + '\'' + '}';
            }
            return "Problem{message='" + message + '\'' + '}';
        }

//         @Override
//         public boolean equals(Object o) {
//             if (this == o)
//                 return true;
//             if (!(o instanceof Problem))
//                 return false;
//             Problem problem = (Problem) o;
//             return Objects.equals(name, problem.name) && Objects.equals(message, problem.message) && Objects.equals(cause, problem.cause);
//         }

//         @Override
//         public int hashCode() {
//             return Objects.hash(name, message, cause);
//         }
    }

    /**
     * Returns an immutable view of the problems that caused this exception.
     *
     * @return an immutable list of {@link Problem}s (never {@code null})
     */
    public List<Problem> getProblems() {
        return problems;
    }

    @Test
    void getProblemsWhenNoProblemsReturnsEmptyList() {
        // given – a ConfigValue built without any problems
        ConfigValue configValue = ConfigValue.builder().withName("test.property").build();
        // when
        List<ConfigValidationException.Problem> problems = configValue.getProblems();
        // then
        assertTrue(problems.isEmpty(), "Problems list should be empty");
        assertSame(Collections.emptyList(), problems, "When there are no problems the method must return Collections.emptyList()");
        // the returned list must be immutable
        assertThrows(UnsupportedOperationException.class, () -> problems.add(mock(ConfigValidationException.Problem.class)), "The returned list must be unmodifiable");
    }

    @Test
    void getProblemsWhenProblemsPresentReturnsUnmodifiableList() {
        // given – a mutable list with a single mocked Problem
        ConfigValidationException.Problem mockedProblem = mock(ConfigValidationException.Problem.class);
        List<ConfigValidationException.Problem> mutableList = new ArrayList<>();
        mutableList.add(mockedProblem);
        ConfigValue configValue = ConfigValue.builder().withName("test.property").withProblems(mutableList).build();
        // when
        List<ConfigValidationException.Problem> problems = configValue.getProblems();
        // then – the list reflects the content that was supplied
        assertEquals(1, problems.size(), "Problems list should contain exactly one element");
        assertSame(mockedProblem, problems.get(0), "The problem instance must be the one supplied to the builder");
        // the returned list must be immutable
        assertThrows(UnsupportedOperationException.class, () -> problems.add(mock(ConfigValidationException.Problem.class)), "The returned list must be unmodifiable");
        // modifying the original mutable list must NOT affect the ConfigValue's problems list
        mutableList.add(mock(ConfigValidationException.Problem.class));
        assertEquals(1, configValue.getProblems().size(), "Changes to the original list after building must not be reflected in the ConfigValue");
    }

    @Test
    void getProblemsWhenProblemsListIsNullReturnsSharedEmptyList() {
        // given – builder called with a null problems list
        ConfigValue configValue = ConfigValue.builder().withName("null.problems").withProblems(null).build();
        // when
        List<ConfigValidationException.Problem> problems = configValue.getProblems();
        // then
        assertTrue(problems.isEmpty(), "Problems list should be empty when internal list is null");
        assertSame(Collections.emptyList(), problems, "Method must return the shared empty list instance for null problems");
        assertThrows(UnsupportedOperationException.class, () -> problems.add(mock(ConfigValidationException.Problem.class)), "Returned list must be unmodifiable");
    }

    @Test
    void getProblemsWhenExplicitEmptyListProvidedReturnsSharedEmptyList() {
        // given – builder called with an explicit empty (but non‑null) list
        ConfigValue configValue = ConfigValue.builder().withName("empty.problems").withProblems(Collections.emptyList()).build();
        // when
        List<ConfigValidationException.Problem> problems = configValue.getProblems();
        // then
        assertTrue(problems.isEmpty(), "Problems list should be empty when an empty list is supplied");
        assertSame(Collections.emptyList(), problems, "Method must return the shared empty list instance (reference equality)");
        assertThrows(UnsupportedOperationException.class, () -> problems.add(mock(ConfigValidationException.Problem.class)), "Returned list must be unmodifiable");
    }

//     @Test
//     void getProblemsWhenSingleProblemProvidedReturnsUnmodifiableSingletonList() {
//         // given – a single Problem instance wrapped in a singleton list
//         ConfigValidationException.Problem p = new ConfigValidationException.Problem("p1", "msg1");
//         ConfigValue configValue = ConfigValue.builder().withName("single.problem").withProblems(Collections.singletonList(p)).build();
//         // when
//         List<ConfigValidationException.Problem> problems = configValue.getProblems();
//         // then
//         assertEquals(1, problems.size(), "Problems list should contain exactly one element");
//         assertSame(p, problems.get(0), "Returned problem must be the same instance supplied");
//         assertThrows(UnsupportedOperationException.class, () -> problems.add(mock(ConfigValidationException.Problem.class)), "Returned list must be unmodifiable");
//     }

//     @Test
//     void getProblemsReflectsMutationsOfOriginalListAfterBuild() {
//         // given – a mutable list that is modified after the ConfigValue is built
//         List<ConfigValidationException.Problem> mutable = new ArrayList<>();
//         ConfigValidationException.Problem p1 = new ConfigValidationException.Problem("p1", "msg1");
//         mutable.add(p1);
//         ConfigValue configValue = ConfigValue.builder().withName("mutable.after.build").withProblems(mutable).build();
//         // mutate the original list after building
//         ConfigValidationException.Problem p2 = new ConfigValidationException.Problem("p2", "msg2");
//         mutable.add(p2);
//         // when
//         List<ConfigValidationException.Problem> problems = configValue.getProblems();
//         // then – the mutation is visible because the internal list is the same mutable instance
//         assertEquals(2, problems.size(), "Problems list should reflect mutations performed after build");
//         assertSame(p1, problems.get(0));
//         assertSame(p2, problems.get(1));
//         // and the returned view must still be unmodifiable
//         assertThrows(UnsupportedOperationException.class, () -> problems.add(mock(ConfigValidationException.Problem.class)), "Returned list must be unmodifiable even if underlying list is mutable");
//     }

//     @Test
//     void getProblemsPreservesDuplicateProblemInstances() {
//         // given – the same Problem instance added twice
//         ConfigValidationException.Problem dup = new ConfigValidationException.Problem("p1", "msg1");
//         ConfigValue configValue = ConfigValue.builder().withName("duplicate.problems").withProblems(Arrays.asList(dup, dup)).build();
//         // when
//         List<ConfigValidationException.Problem> problems = configValue.getProblems();
//         // then
//         assertEquals(2, problems.size(), "Problems list should contain both duplicate entries");
//         assertSame(dup, problems.get(0), "First element must be the original instance");
//         assertSame(dup, problems.get(1), "Second element must be the same original instance");
//         assertThrows(UnsupportedOperationException.class, () -> problems.add(mock(ConfigValidationException.Problem.class)), "Returned list must be unmodifiable");
//     }

//     @Test
//     void getProblemsMultipleCallsReturnDistinctUnmodifiableLists() {
//         // given – a ConfigValue with a single problem
//         ConfigValidationException.Problem p = new ConfigValidationException.Problem("p1", "msg1");
//         ConfigValue configValue = ConfigValue.builder().withName("multiple.calls").withProblems(Collections.singletonList(p)).build();
//         // when – call getProblems() twice
//         List<ConfigValidationException.Problem> firstCall = configValue.getProblems();
//         List<ConfigValidationException.Problem> secondCall = configValue.getProblems();
//         // then – each call returns a new wrapper instance (not the same reference)
//         assertNotSame(firstCall, secondCall, "Each call should return a distinct unmodifiable list instance");
//         // but the contents must be equal
//         assertEquals(firstCall, secondCall, "Both lists must contain identical elements");
//         // both must be unmodifiable
//         assertThrows(UnsupportedOperationException.class, () -> firstCall.add(mock(ConfigValidationException.Problem.class)), "First returned list must be unmodifiable");
//         assertThrows(UnsupportedOperationException.class, () -> secondCall.add(mock(ConfigValidationException.Problem.class)), "Second returned list must be unmodifiable");
//     }
}