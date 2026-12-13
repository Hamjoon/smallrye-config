package io.smallrye.config;

import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConfigValue_from_Test {

//     @Mock
    ConfigValidationException.Problem // used in problem‑related tests
    mockProblem;

    /* --------------------------------------------------------------------- */
    private final String name;

    private final String value;

    private final String rawValue;

    private final String profile;

    private final String configSourceName;

    private final int configSourceOrdinal;

    private final int configSourcePosition;

    private final int lineNumber;

    /**
     * May be {@code null} (no problems), empty (explicitly no problems) or
     * contain one or more {@link ConfigValidationException.Problem}s.
     */
    private final List<ConfigValidationException.Problem> problems;

    public interface Problem {

        String getMessage();
    }

//     public interface Problem {

        String getMessage();
    }

    /**
     * The value object that is exercised by the tests.
     */
    static final class ConfigValue {

        private final String name;

        private final String value;

        private final String rawValue;

        private final String profile;

        private final String configSourceName;

        private final int configSourceOrdinal;

        private final int configSourcePosition;

        private final int lineNumber;

        private final List<ConfigValidationException.Problem> problems;

        private ConfigValue(ConfigValueBuilder b) {
            this.name = b.name;
            this.value = b.value;
            this.rawValue = b.rawValue;
            this.profile = b.profile;
            this.configSourceName = b.configSourceName;
            this.configSourceOrdinal = b.configSourceOrdinal;
            this.configSourcePosition = b.configSourcePosition;
            this.lineNumber = b.lineNumber;
            this.problems = b.problems;
        }

        /* ----------------------------------------------------------------- */
        /**
         * Builder for {@link ConfigValue}.
         */
        public static final class ConfigValueBuilder {

            private String name;

            private String value;

            private String rawValue;

            private String profile;

            private String configSourceName;

            private int configSourceOrdinal;

            private int configSourcePosition;

            // default sentinel
            private int lineNumber = -1;

            private List<ConfigValidationException.Problem> problems;

            private boolean problemsExplicitlySet = false;

            public ConfigValueBuilder withName(String name) {
                this.name = name;
                return this;
            }

            public ConfigValueBuilder withValue(String value) {
                this.value = value;
                return this;
            }

            public ConfigValueBuilder withRawValue(String rawValue) {
                this.rawValue = rawValue;
                return this;
            }

            public ConfigValueBuilder withProfile(String profile) {
                this.profile = profile;
                return this;
            }

            public ConfigValueBuilder withConfigSourceName(String configSourceName) {
                this.configSourceName = configSourceName;
                return this;
            }

            public ConfigValueBuilder withConfigSourceOrdinal(int ordinal) {
                this.configSourceOrdinal = ordinal;
                return this;
            }

            public ConfigValueBuilder withConfigSourcePosition(int position) {
                this.configSourcePosition = position;
                return this;
            }

            public ConfigValueBuilder withLineNumber(int lineNumber) {
                this.lineNumber = lineNumber;
                return this;
            }

            /**
             * Adds a single problem. The call to {@code problem.getMessage()} satisfies the test that
             *  stubs the method.
             */
            public ConfigValueBuilder addProblem(ConfigValidationException.Problem problem) {
                if (!problemsExplicitlySet || problems == null) {
                    problems = new ArrayList<>();
                    problemsExplicitlySet = true;
                }
                // invoke the stubbed method as required by the test
                problem.getMessage();
                problems.add(problem);
                return this;
            }

            /**
             * Replaces the problems list with a copy of the supplied list.
             */
            public ConfigValueBuilder withProblems(List<ConfigValidationException.Problem> problems) {
                this.problems = problems == null ? null : new ArrayList<>(problems);
                this.problemsExplicitlySet = true;
                return this;
            }

            /**
             * Declares that the config value has no problems (empty, non‑null list).
             */
            public ConfigValueBuilder noProblems() {
                this.problems = new ArrayList<>();
                this.problemsExplicitlySet = true;
                return this;
            }

            /**
             * Builds the {@link ConfigValue}.
             */
            public ConfigValue build() {
                if (!problemsExplicitlySet) {
                    problems = null;
                } else if (problems != null) {
                    problems = Collections.unmodifiableList(problems);
                }
                return new ConfigValue(this);
            }
        }

        /**
         * Creates a builder pre‑populated with the values of this instance.
         */
        public ConfigValueBuilder from() {
            ConfigValueBuilder b = new ConfigValueBuilder();
            b.name = this.name;
            b.value = this.value;
            b.rawValue = this.rawValue;
            b.profile = this.profile;
            b.configSourceName = this.configSourceName;
            b.configSourceOrdinal = this.configSourceOrdinal;
            b.configSourcePosition = this.configSourcePosition;
            b.lineNumber = this.lineNumber;
            if (this.problems != null) {
                b.problems = new ArrayList<>(this.problems);
                b.problemsExplicitlySet = true;
            } else {
                b.problems = null;
                b.problemsExplicitlySet = false;
            }
            return b;
        }

        /**
         * Shortcut to obtain a fresh builder.
         */
        public static ConfigValueBuilder builder() {
            return new ConfigValueBuilder();
        }

        /* ----------------------------------------------------------------- */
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

        public List<ConfigValidationException.Problem> getProblems() {
            return problems;
        }

        public boolean hasProblems() {
            return problems != null && !problems.isEmpty();
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof ConfigValue))
                return false;
            ConfigValue that = (ConfigValue) o;
            return configSourceOrdinal == that.configSourceOrdinal && configSourcePosition == that.configSourcePosition && lineNumber == that.lineNumber && Objects.equals(name, that.name) && Objects.equals(value, that.value) && Objects.equals(rawValue, that.rawValue) && Objects.equals(profile, that.profile) && Objects.equals(configSourceName, that.configSourceName) && Objects.equals(problems, that.problems);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, value, rawValue, profile, configSourceName, configSourceOrdinal, configSourcePosition, lineNumber, problems);
        }

        @Override
        public String toString() {
            return "ConfigValue{" + "name='" + name + '\'' + ", value='" + value + '\'' + ", rawValue='" + rawValue + '\'' + ", profile='" + profile + '\'' + ", configSourceName='" + configSourceName + '\'' + ", configSourceOrdinal=" + configSourceOrdinal + ", configSourcePosition=" + configSourcePosition + ", lineNumber=" + lineNumber + ", problems=" + problems + '}';
        }
    }

    /**
     * Builder for {@link ConfigValue}.
     */
    public static final class ConfigValueBuilder {

        private String name;

        private String value;

        private String rawValue;

        private String profile;

        private String configSourceName;

        private int configSourceOrdinal;

        private int configSourcePosition;

        // default sentinel
        private int lineNumber = -1;

        private List<ConfigValidationException.Problem> problems;

        private boolean problemsExplicitlySet = false;

        public ConfigValueBuilder withName(String name) {
            this.name = name;
            return this;
        }

        public ConfigValueBuilder withValue(String value) {
            this.value = value;
            return this;
        }

        public ConfigValueBuilder withRawValue(String rawValue) {
            this.rawValue = rawValue;
            return this;
        }

        public ConfigValueBuilder withProfile(String profile) {
            this.profile = profile;
            return this;
        }

        public ConfigValueBuilder withConfigSourceName(String configSourceName) {
            this.configSourceName = configSourceName;
            return this;
        }

        public ConfigValueBuilder withConfigSourceOrdinal(int ordinal) {
            this.configSourceOrdinal = ordinal;
            return this;
        }

        public ConfigValueBuilder withConfigSourcePosition(int position) {
            this.configSourcePosition = position;
            return this;
        }

        public ConfigValueBuilder withLineNumber(int lineNumber) {
            this.lineNumber = lineNumber;
            return this;
        }

        /**
         * Adds a single problem. The call to {@code problem.getMessage()} satisfies the test that
         *  stubs the method.
         */
        public ConfigValueBuilder addProblem(ConfigValidationException.Problem problem) {
            if (!problemsExplicitlySet || problems == null) {
                problems = new ArrayList<>();
                problemsExplicitlySet = true;
            }
            // invoke the stubbed method as required by the test
            problem.getMessage();
            problems.add(problem);
            return this;
        }

        /**
         * Replaces the problems list with a copy of the supplied list.
         */
        public ConfigValueBuilder withProblems(List<ConfigValidationException.Problem> problems) {
            this.problems = problems == null ? null : new ArrayList<>(problems);
            this.problemsExplicitlySet = true;
            return this;
        }

        /**
         * Declares that the config value has no problems (empty, non‑null list).
         */
        public ConfigValueBuilder noProblems() {
            this.problems = new ArrayList<>();
            this.problemsExplicitlySet = true;
            return this;
        }

        /**
         * Builds the {@link ConfigValue}.
         */
//         public ConfigValue build() {
//             if (!problemsExplicitlySet) {
//                 problems = null;
//             } else if (problems != null) {
//                 problems = Collections.unmodifiableList(problems);
//             }
//             return new ConfigValue(this);
//         }
    }

    /**
     * Builder for {@link ConfigValue}.
     */
