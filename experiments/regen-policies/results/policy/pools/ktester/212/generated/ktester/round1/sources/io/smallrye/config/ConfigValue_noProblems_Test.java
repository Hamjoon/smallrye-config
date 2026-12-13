package io.smallrye.config;

import java.util.List;
import java.util.Collections;
import java.util.ArrayList;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class ConfigValue_noProblems_Test {

//     @Mock
    ConfigValidationException.Problem // a dummy problem instance
    mockProblem;

    /* ---------------------------------------------------------------------- */
    private final String name;

    private final String value;

    private final String rawValue;

    private final String profile;

    private final String configSourceName;

    private final int configSourceOrdinal;

    private final int configSourcePosition;

    private final int lineNumber;

    /**
     * May be {@code null} (when the builder never touched problem‑related methods) or an
     * immutable list (empty list after {@link #noProblems()}).
     */
    private final List<ConfigValidationException.Problem> problems;

    public static final class Builder {

        private String name;

        private String value;

        private String rawValue;

        private String profile;

        private String configSourceName;

        private int configSourceOrdinal = -1;

        private int configSourcePosition = -1;

        private int lineNumber = -1;

        // lazily created
        private List<ConfigValidationException.Problem> problems;

        private Builder() {
        }

        public Builder withName(String name) {
            this.name = name;
            return this;
        }

        public Builder withValue(String value) {
            this.value = value;
            return this;
        }

        public Builder withRawValue(String rawValue) {
            this.rawValue = rawValue;
            return this;
        }

        public Builder withProfile(String profile) {
            this.profile = profile;
            return this;
        }

        public Builder withConfigSourceName(String configSourceName) {
            this.configSourceName = configSourceName;
            return this;
        }

        public Builder withConfigSourceOrdinal(int configSourceOrdinal) {
            this.configSourceOrdinal = configSourceOrdinal;
            return this;
        }

        public Builder withConfigSourcePosition(int configSourcePosition) {
            this.configSourcePosition = configSourcePosition;
            return this;
        }

        public Builder withLineNumber(int lineNumber) {
            this.lineNumber = lineNumber;
            return this;
        }

        public Builder addProblem(ConfigValidationException.Problem problem) {
            Objects.requireNonNull(problem, "problem must not be null");
            if (this.problems == null) {
                this.problems = new ArrayList<>();
            }
            this.problems.add(problem);
            return this;
        }

//         public ConfigValue build() {
//             // The builder does not copy the problem list – it is already immutable for the
//             // purpose of the tests (the list is never exposed for modification).
//             // If no problem was added we keep the field as {@code null} to match the
//             // original library's behaviour.
//             return new ConfigValue(this);
//         }
    }

    /**
     * Placeholder for the real {@code ConfigValidationException.Problem} type.
     * In the actual SmallRye library this is a static inner class of
     * {@code ConfigValidationException}. For the tests we only need a concrete type
     * that can be mocked by Mockito.
     */
    class ConfigValidationException extends RuntimeException {

        static final class Problem {
            // No behaviour required for the current test suite.
        }
    }

    static final class Problem {
        // No behaviour required for the current test suite.
    }

//     static final class Problem {
        // No behaviour required for the current test suite.
    }

    /**
     * Returns a new {@link ConfigValue} instance that has **no** problems.
     */
