import static org.junit.jupiter.api.Assertions.*;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigValue_hasProblems_Test {

    // a dummy problem instance
    @Mock
    ConfigValidationException.Problem mockProblem;

    private final String name;

    private final List<ConfigValidationException.Problem> problems;

    // getters, equals, hashCode, etc., are not required for the current tests
    public static class Problem {

        private final String key;

        public Problem(String key) {
            this.key = key;
        }
    }

    /**
     * Helper list implementation that throws a supplied exception from {@code isEmpty()}.
     */
    private static class ThrowingList<E> extends AbstractList<E> {

        private final Supplier<? extends RuntimeException> exceptionSupplier;

        ThrowingList(Supplier<? extends RuntimeException> exceptionSupplier) {
            this.exceptionSupplier = exceptionSupplier;
        }

        @Override
        public E get(int index) {
            throw new UnsupportedOperationException("get not supported");
        }

        @Override
        public int size() {
            // size is irrelevant – isEmpty() will be called first
            return 1;
        }

        @Override
        public boolean isEmpty() {
            throw exceptionSupplier.get();
        }
    }

    /**
     * Minimal representation of {@code ConfigValidationException} containing the
     * nested {@code Problem} class used by the tests.
     */
    static class ConfigValidationException extends RuntimeException {

        ConfigValidationException(String message) {
            super(message);
        }

        /**
         * Simple problem holder used by {@code ConfigValue}.
         */
        static class Problem {

            private final String key;

            Problem(String key) {
                this.key = key;
            }
        }
    }

    /**
     * Simple problem holder used by {@code ConfigValue}.
     */
//     static class Problem {

        private final String key;

        Problem(String key) {
            this.key = key;
        }
    }

    /**
     * Simple problem holder used by {@code ConfigValue}.
     */
//     static class Problem {

        private final String key;

        Problem(String key) {
            this.key = key;
        }
    }

    /**
     * Simple value object that stores a configuration name and an optional list of
     * validation problems.
     */
    static class ConfigValue {

        private final String name;

        private final List<ConfigValidationException.Problem> problems;

        private ConfigValue(String name, List<ConfigValidationException.Problem> problems) {
            this.name = name;
            this.problems = problems;
        }

        /**
         * Returns {@code true} if the internal problems list is non‑null and not empty.
         */
        public boolean hasProblems() {
            return (problems != null) && (!problems.isEmpty());
        }

        public static ConfigValueBuilder builder() {
            return new ConfigValueBuilder();
        }

        /**
         * Builder for {@link ConfigValue}.
         */
        public static class ConfigValueBuilder {

            private String name;

            private List<ConfigValidationException.Problem> problems;

            public ConfigValueBuilder withName(String name) {
                this.name = name;
                return this;
            }

            /**
             * Stores the supplied list directly (no defensive copy). This behaviour
             * is required for the tests that verify exception propagation from a
             * custom {@link java.util.List} implementation.
             */
            public ConfigValueBuilder withProblems(List<ConfigValidationException.Problem> problems) {
                this.problems = problems;
                return this;
            }

            /**
             * Clears any previously supplied problems – the resulting {@code ConfigValue}
             * will behave as if no problems were present.
             */
            public ConfigValueBuilder noProblems() {
                this.problems = null;
                return this;
            }

            public ConfigValue build() {
                return new ConfigValue(name, problems);
            }
        }
    }

    /**
     * Builder for {@link ConfigValue}.
     */
    public static class ConfigValueBuilder {

        private String name;

        private List<ConfigValidationException.Problem> problems;

        public ConfigValueBuilder withName(String name) {
            this.name = name;
            return this;
        }

        /**
         * Stores the supplied list directly (no defensive copy). This behaviour
         * is required for the tests that verify exception propagation from a
         * custom {@link java.util.List} implementation.
         */
        public ConfigValueBuilder withProblems(List<ConfigValidationException.Problem> problems) {
            this.problems = problems;
            return this;
        }

        /**
         * Clears any previously supplied problems – the resulting {@code ConfigValue}
         * will behave as if no problems were present.
         */
        public ConfigValueBuilder noProblems() {
            this.problems = null;
            return this;
        }

        public ConfigValue build() {
            return new ConfigValue(name, problems);
        }
    }

    /**
     * Builder for {@link ConfigValue}.
     */
