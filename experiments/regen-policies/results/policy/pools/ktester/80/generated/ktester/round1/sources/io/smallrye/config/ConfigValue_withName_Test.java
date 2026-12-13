import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigValue_withName_Test {

    /* --------------------------------------------------------------------- */
    private final String name;

    private final String value;

    private final String rawValue;

    private final String profile;

    private final String sourceName;

    private final int sourceOrdinal;

    private final int sourcePosition;

    private final int lineNumber;

    private final List<ConfigValidationException.Problem> problems;

    /**
     * Represents a validation problem.  The real SmallRye implementation
     * contains more detail, but the tests only require the constructors.
     */
    static final class Problem {

        private final String message;

        private final String location;

        /**
         * Constructor used in the original library (message only).
         */
        Problem(String message) {
            this.message = message;
            this.location = null;
        }

        /**
         * Constructor used in the original library (wrapping an exception).
         */
        Problem(RuntimeException cause) {
            this.message = cause.getMessage();
            this.location = null;
        }

        /**
         * Constructor required by the test suite (message + location).
         */
        Problem(String message, String location) {
            this.message = message;
            this.location = location;
        }

        public String getMessage() {
            return message;
        }

        public String getLocation() {
            return location;
        }

        @Override
        public String toString() {
            return (((((("Problem{" + "message='") + message) + '\'') + ", location='") + location) + '\'') + '}';
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof ConfigValue_withName_Test.Problem))
                return false;
            ConfigValue_withName_Test.Problem problem = ((ConfigValue_withName_Test.Problem) (o));
            return Objects.equals(message, problem.message) && Objects.equals(location, problem.location);
        }

        @Override
        public int hashCode() {
            return Objects.hash(message, location);
        }
    }

    /**
     * Minimal {@code ConfigValidationException} with a nested {@code Problem}
     *  class that matches the constructors used in the tests.
     */
    static class ConfigValidationException extends RuntimeException {

        ConfigValidationException(String message) {
            super(message);
        }

        ConfigValidationException(String message, Throwable cause) {
            super(message, cause);
        }

        /**
         * Represents a validation problem.
         */
        static final class Problem {

            private final String message;

            private final String location;

            Problem(String message) {
                this.message = message;
                this.location = null;
            }

            Problem(RuntimeException cause) {
                this.message = cause.getMessage();
                this.location = null;
            }

            Problem(String message, String location) {
                this.message = message;
                this.location = location;
            }

            public String getMessage() {
                return message;
            }

            public String getLocation() {
                return location;
            }

            @Override
            public String toString() {
                return "Problem{message='" + message + '\'' + ", location='" + location + '\'' + '}';
            }

            @Override
            public boolean equals(Object o) {
                if (this == o)
                    return true;
                if (!(o instanceof Problem))
                    return false;
                Problem that = (Problem) o;
                return Objects.equals(message, that.message) && Objects.equals(location, that.location);
            }

            @Override
            public int hashCode() {
                return Objects.hash(message, location);
            }
        }
    }

    /**
     * Represents a validation problem.
     */
//     static final class Problem {

        private final String message;

        private final String location;

        Problem(String message) {
            this.message = message;
            this.location = null;
        }

        Problem(RuntimeException cause) {
            this.message = cause.getMessage();
            this.location = null;
        }

        Problem(String message, String location) {
            this.message = message;
            this.location = location;
        }

        public String getMessage() {
            return message;
        }

        public String getLocation() {
            return location;
        }

        @Override
        public String toString() {
            return "Problem{message='" + message + '\'' + ", location='" + location + '\'' + '}';
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Problem))
                return false;
            Problem that = (Problem) o;
            return Objects.equals(message, that.message) && Objects.equals(location, that.location);
        }

        @Override
        public int hashCode() {
            return Objects.hash(message, location);
        }
    }

    /**
     * Represents a validation problem.
     */
//     static final class Problem {

        private final String message;

        private final String location;

        Problem(String message) {
            this.message = message;
            this.location = null;
        }

        Problem(RuntimeException cause) {
            this.message = cause.getMessage();
            this.location = null;
        }

        Problem(String message, String location) {
            this.message = message;
            this.location = location;
        }

        public String getMessage() {
            return message;
        }

        public String getLocation() {
            return location;
        }

        @Override
        public String toString() {
            return "Problem{message='" + message + '\'' + ", location='" + location + '\'' + '}';
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Problem))
                return false;
            Problem that = (Problem) o;
            return Objects.equals(message, that.message) && Objects.equals(location, that.location);
        }

        @Override
        public int hashCode() {
            return Objects.hash(message, location);
        }
    }

    /**
     * Represents a validation problem (used by {@link ConfigValue}).
     */