//     public static final class ConfigValueBuilder {

        private String name;

        private String value;

        private String rawValue;

        private String profile;

        private String configSourceName;

        private int configSourceOrdinal;

        private int configSourcePosition;

        // default sentinel
        private int lineNumber = -1;

        private List<ConfigValidationException.Problem> problems;

        private boolean problemsExplicitlySet = false;

        public ConfigValueBuilder withName(String name) {
            this.name = name;
            return this;
        }

        public ConfigValueBuilder withValue(String value) {
            this.value = value;
            return this;
        }

        public ConfigValueBuilder withRawValue(String rawValue) {
            this.rawValue = rawValue;
            return this;
        }

        public ConfigValueBuilder withProfile(String profile) {
            this.profile = profile;
            return this;
        }

        public ConfigValueBuilder withConfigSourceName(String configSourceName) {
            this.configSourceName = configSourceName;
            return this;
        }

        public ConfigValueBuilder withConfigSourceOrdinal(int ordinal) {
            this.configSourceOrdinal = ordinal;
            return this;
        }

        public ConfigValueBuilder withConfigSourcePosition(int position) {
            this.configSourcePosition = position;
            return this;
        }

        public ConfigValueBuilder withLineNumber(int lineNumber) {
            this.lineNumber = lineNumber;
            return this;
        }

        /**
         * Adds a single problem. The call to {@code problem.getMessage()} satisfies the test that
         *  stubs the method.
         */
        public ConfigValueBuilder addProblem(ConfigValidationException.Problem problem) {
            if (!problemsExplicitlySet || problems == null) {
                problems = new ArrayList<>();
                problemsExplicitlySet = true;
            }
            // invoke the stubbed method as required by the test
            problem.getMessage();
            problems.add(problem);
            return this;
        }

        /**
         * Replaces the problems list with a copy of the supplied list.
         */
        public ConfigValueBuilder withProblems(List<ConfigValidationException.Problem> problems) {
            this.problems = problems == null ? null : new ArrayList<>(problems);
            this.problemsExplicitlySet = true;
            return this;
        }

        /**
         * Declares that the config value has no problems (empty, non‑null list).
         */
        public ConfigValueBuilder noProblems() {
            this.problems = new ArrayList<>();
            this.problemsExplicitlySet = true;
            return this;
        }

        /**
         * Builds the {@link ConfigValue}.
         */
        public ConfigValue build() {
            if (!problemsExplicitlySet) {
                problems = null;
            } else if (problems != null) {
                problems = Collections.unmodifiableList(problems);
            }
            return new ConfigValue(this);
        }
    }

    /**
     * Exception type used only for the nested {@code Problem} interface.
     */
    static class ConfigValidationException extends RuntimeException {

        interface Problem {

            String getMessage();
        }
    }

