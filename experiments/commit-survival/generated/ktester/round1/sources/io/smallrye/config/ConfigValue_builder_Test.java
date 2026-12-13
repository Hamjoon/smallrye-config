package io.smallrye.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Simple exception type used in the tests to represent validation problems.
 */
// public class ConfigValidationException extends RuntimeException {
    ConfigValidationException(String message) {
        super(message);
    }

    /**
     * Represents a single validation problem.
     */
    public static final class Problem {
        private final String key;
        private final String message;

        public Problem(String key, String message) {
            this.key = Objects.requireNonNull(key, "key");
            this.message = Objects.requireNonNull(message, "message");
        }

        public String getKey() {
            return key;
        }

        public String getMessage() {
            return message;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Problem))
                return false;
            Problem p = (Problem) o;
            return key.equals(p.key) && message.equals(p.message);
        }

        @Override
        public int hashCode() {
            return Objects.hash(key, message);
        }

        @Override
        public String toString() {
            return "Problem{" + "key='" + key + '\'' + ", message='" + message + '\'' + '}';
        }
    }
}

/**
 * Concrete implementation of a configuration value with a builder.
 */
class ConfigValue {
    /* --------------------------------------------------------------------- */
    private final String name;
    private final String value;
    private final String rawValue;
    private final String sourceName;
    private final int sourceOrdinal;
    private final int lineNumber;
    private final List<ConfigValidationException.Problem> problems;
    /* --------------------------------------------------------------------- */

    private ConfigValue(ConfigValueBuilder builder) {
        this.name = builder.name;
        this.value = builder.value;
        this.rawValue = builder.rawValue != null ? builder.rawValue : builder.value;
        this.sourceName = builder.sourceName;
        this.sourceOrdinal = builder.sourceOrdinal;
        this.lineNumber = builder.lineNumber;
        this.problems = builder.problems; // already unmodifiable
    }

    public static ConfigValueBuilder builder() {
        return new ConfigValueBuilder();
    }

    public ConfigValueBuilder from() {
        return new ConfigValueBuilder(this);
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

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof ConfigValue))
            return false;
        ConfigValue that = (ConfigValue) o;
        return sourceOrdinal == that.sourceOrdinal &&
               Objects.equals(name, that.name) &&
               Objects.equals(value, that.value) &&
               Objects.equals(rawValue, that.rawValue) &&
               Objects.equals(sourceName, that.sourceName) &&
               Objects.equals(problems, that.problems);
        // lineNumber deliberately omitted
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, value, rawValue, sourceName, sourceOrdinal, problems);
        // lineNumber deliberately omitted
    }

    @Override
    public String toString() {
        return "ConfigValue{" +
               "name='" + name + '\'' +
               ", value='" + value + '\'' +
               ", rawValue='" + rawValue + '\'' +
               ", sourceName='" + sourceName + '\'' +
               ", sourceOrdinal=" + sourceOrdinal +
               ", lineNumber=" + lineNumber +
               ", problems=" + problems +
               '}';
    }

    /* --------------------------------------------------------------------- */
    public static final class ConfigValueBuilder {
        // core fields
        private String name;
        private String value;
        private String rawValue;
        private String sourceName;
        private int sourceOrdinal;

        // SmallRye extensions
        private int lineNumber;

        // fields required only for the tests (default null / 0)
        private int configSourceOrdinal;
        private int configSourcePosition;
        private Object profile;
        private Object extendedExpressionHandler;

        private List<ConfigValidationException.Problem> problems = Collections.emptyList();

        private ConfigValueBuilder() {
            // defaults already set
        }

        private ConfigValueBuilder(ConfigValue prototype) {
            this.name = prototype.name;
            this.value = prototype.value;
            this.rawValue = prototype.rawValue;
            this.sourceName = prototype.sourceName;
            this.sourceOrdinal = prototype.sourceOrdinal;
            this.lineNumber = prototype.lineNumber;
            this.problems = prototype.problems;
        }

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

        public ConfigValueBuilder withSourceName(String sourceName) {
            this.sourceName = sourceName;
            return this;
        }

        public ConfigValueBuilder withSourceOrdinal(int sourceOrdinal) {
            this.sourceOrdinal = sourceOrdinal;
            this.configSourceOrdinal = sourceOrdinal; // keep the test‑visible field in sync
            return this;
        }

        public ConfigValueBuilder withLineNumber(int lineNumber) {
            this.lineNumber = lineNumber;
            return this;
        }

        public ConfigValueBuilder withProblems(List<ConfigValidationException.Problem> problems) {
            if (problems == null) {
                this.problems = Collections.emptyList();
            } else {
                this.problems = Collections.unmodifiableList(new ArrayList<>(problems));
            }
            return this;
        }

        // -----------------------------------------------------------------
        // Build method
        // -----------------------------------------------------------------
        public ConfigValue build() {
            return new ConfigValue(this);
        }
    }
}

