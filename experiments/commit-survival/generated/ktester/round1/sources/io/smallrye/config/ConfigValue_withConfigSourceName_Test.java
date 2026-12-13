package io.smallrye.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for {@link ConfigValue#withConfigSourceName(String)}.
 */
@ExtendWith(MockitoExtension.class)
public class ConfigValue_withConfigSourceName_Test {

    /* ---------------------------------------------------------------------- */
    private static void assertAllOtherFieldsEqual(ConfigValue expected, ConfigValue actual) {
        assertEquals(expected.getName(), actual.getName(), "name");
        assertEquals(expected.getValue(), actual.getValue(), "value");
        assertEquals(expected.getRawValue(), actual.getRawValue(), "rawValue");
        assertEquals(expected.getProfile(), actual.getProfile(), "profile");
        assertEquals(expected.getConfigSourceOrdinal(), actual.getConfigSourceOrdinal(), "configSourceOrdinal");
        assertEquals(expected.getConfigSourcePosition(), actual.getConfigSourcePosition(), "configSourcePosition");
        assertEquals(expected.getLineNumber(), actual.getLineNumber(), "lineNumber");
        assertEquals(expected.getExtendedExpressionHandler(), actual.getExtendedExpressionHandler(),
                "extendedExpressionHandler");
        assertEquals(expected.getProblems(), actual.getProblems(), "problems list");
    }

    @Test
    void shouldSetConfigSourceNameWhenAbsent() {
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("1234")
                .withRawValue("1234")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .withLineNumber(10)
                .build();

        ConfigValue cloned = original.withConfigSourceName("mySource");

        assertNotNull(cloned);
        assertEquals("mySource", cloned.getConfigSourceName(),
                "The config source name should be set to the supplied value");
        // other fields must stay identical
        assertEquals(original.getName(), cloned.getName());
        assertEquals(original.getValue(), cloned.getValue());
        assertEquals(original.getRawValue(), cloned.getRawValue());
        assertEquals(original.getConfigSourceOrdinal(), cloned.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), cloned.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), cloned.getLineNumber());
    }

    @Test
    void shouldOverrideExistingConfigSourceName() {
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withConfigSourceName("oldSource")
                .build();

        ConfigValue overridden = original.withConfigSourceName("newSource");

        assertEquals("newSource", overridden.getConfigSourceName(),
                "The config source name should be overridden with the new value");
        assertEquals(original.getName(), overridden.getName());
        assertEquals(original.getValue(), overridden.getValue());
    }

    @Test
    void shouldReturnNewInstanceAndPreserveEqualitySemantics() {
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .build();

        ConfigValue withName = original.withConfigSourceName("someSource");

        assertNotSame(original, withName, "A new ConfigValue instance must be created");
        assertEquals(original.getName(), withName.getName());
        assertEquals(original.getValue(), withName.getValue());
        // equals ignores the source name
        assertEquals(original, withName, "ConfigValue equality should ignore the config source name");
    }

    @Test
    void shouldReplaceSourceNameWhenOriginalHasNoProblems() {
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withConfigSourceName("src1")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .build();

        ConfigValue result = original.withConfigSourceName("src2");

        assertEquals("src2", result.getConfigSourceName());
        assertAllOtherFieldsEqual(original, result);
        assertEquals("123", result.getValue());
        assertTrue(result.getProblems().isEmpty(), "problems list should be empty");
    }

    @Test
    void shouldReplaceSourceNameWhenProblemsListIsExplicitlyEmpty() {
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("456")
                .withConfigSourceName("srcA")
                .noProblems()
                .build();

        ConfigValue result = original.withConfigSourceName("srcB");

        assertEquals("srcB", result.getConfigSourceName());
        assertEquals("456", result.getValue());
        assertTrue(result.getProblems().isEmpty(), "problems list should be empty");
        assertAllOtherFieldsEqual(original, result);
    }

    @Test
    void shouldKeepProblemsAndClearValueWhenOriginalHasProblems() {
        ConfigValidationException.Problem p = new ConfigValidationException.Problem("msg");
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("789")
                .withConfigSourceName("srcX")
                .withProblems(Collections.singletonList(p))
                .build();

        ConfigValue result = original.withConfigSourceName("srcY");

        assertEquals("srcY", result.getConfigSourceName());
        assertNull(result.getValue(), "value must be null when problems exist");
        assertEquals(1, result.getProblems().size());
        assertEquals(p, result.getProblems().get(0));
        assertAllOtherFieldsEqual(original, result);
    }

    @Test
    void shouldAllowNullSourceName() {
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("abc")
                .withConfigSourceName("srcOld")
                .build();

        ConfigValue result = original.withConfigSourceName(null);

        assertNull(result.getConfigSourceName(), "source name should become null");
        assertAllOtherFieldsEqual(original, result);
        assertEquals("abc", result.getValue());
    }

    @Test
    void shouldTreatExplicitEmptyProblemsListLikeNoProblems() {
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("val")
                .withConfigSourceName("src")
                .withProblems(new ArrayList<>())
                .build();

        ConfigValue result = original.withConfigSourceName("src2");

        assertEquals("src2", result.getConfigSourceName());
        assertEquals("val", result.getValue());
        assertTrue(result.getProblems().isEmpty(), "problems list should stay empty");
        assertAllOtherFieldsEqual(original, result);
    }

    @Test
    void shouldPreserveValueWhenProblemsIsNull() {
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("val")
                .withConfigSourceName("src")
                .withProblems(null)
                .build();

        ConfigValue result = original.withConfigSourceName("src2");

        assertEquals("src2", result.getConfigSourceName());
        assertEquals("val", result.getValue());
        assertNull(result.getProblems(), "problems list should remain null");
        assertAllOtherFieldsEqual(original, result);
    }

    @Test
    void shouldCopyAllAdditionalAttributesUnchanged() {
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("val")
                .withRawValue("${raw}")
                .withProfile("dev")
                .withConfigSourceName("src1")
                .withConfigSourceOrdinal(200)
                .withConfigSourcePosition(5)
                .withLineNumber(42)
                .withExtendedExpressionHandler("handler")
                .noProblems()
                .build();

        ConfigValue result = original.withConfigSourceName("src2");

        assertEquals("src2", result.getConfigSourceName());
        assertAllOtherFieldsEqual(original, result);
        assertEquals("val", result.getValue());
    }

    @Test
    void shouldReplaceEmptyOriginalSourceName() {
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withConfigSourceName("")
                .build();

        ConfigValue result = original.withConfigSourceName("newSrc");

        assertEquals("newSrc", result.getConfigSourceName());
        assertAllOtherFieldsEqual(original, result);
        assertEquals("123", result.getValue());
    }

    @Test
    void shouldAllowSettingEmptySourceName() {
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withConfigSourceName("src")
                .build();

        ConfigValue result = original.withConfigSourceName("");

        assertEquals("", result.getConfigSourceName(), "source name should become empty string");
        assertAllOtherFieldsEqual(original, result);
        assertEquals("123", result.getValue());
    }

    @Test
    void shouldPreserveMultipleProblemsAndClearValue() {
        ConfigValidationException.Problem p1 = new ConfigValidationException.Problem("msg1");
        ConfigValidationException.Problem p2 = new ConfigValidationException.Problem("msg2");
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("bad")
                .withConfigSourceName("src")
                .withProblems(Arrays.asList(p1, p2))
                .build();

        ConfigValue result = original.withConfigSourceName("src2");

        assertEquals("src2", result.getConfigSourceName());
        assertNull(result.getValue(), "value must be cleared when problems exist");
        assertEquals(2, result.getProblems().size());
        assertTrue(result.getProblems().containsAll(Arrays.asList(p1, p2)));
        assertAllOtherFieldsEqual(original, result);
    }

    @Test
    void shouldPreserveZeroOrdinalAndPosition() {
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("zero")
                .withConfigSourceName("src")
                .withConfigSourceOrdinal(0)
                .withConfigSourcePosition(0)
                .build();

        ConfigValue result = original.withConfigSourceName("src");

        assertEquals(0, result.getConfigSourceOrdinal());
        assertEquals(0, result.getConfigSourcePosition());
        assertEquals("src", result.getConfigSourceName());
        assertAllOtherFieldsEqual(original, result);
    }

    @Test
    void shouldPreserveMaxIntOrdinalAndPosition() {
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("max")
                .withConfigSourceName("src")
                .withConfigSourceOrdinal(Integer.MAX_VALUE)
                .withConfigSourcePosition(Integer.MAX_VALUE)
                .build();

        ConfigValue result = original.withConfigSourceName("src");

        assertEquals(Integer.MAX_VALUE, result.getConfigSourceOrdinal());
        assertEquals(Integer.MAX_VALUE, result.getConfigSourcePosition());
        assertAllOtherFieldsEqual(original, result);
    }

    @Test
    void shouldKeepNullValueWhenNoProblems() {
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue(null)
                .withConfigSourceName("src")
                .noProblems()
                .build();

        ConfigValue result = original.withConfigSourceName("src2");

        assertEquals("src2", result.getConfigSourceName());
        assertNull(result.getValue(), "null value must stay null");
        assertTrue(result.getProblems().isEmpty(), "problems list should be empty");
        assertAllOtherFieldsEqual(original, result);
    }

    @Test
    void shouldKeepNullValueWhenProblemsExist() {
        ConfigValidationException.Problem p = new ConfigValidationException.Problem("msg");
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue(null)
                .withConfigSourceName("src")
                .withProblems(Collections.singletonList(p))
                .build();

        ConfigValue result = original.withConfigSourceName("src2");

        assertEquals("src2", result.getConfigSourceName());
        assertNull(result.getValue(), "value remains null");
        assertEquals(1, result.getProblems().size());
        assertEquals(p, result.getProblems().get(0));
        assertAllOtherFieldsEqual(original, result);
    }

    @Test
    void shouldPreserveProfiledNameAndProfileWhenChangingSourceName() {
        ConfigValue original = ConfigValue.builder()
                .withName("%dev.my.prop")
                .withValue("devVal")
                .withConfigSourceName("src")
                .withProfile("dev")
                .build();

        ConfigValue result = original.withConfigSourceName("src2");

        assertEquals("%dev.my.prop", result.getName(), "full name must stay profiled");
        assertEquals("my.prop", result.getNameProfiled(), "profile‑stripped name");
        assertEquals("dev", result.getProfile(), "profile must stay unchanged");
        assertEquals("src2", result.getConfigSourceName());
        assertEquals("devVal", result.getValue());
        assertAllOtherFieldsEqual(original, result);
    }

    /* ---------------------------------------------------------------------- */
    @Override
    public boolean equals(Object o) {
        // The test class does not need equality; this is only here to keep the
        // original structure from the snippet. Real equality logic lives in ConfigValue.
        return super.equals(o);
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }
}