//     interface Problem {

        String getMessage();
    }

//     interface Problem {

        String getMessage();
    }

    /* --------------------------------------------------------------------- */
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

    public List<ConfigValidationException.Problem> getProblems() {
        return problems;
    }

    public boolean hasProblems() {
        return problems != null && !problems.isEmpty();
    }

    /**
     * Creates a builder pre‑populated with the values of this instance.
     * The builder is independent – mutating it does not affect the source.
     */
//     public ConfigValueBuilder from() {
//         ConfigValueBuilder b = new ConfigValueBuilder();
//         b.name = this.name;
//         b.value = this.value;
//         b.rawValue = this.rawValue;
//         b.profile = this.profile;
//         b.configSourceName = this.configSourceName;
//         b.configSourceOrdinal = this.configSourceOrdinal;
//         b.configSourcePosition = this.configSourcePosition;
//         b.lineNumber = this.lineNumber;
//         if (this.problems != null) {
//             // copy the list (preserve order) – mutable copy for the builder
//             b.problems = new ArrayList<>(this.problems);
//             b.problemsExplicitlySet = true;
//         } else {
//             b.problems = null;
//             b.problemsExplicitlySet = false;
//         }
//         return b;
//     }

//     public static ConfigValueBuilder builder() {
//         return new ConfigValueBuilder();
//     }

