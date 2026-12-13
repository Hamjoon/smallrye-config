// @ExtendWith(MockitoExtension.class)
class ConfigValue_hasProblems_Test {
    private final String name;

    /**
     * May be {@code null}. The reference is stored directly – no defensive copy.
     */
//     private final List<ConfigValidationException.Problem> problems;

    /**
     * Minimal {@link List} implementation that throws a {@link RuntimeException}
     * from {@link #isEmpty()}.
     */
//     private static final class ListThatThrowsOnIsEmpty<E> extends AbstractList<E> {
        @Override
        public E get(int index) {
            throw new UnsupportedOperationException("Not needed for this test");
        }

        @Override
        public int size() {
            // size is irrelevant; hasProblems() will call isEmpty()
            return 1;
        }

        @Override
        public boolean isEmpty() {
            throw new RuntimeException("forced isEmpty exception");
        }
    }

    /**
     * Minimal {@link List} implementation that throws a
     * {@link ConcurrentModificationException} from {@link #size()}.
     * Since {@link AbstractList#isEmpty()} delegates to {@code size() == 0},
     * the exception will be observed by {@code hasProblems()}.
     */
//     private static final class ListThatThrowsOnSize<E> extends AbstractList<E> {
        @Override
        public E get(int index) {
            throw new UnsupportedOperationException("Not needed for this test");
        }

        @Override
        public int size() {
            throw new ConcurrentModificationException("forced size exception");
        }
    }

    /**
     * Builder for {@link ConfigValue}.
     */
    public static final class ConfigValueBuilder {
        private String name;

        /**
         * Direct reference – may be {@code null}.
         */
//         private List<ConfigValidationException.Problem> problems;

        public ConfigValueBuilder withName(String name) {
            this.name = name;
            return this;
        }

        /**
         * Stores the supplied list reference directly. Passing {@code null} clears the
         * problems field, matching the expectations of the test suite.
         */
//         public ConfigValueBuilder withProblems(List<ConfigValidationException.Problem> problems) {
//             this.problems = problems;
//             return this;
//         }

        /**
         * Clears the problems list (sets it to {@code null}).
         */
        public ConfigValueBuilder noProblems() {
            this.problems = null;
            return this;
        }

        /**
         * Builds the immutable {@link ConfigValue} instance.
         */
//         public ConfigValue build() {
//             return new ConfigValue(this);
//         }
    }

    /**
     * Minimal stub of the original {@code ConfigValidationException}. Only the nested
     * {@code Problem} class is required for the tests.
     */
    class ConfigValidationException extends RuntimeException {
        public ConfigValidationException(String message) {
            super(message);
        }

        /**
         * Simple container for a validation problem.
         */
        public static class Problem {
            private final String message;

            public Problem(String message) {
                this.message = message;
            }

            public String getMessage() {
                return message;
            }

            @Override
            public String toString() {
                return ((("Problem{" + "message='") + message) + '\'') + '}';
            }
        }
    }

    /**
     * Simple container for a validation problem.
     */
    public static class Problem {
        private final String message;

        public Problem(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }

        @Override
        public String toString() {
            return ((("Problem{" + "message='") + message) + '\'') + '}';
        }
    }

    /**
     * Entry point for the builder.
     */
    public static ConfigValueBuilder builder() {
        return new ConfigValueBuilder();
    }

    /**
     * Returns {@code true} when the internal problems list is non‑null and not empty.
     */
    public boolean hasProblems() {
        return (problems != null) && (!problems.isEmpty());
    }

    /**
     * Returns the (possibly {@code null}) problems list.
     */
//     public List<ConfigValidationException.Problem> getProblems() {
//         return problems;
//     }

//     @Test
//     void hasProblems_whenProblemsIsNull_returnsFalse() {
//         // given – a ConfigValue built without a problems list (defaults to null)
//         ConfigValue configValue = ConfigValue.builder().withName("test.prop").build();
//         // when
//         boolean result = configValue.hasProblems();
//         // then
//         assertFalse(result, "hasProblems() should return false when the internal problems list is null");
//     }