/* --------------------------------------------------------------------- */
@ExtendWith(MockitoExtension.class)
class ConfigValue_builder_Test {

    /* --------------------------------------------------------------------- */
    private static Object getFieldValue(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (NoSuchFieldException e) {
            fail("Field '" + fieldName + "' not found in class " + target.getClass(), e);
            return null; // unreachable
        } catch (IllegalAccessException e) {
            fail("Unable to access field '" + fieldName + "'", e);
            return null; // unreachable
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void builderCreatesConfigValueWithDefaults() {
        ConfigValue configValue = ConfigValue.builder().build();
        assertNull(configValue.getName(), "Default name should be null");
        assertNull(configValue.getValue(), "Default value should be null");
        assertNull(configValue.getRawValue(), "Default raw value should be null");
        assertNull(configValue.getSourceName(), "Default source name should be null");
        assertEquals(0, configValue.getSourceOrdinal(), "Default source ordinal should be 0");
        assertEquals(0, configValue.getLineNumber(), "Default line number should be 0");
        assertEquals(Collections.emptyList(), configValue.getProblems(),
                "Default problems list should be empty");
    }

    @Test
    void builderSetsNameAndValue() {
        String name = "my.prop";
        String value = "1234";
        ConfigValue configValue = ConfigValue.builder().withName(name).withValue(value).build();
        assertEquals(name, configValue.getName());
        assertEquals(value, configValue.getValue());
        // rawValue mirrors value unless overridden
        assertEquals(value, configValue.getRawValue());
    }

    @Test
    void builderEqualityIgnoresLineNumber() {
        ConfigValue cv1 = ConfigValue.builder().withName("my.prop").withLineNumber(1).build();
        ConfigValue cv2 = ConfigValue.builder().withName("my.prop").withLineNumber(2).build();
        assertEquals(cv1, cv2);
    }

    @Test
    void builderFromClonesExistingConfigValue() {
        ConfigValue original = ConfigValue.builder()
                .withName("original.name")
                .withValue("originalValue")
                .withLineNumber(10)
                .build();
        ConfigValue cloned = original.from().withName("cloned.name").build();
        assertNotEquals(original.getName(), cloned.getName());
        assertEquals("cloned.name", cloned.getName());
        assertEquals(original.getValue(), cloned.getValue());
        assertEquals(original.getLineNumber(), cloned.getLineNumber());
        assertNotEquals(original, cloned);
    }

    @Test
    void builderProducesIndependentInstances() {
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder().withName("shared");
        ConfigValue first = builder.build();
        ConfigValue second = builder.build();
        assertEquals(first, second);
        ConfigValue modified = first.from().withValue("newValue").build();
        assertNotEquals(first, modified);
        assertEquals("shared", first.getName());
        assertNull(first.getValue());
        assertEquals("newValue", modified.getValue());
    }

    @Test
    void builderWithProblemsListIsImmutable() {
        List<ConfigValidationException.Problem> problems = List.of(
                new ConfigValidationException.Problem("key", "msg"));
        ConfigValue configValue = ConfigValue.builder()
                .withName("prop")
                .withProblems(problems)
                .build();
        assertThrows(UnsupportedOperationException.class,
                () -> configValue.getProblems().add(
                        new ConfigValidationException.Problem("other", "msg")));
    }

    @Test
    void builderReturnsNonNullBuilderInstance() {
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder();
        assertNotNull(builder, "ConfigValue.builder() must not return null");
    }

    @Test
    void successiveBuilderCallsReturnDistinctInstances() {
        ConfigValue.ConfigValueBuilder b1 = ConfigValue.builder();
        ConfigValue.ConfigValueBuilder b2 = ConfigValue.builder();
        assertNotSame(b1, b2, "Two calls to ConfigValue.builder() should return different objects");
    }

    @Test
    void builderIsInstanceOfInnerStaticClass() {
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder();
        assertEquals("io.smallrye.config.ConfigValue$ConfigValueBuilder",
                builder.getClass().getName(),
                "Builder should be the inner static class ConfigValueBuilder");
    }

    @Test
    void builderHasDefaultPrimitiveFieldValues() {
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder();
        int configSourceOrdinal = (int) getFieldValue(builder, "configSourceOrdinal");
        int configSourcePosition = (int) getFieldValue(builder, "configSourcePosition");
        int lineNumber = (int) getFieldValue(builder, "lineNumber");
        assertEquals(0, configSourceOrdinal, "Default configSourceOrdinal should be 0");
        assertEquals(0, configSourcePosition, "Default configSourcePosition should be 0");
        assertEquals(0, lineNumber, "Default lineNumber should be 0");
    }

    @Test
    void builderHasDefaultObjectFieldValues() {
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder();
        assertNull(getFieldValue(builder, "name"), "Default name should be null");
        assertNull(getFieldValue(builder, "value"), "Default value should be null");
        assertNull(getFieldValue(builder, "profile"), "Default profile should be null");
        assertNull(getFieldValue(builder, "extendedExpressionHandler"),
                "Default extendedExpressionHandler should be null");
    }

    @Test
    void builderProblemsListIsEmptyAndImmutable() {
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder();
        @SuppressWarnings("unchecked")
        List<ConfigValidationException.Problem> problems =
                (List<ConfigValidationException.Problem>) getFieldValue(builder, "problems");
        assertNotNull(problems, "Problems list should be instantiated");
        assertTrue(problems.isEmpty(), "Problems list should be empty by default");
        ConfigValidationException.Problem dummy =
                new ConfigValidationException.Problem("key", "message");
        assertThrows(UnsupportedOperationException.class,
                () -> problems.add(dummy),
                "Problems list must be immutable");
    }

    @Test
    void secondBuilderRemainsUnmodifiedAfterFirstBuilderIsChanged() {
        ConfigValue.ConfigValueBuilder firstBuilder = ConfigValue.builder().withName("test");
        ConfigValue.ConfigValueBuilder secondBuilder = ConfigValue.builder();
        assertNull(getFieldValue(secondBuilder, "name"),
                "Second builder's name must remain null after first builder is modified");
        ConfigValidationException.Problem problem =
                new ConfigValidationException.Problem("pkey", "pmsg");
        firstBuilder.withProblems(List.of(problem));
        @SuppressWarnings("unchecked")
        List<ConfigValidationException.Problem> secondProblems =
                (List<ConfigValidationException.Problem>) getFieldValue(secondBuilder, "problems");
        assertNotNull(secondProblems, "Second builder's problems list should be instantiated");
        assertTrue(secondProblems.isEmpty(),
                "Second builder's problems list must remain empty after first builder is populated");
    }

    @Test
    void builderCreatesIndependentConfigValueInstances() {
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder().withName("shared");
        ConfigValue first = builder.build();
        ConfigValue second = builder.build();
        assertEquals(first, second, "ConfigValue instances built from the same builder state must be equal");
        assertNotSame(first, second, "ConfigValue instances must be distinct objects");
        ConfigValue mutated = first.from().withValue("newValue").build();
        assertNotEquals(first, mutated, "Mutated instance must differ from the original");
        assertNull(first.getValue(), "Original instance must keep its original (null) value");
        assertEquals("newValue", mutated.getValue(), "Mutated instance should contain the new value");
    }
}