//     public static class ConfigValueBuilder {

        private String name;

        private List<ConfigValidationException.Problem> problems;

        public ConfigValueBuilder withName(String name) {
            this.name = name;
            return this;
        }

        /**
         * Stores the supplied list directly (no defensive copy). This behaviour
         * is required for the tests that verify exception propagation from a
         * custom {@link java.util.List} implementation.
         */
        public ConfigValueBuilder withProblems(List<ConfigValidationException.Problem> problems) {
            this.problems = problems;
            return this;
        }

        /**
         * Clears any previously supplied problems – the resulting {@code ConfigValue}
         * will behave as if no problems were present.
         */
        public ConfigValueBuilder noProblems() {
            this.problems = null;
            return this;
        }

        public ConfigValue build() {
            return new ConfigValue(name, problems);
        }
    }

    /**
     * Returns {@code true} if the internal problems list is non‑null and not empty.
     */
    public boolean hasProblems() {
        return (problems != null) && (!problems.isEmpty());
    }

//     public static ConfigValueBuilder builder() {
//         return new ConfigValueBuilder();
//     }

    @Test
    void hasProblems_returnsFalseWhenProblemsIsNull() {
        // Build a ConfigValue without calling withProblems()
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").build();
        assertFalse(configValue.hasProblems(), "hasProblems() should return false when the internal problems list is null");
    }

    @Test
    void hasProblems_returnsFalseWhenProblemsIsEmpty() {
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withProblems(Collections.emptyList()).build();
        assertFalse(configValue.hasProblems(), "hasProblems() should return false when the problems list is empty");
    }

    @Test
    void hasProblems_returnsTrueWhenProblemsIsNonEmpty() {
        List<ConfigValidationException.Problem> problemList = Collections.singletonList(mockProblem);
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withProblems(problemList).build();
        assertTrue(configValue.hasProblems(), "hasProblems() should return true when the problems list contains at least one element");
    }

    @Test
    void hasProblems_returnsTrueWhenListContainsNullElement() {
        // List with a single null entry – still non‑empty
        List<ConfigValidationException.Problem> listWithNull = Arrays.asList((ConfigValidationException.Problem) null);
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withProblems(listWithNull).build();
        assertTrue(configValue.hasProblems(), "hasProblems() should return true when the list contains a null element (list is not empty)");
    }

    @Test
    void hasProblems_returnsTrueWhenMultipleProblemsPresent() {
        ConfigValidationException.Problem p1 = new ConfigValidationException.Problem("key1");
        ConfigValidationException.Problem p2 = new ConfigValidationException.Problem("key2");
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withProblems(Arrays.asList(p1, p2)).build();
        assertTrue(configValue.hasProblems(), "hasProblems() should return true when multiple Problem instances are present");
    }

    @Test
    void hasProblems_returnsTrueWhenProblemsListIsUnmodifiable() {
        ConfigValidationException.Problem p = new ConfigValidationException.Problem("key");
        List<ConfigValidationException.Problem> unmodifiable = Collections.unmodifiableList(Arrays.asList(p));
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withProblems(unmodifiable).build();
        assertTrue(configValue.hasProblems(), "hasProblems() should return true when the problems list is unmodifiable but non‑empty");
    }

    @Test
    void hasProblems_returnsFalseAfterNoProblems() {
        // start with a problem and then clear it via noProblems()
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withProblems(Arrays.asList(mockProblem)).noProblems().build();
        assertFalse(configValue.hasProblems(), "hasProblems() should return false after calling noProblems()");
    }

    @Test
    void hasProblems_propagatesIllegalStateExceptionFromList() {
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withProblems(new ThrowingList<>(IllegalStateException::new)).build();
        IllegalStateException ex = assertThrows(IllegalStateException.class, configValue::hasProblems, "hasProblems() should propagate IllegalStateException thrown by the underlying list");
        assertNotNull(ex);
    }

    @Test
    void hasProblems_propagatesNullPointerExceptionFromList() {
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withProblems(new ThrowingList<>(NullPointerException::new)).build();
        NullPointerException ex = assertThrows(NullPointerException.class, configValue::hasProblems, "hasProblems() should propagate NullPointerException thrown by the underlying list");
        assertNotNull(ex);
    }

    @Test
    void hasProblems_propagatesUnsupportedOperationExceptionFromList() {
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withProblems(new ThrowingList<>(UnsupportedOperationException::new)).build();
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, configValue::hasProblems, "hasProblems() should propagate UnsupportedOperationException thrown by the underlying list");
        assertNotNull(ex);
    }
}