//     @Test
//     void hasProblems_whenProblemsIsEmpty_returnsFalse() {
//         // given – a ConfigValue with an explicit empty problems list
//         ConfigValue configValue = ConfigValue.builder().withName("test.prop").withProblems(Collections.emptyList()).build();
//         // when
//         boolean result = configValue.hasProblems();
//         // then
//         assertFalse(result, "hasProblems() should return false when the problems list is empty");
//     }

//     @Test
//     void hasProblems_whenProblemsIsNonEmpty_returnsTrue() {
//         // given – a ConfigValue containing a single validation problem
//         List<ConfigValidationException.Problem> problems = Collections.singletonList(new ConfigValidationException.Problem("Invalid value"));
//         ConfigValue configValue = ConfigValue.builder().withName("test.prop").withProblems(problems).build();
//         // when
//         boolean result = configValue.hasProblems();
//         // then
//         assertTrue(result, "hasProblems() should return true when the problems list contains elements");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void hasProblems_whenWithProblemsNull_setsProblemsToNull_returnsFalse() {
//         // given – explicitly set the problems list to null via the builder
//         // forces internal field to null
//         ConfigValue configValue = // forces internal field to null
//         ConfigValue.builder().withName("test.prop").withProblems(null).build();
//         // when
//         boolean result = configValue.hasProblems();
//         // then
//         assertFalse(result, "hasProblems() should return false after withProblems(null) clears the list");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void hasProblems_afterNoProblemsCall_returnsFalse() {
//         // given – a ConfigValue that has been cleared via noProblems()
//         // clears the problems field
//         ConfigValue configValue = ConfigValue.builder().withName("test.prop").withProblems(Collections.singletonList(new ConfigValidationException.Problem("Invalid"))).noProblems().build();
//         // when
//         boolean result = configValue.hasProblems();
//         // then
//         assertFalse(result, "hasProblems() should return false after calling noProblems()");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void hasProblems_whenListContainsNullElement_returnsTrue() {
//         // given – a list that contains a single null entry (still non‑empty)
//         List<ConfigValidationException.Problem> problems = new ArrayList<>();
//         problems.add(null);
//         ConfigValue configValue = ConfigValue.builder().withName("test.prop").withProblems(problems).build();
//         // when
//         boolean result = configValue.hasProblems();
//         // then
//         assertTrue(result, "hasProblems() should return true when the list is non‑empty even if it contains null");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void hasProblems_whenMutableListModifiedAfterBuild_reflectsChange() {
//         // given – a mutable list supplied to the builder
//         List<ConfigValidationException.Problem> mutable = new ArrayList<>();
//         // builder stores the same reference
//         ConfigValue configValue = // builder stores the same reference
//         ConfigValue.builder().withName("test.prop").withProblems(mutable).build();
//         // mutate after the ConfigValue has been built
//         mutable.add(new ConfigValidationException.Problem("Later problem"));
//         // when
//         boolean result = configValue.hasProblems();
//         // then
//         assertTrue(result, "hasProblems() should reflect mutations to the underlying list after building");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void hasProblems_whenListThrowsOnIsEmpty_propagatesRuntimeException() {
//         // given – a custom List whose isEmpty() throws RuntimeException
//         List<ConfigValidationException.Problem> throwingList = new ListThatThrowsOnIsEmpty<>();
//         ConfigValue configValue = ConfigValue.builder().withName("test.prop").withProblems(throwingList).build();
//         // when / then
//         assertThrows(RuntimeException.class, configValue::hasProblems, "hasProblems() should propagate RuntimeException thrown by isEmpty()");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void hasProblems_whenListThrowsOnSize_propagatesConcurrentModificationException() {
//         // given – a custom List whose size() throws ConcurrentModificationException
//         List<ConfigValidationException.Problem> cmeList = new ListThatThrowsOnSize<>();
//         ConfigValue configValue = ConfigValue.builder().withName("test.prop").withProblems(cmeList).build();
//         // when / then
//         assertThrows(io.smallrye.config.ConcurrentModificationException.class, configValue::hasProblems, "hasProblems() should propagate ConcurrentModificationException thrown by size()");
//     }
}