/* -------------------------------------------------------------------------- */
/* Supporting production class (normally would be in its own file)            */
class ConfigValue {

    private final String name;
    private final String value;
    private final String rawValue;
    private final String profile;
    private final String configSourceName;
    private final int configSourceOrdinal;
    private final int configSourcePosition;
    private final int lineNumber;
    private final String extendedExpressionHandler;
    private final List<ConfigValidationException.Problem> problems;

    private ConfigValue(Builder b) {
        this.name = b.name;
        this.value = b.value;
        this.rawValue = b.rawValue;
        this.profile = b.profile;
        this.configSourceName = b.configSourceName;
        this.configSourceOrdinal = b.configSourceOrdinal;
        this.configSourcePosition = b.configSourcePosition;
        this.lineNumber = b.lineNumber;
        this.extendedExpressionHandler = b.extendedExpressionHandler;
        this.problems = b.problems;
    }

    /* ---------------------------------------------------------------------- */
    public static Builder builder() {
        return new Builder();
    }

    /* ---------------------------------------------------------------------- */
    public String getName() {
        return name;
    }

    /** Returns the value (may be {@code null}). */
    public String getValue() {
        return value;
    }

    public String getRawValue() {
        return rawValue;
    }

    /**
     * Returns the profile part of the name if present, otherwise the explicitly set profile.
     */
    public String getProfile() {
        if (profile != null) {
            return profile;
        }
        if (name != null && name.startsWith("%")) {
            int secondDot = name.indexOf('.', 1);
            if (secondDot != -1) {
                return name.substring(1, secondDot);
            }
        }
        return null;
    }