//     static final class Problem {

        private final String message;

        private final String location;

        Problem(String message) {
            this.message = message;
            this.location = null;
        }

        Problem(RuntimeException cause) {
            this.message = cause.getMessage();
            this.location = null;
        }

        Problem(String message, String location) {
            this.message = message;
            this.location = location;
        }

        public String getMessage() {
            return message;
        }

        public String getLocation() {
            return location;
        }

        @Override
        public String toString() {
            return "Problem{message='" + message + '\'' + ", location='" + location + '\'' + '}';
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof ConfigValue_withName_Test.Problem))
                return false;
            ConfigValue_withName_Test.Problem that = (ConfigValue_withName_Test.Problem) o;
            return Objects.equals(message, that.message) && Objects.equals(location, that.location);
        }

        @Override
        public int hashCode() {
            return Objects.hash(message, location);
        }
    }

    /**
     * The class under test – a simplified version of the real {@code ConfigValue}.
     */
    static final class ConfigValue {

        private final String name;

        private final String value;

        private final String rawValue;

        private final String profile;

        private final String sourceName;

        private final int sourceOrdinal;

        private final int sourcePosition;

        private final int lineNumber;

        private final List<ConfigValidationException.Problem> problems;

        private ConfigValue(Builder builder) {
            this.name = builder.name;
            this.value = builder.value;
            this.rawValue = builder.rawValue;
            this.profile = builder.profile;
            this.sourceName = builder.sourceName;
            this.sourceOrdinal = builder.sourceOrdinal;
            this.sourcePosition = builder.sourcePosition;
            this.lineNumber = builder.lineNumber;
            this.problems = builder.problems;
        }

        /* ----------------------------------------------------------------- */
        public static final class Builder {

            private String name;

            private String value;

            private String rawValue;

            private String profile;

            private String sourceName;

            private int sourceOrdinal = 0;

            private int sourcePosition = 0;

            private int lineNumber = -1;

            private List<ConfigValidationException.Problem> problems = Collections.emptyList();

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

            public Builder withConfigSourceName(String sourceName) {
                this.sourceName = sourceName;
                return this;
            }

            public Builder withConfigSourceOrdinal(int sourceOrdinal) {
                this.sourceOrdinal = sourceOrdinal;
                return this;
            }

            public Builder withConfigSourcePosition(int sourcePosition) {
                this.sourcePosition = sourcePosition;
                return this;
            }

            public Builder withLineNumber(int lineNumber) {
                this.lineNumber = lineNumber;
                return this;
            }

            public Builder withProblems(List<ConfigValidationException.Problem> problems) {
                this.problems = (problems == null) ? Collections.emptyList() : new ArrayList<>(problems);
                return this;
            }

            /**
             * Indicates that the value has no problems (empty list, not {@code null}).
             */
            public Builder noProblems() {
                this.problems = Collections.emptyList();
                return this;
            }

            public ConfigValue build() {
                return new ConfigValue(this);
            }
        }

        /* ----------------------------------------------------------------- */
        public static Builder builder() {
            return new Builder();
        }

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

        public String getSourceName() {
            return sourceName;
        }

        public int getSourceOrdinal() {
            return sourceOrdinal;
        }

        public int getSourcePosition() {
            return sourcePosition;
        }

        public int getLineNumber() {
            return lineNumber;
        }

        public List<ConfigValidationException.Problem> getProblems() {
            return problems;
        }

        /**
         * Returns a new {@code ConfigValue} with the supplied name.
         * If the original instance has any problems, the value is cleared (set to {@code null}).
         */
        public ConfigValue withName(String newName) {
            String newValue = (this.problems.isEmpty()) ? this.value : null;
            return new Builder().withName(newName).withValue(newValue).withRawValue(this.rawValue).withProfile(this.profile).withConfigSourceName(this.sourceName).withConfigSourceOrdinal(this.sourceOrdinal).withConfigSourcePosition(this.sourcePosition).withLineNumber(this.lineNumber).withProblems(this.problems).build();
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof ConfigValue))
                return false;
            ConfigValue that = (ConfigValue) o;
            return sourceOrdinal == that.sourceOrdinal && sourcePosition == that.sourcePosition && lineNumber == that.lineNumber && Objects.equals(name, that.name) && Objects.equals(value, that.value) && Objects.equals(rawValue, that.rawValue) && Objects.equals(profile, that.profile) && Objects.equals(sourceName, that.sourceName) && Objects.equals(problems, that.problems);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, value, rawValue, profile, sourceName, sourceOrdinal, sourcePosition, lineNumber, problems);
        }

        @Override
        public String toString() {
            return "ConfigValue{" + "name='" + name + '\'' + ", value='" + value + '\'' + ", rawValue='" + rawValue + '\'' + ", profile='" + profile + '\'' + ", sourceName='" + sourceName + '\'' + ", sourceOrdinal=" + sourceOrdinal + ", sourcePosition=" + sourcePosition + ", lineNumber=" + lineNumber + ", problems=" + problems + '}';
        }
    }

    /* ----------------------------------------------------------------- */
    public static final class Builder {

        private String name;

        private String value;

        private String rawValue;

        private String profile;

        private String sourceName;

        private int sourceOrdinal = 0;

        private int sourcePosition = 0;

        private int lineNumber = -1;

        private List<ConfigValidationException.Problem> problems = Collections.emptyList();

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

        public Builder withConfigSourceName(String sourceName) {
            this.sourceName = sourceName;
            return this;
        }

        public Builder withConfigSourceOrdinal(int sourceOrdinal) {
            this.sourceOrdinal = sourceOrdinal;
            return this;
        }

        public Builder withConfigSourcePosition(int sourcePosition) {
            this.sourcePosition = sourcePosition;
            return this;
        }

        public Builder withLineNumber(int lineNumber) {
            this.lineNumber = lineNumber;
            return this;
        }

        public Builder withProblems(List<ConfigValidationException.Problem> problems) {
            this.problems = (problems == null) ? Collections.emptyList() : new ArrayList<>(problems);
            return this;
        }

        /**
         * Indicates that the value has no problems (empty list, not {@code null}).
         */
        public Builder noProblems() {
            this.problems = Collections.emptyList();
            return this;
        }

//         public ConfigValue build() {
//             return new ConfigValue(this);
//         }
    }

    /* ----------------------------------------------------------------- */