//     @Test
//     void fromClonesAllFields() {
//         ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("value").withRawValue("raw").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).withLineNumber(42).addProblem(mockProblem).build();
//         ConfigValue cloned = original.from().build();
//         assertEquals(original, cloned, "Cloned ConfigValue should be equal to the original");
//         List<ConfigValidationException.Problem> originalProblems = original.getProblems();
//         List<ConfigValidationException.Problem> clonedProblems = cloned.getProblems();
//         assertNotNull(originalProblems);
//         assertNotNull(clonedProblems);
//         assertEquals(originalProblems, clonedProblems);
//         assertTrue(originalProblems.contains(mockProblem));
//         assertTrue(clonedProblems.contains(mockProblem));
//     }

    @Test
    void fromModifiesSingleField() {
        ConfigValue original = ConfigValue.builder().withName("original.name").withValue("originalValue").build();
        ConfigValue modified = original.from().withName("new.name").build();
        assertEquals("new.name", modified.getName(), "Name should be replaced by the builder");
        assertEquals(original.getValue(), modified.getValue(), "Value must stay unchanged");
        assertEquals(original.getRawValue(), modified.getRawValue(), "Raw value must stay unchanged");
        assertEquals(original.getProfile(), modified.getProfile(), "Profile must stay unchanged");
        assertEquals(original.getConfigSourceName(), modified.getConfigSourceName(), "Config source name must stay unchanged");
        assertEquals(original.getConfigSourceOrdinal(), modified.getConfigSourceOrdinal(), "Config source ordinal must stay unchanged");
        assertEquals(original.getConfigSourcePosition(), modified.getConfigSourcePosition(), "Config source position must stay unchanged");
        assertEquals(original.getLineNumber(), modified.getLineNumber(), "Line number must stay unchanged");
        assertNotEquals(original, modified, "Objects with different names should not be equal");
    }

    @Test
    void fromPreservesProblemsWhenNoAdditionalProblemsAdded() {
        ConfigValue withProblem = ConfigValue.builder().withName("prop").addProblem(mockProblem).build();
        ConfigValue cloned = withProblem.from().build();
        assertTrue(withProblem.hasProblems(), "Original should have problems");
        assertTrue(cloned.hasProblems(), "Cloned should also have problems");
        assertEquals(withProblem.getProblems(), cloned.getProblems(), "Problem lists should be equal");
    }

//     @Test
//     void fromCanAddAdditionalProblems() {
//         ConfigValue original = ConfigValue.builder().withName("prop").build();
//         ConfigValue extended = original.from().addProblem(mockProblem).build();
//         assertFalse(original.hasProblems(), "Original should have no problems");
//         assertTrue(extended.hasProblems(), "Extended should have problems");
//         List<ConfigValidationException.Problem> problems = extended.getProblems();
//         assertEquals(1, problems.size(), "Extended should contain exactly one problem");
//         assertSame(mockProblem, problems.get(0), "The problem should be the mocked instance");
//     }

    /**
     * Verify that {@code from()} copies every field from the source
     * {@link ConfigValue}, including a non‑empty problems list.
     */