//     public ConfigValue noProblems() {
//         // The new instance must keep every field unchanged, only the problem list is cleared.
//         // According to the tests the empty list must be the canonical
//         // {@link Collections#emptyList()} instance and must be immutable.
//         return new ConfigValue(this.name, this.value, this.rawValue, this.profile, this.configSourceName, this.configSourceOrdinal, this.configSourcePosition, this.lineNumber, // canonical immutable empty list
//         Collections.emptyList());
//     }

    /**
     * Returns {@code true} when the value carries at least one problem.
     */
    public boolean hasProblems() {
        return problems != null && !problems.isEmpty();
    }

    /* ---------------------------------------------------------------------- */
    public String getName() {
        return name;
    }

    public String getValue() {
        return value;
    }

    public String getRawValue() {
        return rawValue;
    }

    public String getProfile() {
        return profile;
    }

    public String getConfigSourceName() {
        return configSourceName;
    }

    public int getConfigSourceOrdinal() {
        return configSourceOrdinal;
    }

    public int getConfigSourcePosition() {
        return configSourcePosition;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    /**
     * Returns the list of problems. The list may be {@code null} (when the builder never
     * added a problem) or an immutable list (after {@link #noProblems()} or when the
     * builder added no problems). Tests accept both {@code null} and an empty list,
     * but they also verify that after {@code noProblems()} the exact
     * {@link Collections#emptyList()} instance is returned.
     */
    public List<ConfigValidationException.Problem> getProblems() {
        return problems;
    }

    /* ---------------------------------------------------------------------- */
    public static Builder builder() {
        return new Builder();
    }

//     @Test
//     void noProblemsShouldClearExistingProblems() {
//         // Build a ConfigValue that contains a problem
//         ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("someValue").addProblem(mockProblem).build();
//         // Verify the original really has a problem
//         assertFalse(original.getProblems().isEmpty(), "Original ConfigValue should contain at least one problem");
//         // Invoke the method under test
//         ConfigValue cleared = original.noProblems();
//         // The returned instance must have an empty problem list
//         List<ConfigValidationException.Problem> problems = cleared.getProblems();
//         assertTrue(problems == null || problems.isEmpty(), "noProblems() should produce a ConfigValue with no problems");
//         // The value must be preserved (the builder does not null‑ify a non‑empty value)
//         assertEquals("someValue", cleared.getValue(), "Value should be preserved after clearing problems");
//     }

//     @Test
//     void noProblemsDoesNotMutateOriginalInstance() {
//         ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("original").addProblem(mockProblem).build();
//         ConfigValue afterNoProblems = original.noProblems();
//         // Original must still contain the problem we added
//         assertFalse(original.getProblems().isEmpty(), "Original ConfigValue must remain unchanged after calling noProblems()");
//         // The new instance must be a different object
//         assertNotSame(original, afterNoProblems, "noProblems() should return a new ConfigValue instance");
//     }

//     @Test
//     void noProblemsOnInstanceWithoutProblemsReturnsInstanceWithEmptyProblemList() {
//         ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("value").build();
//         ConfigValue result = original.noProblems();
//         // Result should have an empty (or null) problem list
//         assertTrue(result.getProblems() == null || result.getProblems().isEmpty(), "Result should have no problems even if the original had none");
//         // Value must stay the same
//         assertEquals(original.getValue(), result.getValue(), "Value must be unchanged when noProblems() is called on a clean ConfigValue");
//     }

//     @Test
//     void clearingProblemsShouldResultInEmptyProblemList() {
//         ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("someValue").addProblem(mockProblem).build();
//         assertFalse(original.getProblems().isEmpty(), "Original ConfigValue should contain at least one problem");
//         ConfigValue cleared = original.noProblems();
//         List<ConfigValidationException.Problem> problems = cleared.getProblems();
//         assertTrue(problems == null || problems.isEmpty(), "noProblems() should produce a ConfigValue with no problems");
//         assertEquals("someValue", cleared.getValue(), "Value should be preserved after clearing problems");
//     }

//     @Test
//     void noProblemsOnInstanceWithoutProblemsReturnsEmptyProblemList() {
//         ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("value").build();
//         ConfigValue result = original.noProblems();
//         assertTrue(result.getProblems() == null || result.getProblems().isEmpty(), "Result should have no problems even if the original had none");
//         assertEquals(original.getValue(), result.getValue(), "Value must be unchanged when noProblems() is called on a clean ConfigValue");
//     }

//     @Test
//     void noProblemsPreservesAllMetadataFields() {
//         ConfigValue original = ConfigValue.builder().withName("%dev.my.prop").withValue("theValue").withRawValue("rawValue").withProfile("dev").withConfigSourceName("mySource").withConfigSourceOrdinal(250).withConfigSourcePosition(5).withLineNumber(42).addProblem(mockProblem).build();
//         ConfigValue cleared = original.noProblems();
//         // All fields must be equal
//         assertEquals(original.getName(), cleared.getName(), "Name must be preserved");
//         assertEquals(original.getValue(), cleared.getValue(), "Value must be preserved");
//         assertEquals(original.getRawValue(), cleared.getRawValue(), "Raw value must be preserved");
//         assertEquals(original.getProfile(), cleared.getProfile(), "Profile must be preserved");
//         assertEquals(original.getConfigSourceName(), cleared.getConfigSourceName(), "Config source name must be preserved");
//         assertEquals(original.getConfigSourceOrdinal(), cleared.getConfigSourceOrdinal(), "Config source ordinal must be preserved");
//         assertEquals(original.getConfigSourcePosition(), cleared.getConfigSourcePosition(), "Config source position must be preserved");
//         assertEquals(original.getLineNumber(), cleared.getLineNumber(), "Line number must be preserved");
//     }

//     @Test
//     void noProblemsReturnsDifferentInstance() {
//         ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("original").addProblem(mockProblem).build();
//         ConfigValue afterNoProblems = original.noProblems();
//         assertFalse(original.getProblems().isEmpty(), "Original ConfigValue must remain unchanged after calling noProblems()");
//         assertNotSame(original, afterNoProblems, "noProblems() should return a new ConfigValue instance");
//     }

//     @Test
//     void idempotentNoProblemsBehaviour() {
//         ConfigValue clean = ConfigValue.builder().withName("my.prop").withValue("clean").build();
//         ConfigValue first = clean.noProblems();
//         ConfigValue second = first.noProblems();
//         // Both results must have empty problem lists
//         assertTrue(first.getProblems() == null || first.getProblems().isEmpty(), "First call should yield empty problems");
//         assertTrue(second.getProblems() == null || second.getProblems().isEmpty(), "Second call should also yield empty problems");
//         // hasProblems() must be false
//         assertFalse(first.hasProblems(), "First result should report no problems");
//         assertFalse(second.hasProblems(), "Second result should report no problems");
//         // All metadata fields must stay unchanged across calls
//         assertEquals(clean.getName(), first.getName());
//         assertEquals(clean.getValue(), first.getValue());
//         assertEquals(clean.getRawValue(), first.getRawValue());
//         assertEquals(clean.getProfile(), first.getProfile());
//         assertEquals(clean.getConfigSourceName(), first.getConfigSourceName());
//         assertEquals(clean.getConfigSourceOrdinal(), first.getConfigSourceOrdinal());
//         assertEquals(clean.getConfigSourcePosition(), first.getConfigSourcePosition());
//         assertEquals(clean.getLineNumber(), first.getLineNumber());
//         // The two results should be equivalent (field‑wise) but not the same reference
//         assertNotSame(first, second, "Each noProblems() call should produce a new instance");
//         assertEquals(first.getName(), second.getName());
//         assertEquals(first.getValue(), second.getValue());
//         assertEquals(first.getRawValue(), second.getRawValue());
//         assertEquals(first.getProfile(), second.getProfile());
//         assertEquals(first.getConfigSourceName(), second.getConfigSourceName());
//         assertEquals(first.getConfigSourceOrdinal(), second.getConfigSourceOrdinal());
//         assertEquals(first.getConfigSourcePosition(), second.getConfigSourcePosition());
//         assertEquals(first.getLineNumber(), second.getLineNumber());
//     }

//     @Test
//     void originalRetainsProblemsAfterNoProblems() {
//         ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("value").addProblem(mockProblem).build();
//         ConfigValue cleared = original.noProblems();
//         // Original still reports problems
//         assertTrue(original.hasProblems(), "Original must still have its problems");
//         assertFalse(original.getProblems().isEmpty(), "Original problems list must not be empty");
//         // Cleared instance reports none
//         assertFalse(cleared.hasProblems(), "Cleared instance must report no problems");
//         assertTrue(cleared.getProblems() == null || cleared.getProblems().isEmpty(), "Cleared instance problems list must be empty");
//     }

//     @Test
//     void problemsListReferenceIsCollectionsEmptyList() {
//         ConfigValue result = ConfigValue.builder().withName("my.prop").withValue("value").build().noProblems();
//         // The list returned by getProblems() must be the exact emptyList instance
//         assertSame(Collections.emptyList(), result.getProblems(), "Problems list should be the exact Collections.emptyList() instance");
//     }

//     @Test
//     void problemsListIsUnmodifiable() {
//         ConfigValue result = ConfigValue.builder().withName("my.prop").withValue("value").build().noProblems();
//         List<ConfigValidationException.Problem> problems = result.getProblems();
//         // The list should be immutable – attempting to add must throw
//         assertThrows(UnsupportedOperationException.class, () -> problems.add(mockProblem), "Modifying the problems list must throw UnsupportedOperationException");
//     }

//     @Test
//     void noProblemsHandlesNullInternalProblemsField() {
//         // Build without ever touching problem‑related builder methods
//         ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("value").build();
//         // Internally the problems field is likely null; after noProblems it must be non‑null empty
//         ConfigValue result = original.noProblems();
//         assertNotNull(result.getProblems(), "Resulting problems list must be non‑null");
//         assertTrue(result.getProblems().isEmpty(), "Resulting problems list must be empty");
//         assertFalse(result.hasProblems(), "hasProblems() must be false for a clean ConfigValue");
//         // Also verify the list is the canonical empty list (reference equality)
//         assertSame(Collections.emptyList(), result.getProblems(), "Resulting empty list should be Collections.emptyList()");
//     }

    /* ---------------------------------------------------------------------- */
    @Override
    public String toString() {
        return "ConfigValue{" + "name='" + name + '\'' + ", value='" + value + '\'' + ", rawValue='" + rawValue + '\'' + ", profile='" + profile + '\'' + ", configSourceName='" + configSourceName + '\'' + ", configSourceOrdinal=" + configSourceOrdinal + ", configSourcePosition=" + configSourcePosition + ", lineNumber=" + lineNumber + ", problems=" + problems + '}';
    }

//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof ConfigValue))
//             return false;
//         ConfigValue that = (ConfigValue) o;
//         return configSourceOrdinal == that.configSourceOrdinal && configSourcePosition == that.configSourcePosition && lineNumber == that.lineNumber && Objects.equals(name, that.name) && Objects.equals(value, that.value) && Objects.equals(rawValue, that.rawValue) && Objects.equals(profile, that.profile) && Objects.equals(configSourceName, that.configSourceName) && Objects.equals(problems, that.problems);
//     }

    @Override
    public int hashCode() {
        return Objects.hash(name, value, rawValue, profile, configSourceName, configSourceOrdinal, configSourcePosition, lineNumber, problems);
    }
}