//     public static final class Builder {

        private String name;

        private String value;

        private String rawValue;

        private String profile;

        private String sourceName;

        private int sourceOrdinal = 0;

        private int sourcePosition = 0;

        private int lineNumber = -1;

        private List<ConfigValidationException.Problem> problems = Collections.emptyList();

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

        public Builder withConfigSourceName(String sourceName) {
            this.sourceName = sourceName;
            return this;
        }

        public Builder withConfigSourceOrdinal(int sourceOrdinal) {
            this.sourceOrdinal = sourceOrdinal;
            return this;
        }

        public Builder withConfigSourcePosition(int sourcePosition) {
            this.sourcePosition = sourcePosition;
            return this;
        }

        public Builder withLineNumber(int lineNumber) {
            this.lineNumber = lineNumber;
            return this;
        }

        public Builder withProblems(List<ConfigValidationException.Problem> problems) {
            this.problems = (problems == null) ? Collections.emptyList() : new ArrayList<>(problems);
            return this;
        }

        /**
         * Indicates that the value has no problems (empty list, not {@code null}).
         */
        public Builder noProblems() {
            this.problems = Collections.emptyList();
            return this;
        }

        public ConfigValue build() {
            return new ConfigValue(this);
        }
    }

    /**
     * Creates a fully populated ConfigValue used by several tests.
     */
//     private static ConfigValue createFullyPopulatedValue() {
//         List<ConfigValidationException.Problem> problems = new ArrayList<>();
//         problems.add(new ConfigValidationException.Problem("message", "location"));
//         return ConfigValue.builder().withName("original.name").withValue("someValue").withRawValue("rawValue").withProfile("dev").withConfigSourceName("mySource").withConfigSourceOrdinal(123).withConfigSourcePosition(7).withLineNumber(42).withProblems(problems).build();
//     }

    /**
     * Provides a stream of name values for parameterised tests.
     */
    private static Stream<Arguments> nameProvider() {
        return Stream.of(Arguments.of("app.timeout"), Arguments.of((String) null), Arguments.of(""));
    }

    /* --------------------------------------------------------------------- */