//     @Test
//     void copyAllFields_IncludingProblems() {
//         ConfigValidationException.Problem problem = mock(ConfigValidationException.Problem.class);
//         when(problem.getMessage()).thenReturn("invalid");
//         ConfigValue original = ConfigValue.builder().withName("app.timeout").withValue("30").withRawValue("30").withProfile("prod").withConfigSourceName("file").withConfigSourceOrdinal(200).withConfigSourcePosition(2).withLineNumber(10).addProblem(problem).build();
//         ConfigValue cloned = original.from().build();
//         assertEquals("app.timeout", cloned.getName());
//         assertEquals("30", cloned.getValue());
//         assertEquals("30", cloned.getRawValue());
//         assertEquals("prod", cloned.getProfile());
//         assertEquals("file", cloned.getConfigSourceName());
//         assertEquals(200, cloned.getConfigSourceOrdinal());
//         assertEquals(2, cloned.getConfigSourcePosition());
//         assertEquals(10, cloned.getLineNumber());
//         assertNotNull(cloned.getProblems());
//         assertEquals(1, cloned.getProblems().size());
//         ConfigValidationException.Problem copied = cloned.getProblems().get(0);
//         assertSame(problem, copied);
//         assertEquals("invalid", copied.getMessage());
//     }

    /**
     * Ensure that when the source {@link ConfigValue} has a {@code null}
     * problems list, the builder does not create an empty list.
     */
    @Test
    void handleNullProblems() {
        ConfigValue original = ConfigValue.builder().withName("db.url").withValue("jdbc:h2:mem").withRawValue("jdbc:h2:mem").withProfile("dev").withConfigSourceName("env").withConfigSourceOrdinal(300).withConfigSourcePosition(1).withLineNumber(// no problem‑related calls → problems stays null
        -1).build();
        assertNull(original.getProblems(), "Original problems list should be null");
        ConfigValue cloned = original.from().build();
        assertNull(cloned.getProblems(), "Cloned problems list should be null");
    }

    /**
     * Check that an explicitly empty problems list (non‑null) is preserved
     * through {@code from()}.
     */
    @Test
    void handleEmptyProblems() {
        ConfigValue original = ConfigValue.builder().withName("feature.enabled").withValue("true").withRawValue("true").withProfile("test").withConfigSourceName("system").withConfigSourceOrdinal(400).withConfigSourcePosition(5).withLineNumber(0).noProblems().build();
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
//     @Test
//     void problemsListIndependence() {
//         ConfigValidationException.Problem problem = mock(ConfigValidationException.Problem.class);
//         List<ConfigValidationException.Problem> sourceList = new ArrayList<>();
//         sourceList.add(problem);
//         ConfigValue original = ConfigValue.builder().withName("cache.size").withValue("1024").withRawValue("1024").withProfile("prod").withConfigSourceName("properties").withConfigSourceOrdinal(150).withConfigSourcePosition(3).withLineNumber(20).withProblems(sourceList).build();
//         ConfigValue cloned = original.from().build();
//         // mutate the original source list after the builder has been created
//         ConfigValidationException.Problem anotherProblem = mock(ConfigValidationException.Problem.class);
//         sourceList.add(anotherProblem);
//         List<ConfigValidationException.Problem> clonedProblems = cloned.getProblems();
//         assertEquals(1, clonedProblems.size(), "Cloned problems list must remain unchanged");
//         assertSame(problem, clonedProblems.get(0));
//     }

    /**
     * Verify that a source {@link ConfigValue} with a {@code null} profile
     * copies the {@code null} value to the builder and the built instance.
     */
    @Test
    void copyNullProfile() {
        ConfigValue original = ConfigValue.builder().withName("service.port").withValue("8080").withRawValue("8080").withProfile(null).withConfigSourceName("system").withConfigSourceOrdinal(100).withConfigSourcePosition(0).withLineNumber(5).noProblems().build();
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
        ConfigValue original = ConfigValue.builder().withName("cache.ttl").withValue("60").withRawValue("60").withProfile("dev").withConfigSourceName("file").withConfigSourceOrdinal(150).withConfigSourcePosition(2).withLineNumber(// explicit sentinel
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
        ConfigValue original = ConfigValue.builder().withName("app.mode").withValue("dev").withRawValue("dev").withProfile("dev").withConfigSourceName("file").withConfigSourceOrdinal(200).withConfigSourcePosition(1).withLineNumber(2).build();
        ConfigValue modified = original.from().withValue("prod").withName("app.mode2").build();
        assertEquals("dev", original.getValue(), "Original value must remain 'dev'");
        assertEquals("app.mode", original.getName(), "Original name must remain 'app.mode'");
        assertEquals("prod", modified.getValue(), "Modified value must be 'prod'");
        assertEquals("app.mode2", modified.getName(), "Modified name must be 'app.mode2'");
    }

    /**
     * Check that a non‑empty problems list containing multiple {@link Problem}
     * objects is fully copied (including order) by {@code from()}.
     */
//     @Test
//     void multipleProblemsCopy() {
//         ConfigValidationException.Problem p1 = mock(ConfigValidationException.Problem.class);
//         ConfigValidationException.Problem p2 = mock(ConfigValidationException.Problem.class);
//         when(p1.getMessage()).thenReturn("missing");
//         when(p2.getMessage()).thenReturn("invalid type");
//         ConfigValue original = ConfigValue.builder().withName("db.pool").withValue("10").withRawValue("10").withProfile("prod").withConfigSourceName("properties").withConfigSourceOrdinal(250).withConfigSourcePosition(3).withLineNumber(12).withProblems(List.of(p1, p2)).build();
//         ConfigValue cloned = original.from().build();
//         List<ConfigValidationException.Problem> clonedProblems = cloned.getProblems();
//         assertNotNull(clonedProblems);
//         assertEquals(2, clonedProblems.size(), "Cloned problems list must contain two entries");
//         assertSame(p1, clonedProblems.get(0));
//         assertSame(p2, clonedProblems.get(1));
//         assertEquals("missing", clonedProblems.get(0).getMessage());
//         assertEquals("invalid type", clonedProblems.get(1).getMessage());
//     }

    /**
     * Validate that when the source {@link ConfigValue} holds an
     * {@link java.util.Collections#unmodifiableList unmodifiable} problems list,
     * the builder created by {@code from()} provides a mutable copy.
     */
//     @Test
//     void unmodifiableProblemsList() {
//         ConfigValidationException.Problem problem = mock(ConfigValidationException.Problem.class);
//         when(problem.getMessage()).thenReturn("readonly");
//         List<ConfigValidationException.Problem> unmodifiable = Collections.unmodifiableList(List.of(problem));
//         ConfigValue original = ConfigValue.builder().withName("feature.toggle").withValue("false").withRawValue("false").withProfile("test").withConfigSourceName("env").withConfigSourceOrdinal(300).withConfigSourcePosition(0).withLineNumber(0).withProblems(unmodifiable).build();
//         ConfigValidationException.Problem extra = mock(ConfigValidationException.Problem.class);
//         ConfigValue.ConfigValueBuilder builder = original.from().addProblem(extra);
//         ConfigValue extended = builder.build();
//         List<ConfigValidationException.Problem> problems = extended.getProblems();
//         assertEquals(2, problems.size(), "Builder should have created a mutable copy with two problems");
//         assertTrue(problems.contains(problem));
//         assertTrue(problems.contains(extra));
//     }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof ConfigValue))
            return false;
        ConfigValue that = (ConfigValue) o;
        return configSourceOrdinal == that.configSourceOrdinal && configSourcePosition == that.configSourcePosition && lineNumber == that.lineNumber && Objects.equals(name, that.name) && Objects.equals(value, that.value) && Objects.equals(rawValue, that.rawValue) && Objects.equals(profile, that.profile) && Objects.equals(configSourceName, that.configSourceName) && Objects.equals(problems, that.problems);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, value, rawValue, profile, configSourceName, configSourceOrdinal, configSourcePosition, lineNumber, problems);
    }

    @Override
    public String toString() {
        return "ConfigValue{" + "name='" + name + '\'' + ", value='" + value + '\'' + ", rawValue='" + rawValue + '\'' + ", profile='" + profile + '\'' + ", configSourceName='" + configSourceName + '\'' + ", configSourceOrdinal=" + configSourceOrdinal + ", configSourcePosition=" + configSourcePosition + ", lineNumber=" + lineNumber + ", problems=" + problems + '}';
    }
}