    /**
     * Returns the name without the profile prefix (e.g. {@code my.prop} from {@code %dev.my.prop}).
     */
    public String getNameProfiled() {
        if (name == null) {
            return null;
        }
        if (name.startsWith("%")) {
            int secondDot = name.indexOf('.', 1);
            if (secondDot != -1 && secondDot + 1 < name.length()) {
                return name.substring(secondDot + 1);
            }
        }
        return name;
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

    public String getExtendedExpressionHandler() {
        return extendedExpressionHandler;
    }

    public List<ConfigValidationException.Problem> getProblems() {
        return problems;
    }

    /* ---------------------------------------------------------------------- */
    /**
     * Returns a new {@link ConfigValue} with the supplied source name.
     * If problems are present (non‑null and non‑empty) the value is cleared.
     */
    public ConfigValue withConfigSourceName(String newSourceName) {
        Builder b = new Builder()
                .withName(this.name)
                .withRawValue(this.rawValue)
                .withProfile(this.profile)
                .withConfigSourceName(newSourceName)
                .withConfigSourceOrdinal(this.configSourceOrdinal)
                .withConfigSourcePosition(this.configSourcePosition)
                .withLineNumber(this.lineNumber)
                .withExtendedExpressionHandler(this.extendedExpressionHandler)
                .withProblems(this.problems);

        if (this.problems != null && !this.problems.isEmpty()) {
            b.withValue(null);
        } else {
            b.withValue(this.value);
        }
        return b.build();
    }

    /* ---------------------------------------------------------------------- */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ConfigValue)) return false;
        ConfigValue that = (ConfigValue) o;
        return configSourceOrdinal == that.configSourceOrdinal &&
                configSourcePosition == that.configSourcePosition &&
                lineNumber == that.lineNumber &&
                Objects.equals(name, that.name) &&
                Objects.equals(value, that.value) &&
                Objects.equals(rawValue, that.rawValue) &&
                Objects.equals(profile, that.profile) &&
                Objects.equals(extendedExpressionHandler, that.extendedExpressionHandler) &&
                Objects.equals(problems, that.problems);
        // configSourceName deliberately omitted
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, value, rawValue, profile, configSourceOrdinal,
                configSourcePosition, lineNumber, extendedExpressionHandler, problems);
        // configSourceName omitted on purpose
    }

    @Override
    public String toString() {
        return "ConfigValue{" +
                "name='" + name + '\'' +
                ", value='" + value + '\'' +
                ", rawValue='" + rawValue + '\'' +
                ", profile='" + profile + '\'' +
                ", configSourceName='" + configSourceName + '\'' +
                ", configSourceOrdinal=" + configSourceOrdinal +
                ", configSourcePosition=" + configSourcePosition +
                ", lineNumber=" + lineNumber +
                '}';
    }

    /* ---------------------------------------------------------------------- */
    public static final class Builder {
        private String name;
        private String value;
        private String rawValue;
        private String profile;
        private String configSourceName;
        private int configSourceOrdinal;
        private int configSourcePosition;
        private int lineNumber = -1; // default as in original implementation
        private String extendedExpressionHandler;
        private List<ConfigValidationException.Problem> problems;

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

        public Builder withExtendedExpressionHandler(String handler) {
            this.extendedExpressionHandler = handler;
            return this;
        }

        public Builder withProblems(List<ConfigValidationException.Problem> problems) {
            this.problems = problems;
            return this;
        }

        /** Convenience for an explicit empty problems list. */
        public Builder noProblems() {
            this.problems = Collections.emptyList();
            return this;
        }

        public ConfigValue build() {
            return new ConfigValue(this);
        }
    }
}

/* -------------------------------------------------------------------------- */
/* Minimal placeholder for ConfigValidationException and its Problem class   */
class ConfigValidationException extends RuntimeException {
    static class Problem {
        private final String message;

        Problem(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Problem)) return false;
            Problem problem = (Problem) o;
            return Objects.equals(message, problem.message);
        }

        @Override
        public int hashCode() {
            return Objects.hash(message);
        }

        @Override
        public String toString() {
            return "Problem{" + "message='" + message + '\'' + '}';
        }
    }
}