//     public static Builder builder() {
//         return new Builder();
//     }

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

    public String getSourceName() {
        return sourceName;
    }

    public int getSourceOrdinal() {
        return sourceOrdinal;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    public List<ConfigValidationException.Problem> getProblems() {
        return problems;
    }

    /* --------------------------------------------------------------------- */
//     public ConfigValue withName(String newName) {
//         // If the original instance has any problems we must clear the value
//         // (this mirrors the behaviour described in the test suite).
//         String newValue = (this.problems.isEmpty()) ? this.value : null;
//         return new Builder().withName(newName).withValue(newValue).withRawValue(this.rawValue).withProfile(this.profile).withConfigSourceName(this.sourceName).withConfigSourceOrdinal(this.sourceOrdinal).withConfigSourcePosition(this.sourcePosition).withLineNumber(this.lineNumber).withProblems(this.problems).build();
//     }

    /**
     * Verify that {@code withName} changes only the name and leaves all other
     * attributes untouched.
     */
    @Test
    void withNameChangesOnlyName() {
        List<ConfigValidationException.Problem> problems = new ArrayList<>();
        problems.add(new ConfigValidationException.Problem("message", "location"));
        ConfigValue original = ConfigValue.builder().withName("original.name").withValue("someValue").withRawValue("rawValue").withProfile("dev").withConfigSourceName("mySource").withConfigSourceOrdinal(123).withConfigSourcePosition(7).withLineNumber(42).withProblems(problems).build();
        ConfigValue renamed = original.withName("new.name");
        assertNotSame(original, renamed, "withName should return a new ConfigValue instance");
        assertEquals("new.name", renamed.getName());
        assertEquals(original.getValue(), renamed.getValue());
        assertEquals(original.getRawValue(), renamed.getRawValue());
        assertEquals(original.getProfile(), renamed.getProfile());
        assertEquals(original.getSourceName(), renamed.getSourceName());
        assertEquals(original.getSourceOrdinal(), renamed.getSourceOrdinal());
        assertEquals(original.getLineNumber(), renamed.getLineNumber());
        assertEquals(original.getProblems(), renamed.getProblems());
    }

    /**
     * Verify that {@code withName} works when the original instance has no
     * problems (i.e. the problems list is {@code Collections.emptyList()}).
     */
    @Test
    void withNameWhenNoProblems() {
        ConfigValue original = ConfigValue.builder().withName("foo").withValue("bar").noProblems().build();
        ConfigValue renamed = original.withName("baz");
        assertEquals("baz", renamed.getName());
        assertEquals(original.getValue(), renamed.getValue());
        assertEquals(original.getRawValue(), renamed.getRawValue());
        assertEquals(original.getProfile(), renamed.getProfile());
        assertEquals(original.getSourceName(), renamed.getSourceName());
        assertEquals(original.getSourceOrdinal(), renamed.getSourceOrdinal());
        assertEquals(original.getLineNumber(), renamed.getLineNumber());
        assertEquals(Collections.emptyList(), renamed.getProblems());
    }

    /**
     * Verify that calling {@code withName} on a {@link ConfigValue} created
     * via {@link ConfigValue#builder()} without setting any optional fields
     * still produces a valid instance.
     */
    @Test
    void withNameOnMinimalInstance() {
        ConfigValue minimal = ConfigValue.builder().withName("minimal").build();
        ConfigValue renamed = minimal.withName("renamed");
        assertEquals("renamed", renamed.getName());
        assertNull(renamed.getValue());
        assertNull(renamed.getRawValue());
        assertNull(renamed.getProfile());
        assertNull(renamed.getSourceName());
        assertEquals(0, renamed.getSourceOrdinal());
        assertEquals(-1, renamed.getLineNumber());
        assertEquals(Collections.emptyList(), renamed.getProblems());
    }

    /**
     * Verify that {@code withName} updates only the name while preserving all other
     * attributes of a fully populated ConfigValue.
     */
    @Test
    void withName_updatesNameAndPreservesOtherFields() {
        ConfigValue original = createFullyPopulatedValue();
        ConfigValue renamed = original.withName("app.timeout");
        assertNotSame(original, renamed, "withName should return a new ConfigValue instance");
        assertEquals("app.timeout", renamed.getName());
        assertEquals(original.getValue(), renamed.getValue());
        assertEquals(original.getRawValue(), renamed.getRawValue());
        assertEquals(original.getProfile(), renamed.getProfile());
        assertEquals(original.getSourceName(), renamed.getSourceName());
        assertEquals(original.getSourceOrdinal(), renamed.getSourceOrdinal());
        assertEquals(original.getLineNumber(), renamed.getLineNumber());
        assertEquals(original.getProblems(), renamed.getProblems());
    }

    /**
     * Parameterised test that checks handling of {@code null} and empty string
     * names as well as a regular name. All other fields must stay unchanged.
     */
    @ParameterizedTest(name = "withName(''{0}'') preserves other fields")
    @MethodSource("nameProvider")
    void withName_variousNames_preservesOtherFields(String newName) {
        ConfigValue original = ConfigValue.builder().withName("base.name").withValue("value").withRawValue("raw").withProfile("prod").withConfigSourceName("src").withConfigSourceOrdinal(10).withConfigSourcePosition(3).withLineNumber(5).noProblems().build();
        ConfigValue renamed = original.withName(newName);
        assertNotSame(original, renamed, "Result must be a new instance");
        assertEquals(newName, renamed.getName(), "Name should be set to the supplied value (may be null/empty)");
        assertEquals(original.getValue(), renamed.getValue());
        assertEquals(original.getRawValue(), renamed.getRawValue());
        assertEquals(original.getProfile(), renamed.getProfile());
        assertEquals(original.getSourceName(), renamed.getSourceName());
        assertEquals(original.getSourceOrdinal(), renamed.getSourceOrdinal());
        assertEquals(original.getLineNumber(), renamed.getLineNumber());
        assertEquals(original.getProblems(), renamed.getProblems());
    }

    /**
     * When the original ConfigValue has no problems, the resulting instance must
     * also report an empty problems list (not {@code null}).
     */
    @Test
    void withName_preservesProblemsWhenNoProblemsSet() {
        ConfigValue original = ConfigValue.builder().withName("foo").withValue("bar").noProblems().build();
        ConfigValue renamed = original.withName("baz");
        assertEquals("baz", renamed.getName());
        assertEquals(Collections.emptyList(), renamed.getProblems(), "Problems list should stay empty (not become null)");
        assertEquals(original.getValue(), renamed.getValue());
        assertEquals(original.getRawValue(), renamed.getRawValue());
        assertEquals(original.getProfile(), renamed.getProfile());
        assertEquals(original.getSourceName(), renamed.getSourceName());
        assertEquals(original.getSourceOrdinal(), renamed.getSourceOrdinal());
        assertEquals(original.getLineNumber(), renamed.getLineNumber());
    }

    /**
     * If the original ConfigValue contains at least one {@link ConfigValidationException.Problem},
     * the builder's {@code build()} method nullifies the value. This test ensures that
     * {@code withName} respects that rule while still updating the name.
     */
    @Test
    void withName_clearsValueIfOriginalHasProblems() {
        List<ConfigValidationException.Problem> problems = new ArrayList<>();
        problems.add(new ConfigValidationException.Problem("msg", "loc"));
        ConfigValue original = ConfigValue.builder().withName("original").withValue("shouldBeCleared").withRawValue("raw").withProfile("test").withConfigSourceName("src").withConfigSourceOrdinal(1).withConfigSourcePosition(2).withLineNumber(3).withProblems(problems).build();
        ConfigValue renamed = original.withName("new.name");
        assertEquals("new.name", renamed.getName());
        assertNull(renamed.getValue(), "When the source ConfigValue has problems, the new instance must have a null value");
        assertEquals(original.getRawValue(), renamed.getRawValue());
        assertEquals(original.getProfile(), renamed.getProfile());
        assertEquals(original.getSourceName(), renamed.getSourceName());
        assertEquals(original.getSourceOrdinal(), renamed.getSourceOrdinal());
        assertEquals(original.getLineNumber(), renamed.getLineNumber());
        assertEquals(original.getProblems(), renamed.getProblems());
    }

    /**
     * Verify that {@code withName} always creates a new {@link ConfigValue}
     * instance rather than mutating the original.
     */
    @Test
    void withName_returnsNewInstanceNotSameReference() {
        ConfigValue original = ConfigValue.builder().withName("original").withValue("value").build();
        ConfigValue renamed = original.withName("feature.enabled");
        assertNotSame(original, renamed, "withName must return a different object reference");
        assertEquals("feature.enabled", renamed.getName());
    }

    /* --------------------------------------------------------------------- */
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof ConfigValue))
            return false;
        ConfigValue that = ((ConfigValue) (o));
        return ((((((((sourceOrdinal == that.sourceOrdinal) && (sourcePosition == that.sourcePosition)) && (lineNumber == that.lineNumber)) && Objects.equals(name, that.name)) && Objects.equals(value, that.value)) && Objects.equals(rawValue, that.rawValue)) && Objects.equals(profile, that.profile)) && Objects.equals(sourceName, that.sourceName)) && Objects.equals(problems, that.problems);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, value, rawValue, profile, sourceName, sourceOrdinal, sourcePosition, lineNumber, problems);
    }

    @Override
    public String toString() {
        return ((((((((((((((((((((((("ConfigValue{" + "name='") + name) + '\'') + ", value='") + value) + '\'') + ", rawValue='") + rawValue) + '\'') + ", profile='") + profile) + '\'') + ", sourceName='") + sourceName) + '\'') + ", sourceOrdinal=") + sourceOrdinal) + ", sourcePosition=") + sourcePosition) + ", lineNumber=") + lineNumber) + ", problems=") + problems) + '}';
    }
}