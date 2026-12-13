import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Objects;

@ExtendWith(MockitoExtension.class)
class ConfigValue_builder_Test {

    // ----------------------------------------------------------------------
    private final String name;

    private final String value;

    private final String rawValue;

    private final String profile;

    private final String configSourceName;

    private final int configSourceOrdinal;

    private final int configSourcePosition;

    private final int lineNumber;

    private final List<ConfigValidationException.Problem> problems;

    // No behaviour required for the current test suite.
    static final class Problem {
    }

    // ----------------------------------------------------------------------
    public static final class ConfigValueBuilder {

        private String name;

        private String value;

        private String rawValue;

        private String profile;

        private String configSourceName;

        private int configSourceOrdinal;

        private int configSourcePosition;

        private int lineNumber;

        private List<ConfigValidationException.Problem> problems;

        private ConfigValueBuilder() {
            // defaults are already the Java defaults (null / 0)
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

        public ConfigValueBuilder withProfile(String profile) {
            this.profile = profile;
            return this;
        }

        public ConfigValueBuilder withConfigSourceName(String configSourceName) {
            this.configSourceName = configSourceName;
            return this;
        }

        public ConfigValueBuilder withConfigSourceOrdinal(int configSourceOrdinal) {
            this.configSourceOrdinal = configSourceOrdinal;
            return this;
        }

        public ConfigValueBuilder withConfigSourcePosition(int configSourcePosition) {
            this.configSourcePosition = configSourcePosition;
            return this;
        }

        public ConfigValueBuilder withLineNumber(int lineNumber) {
            this.lineNumber = lineNumber;
            return this;
        }

        public ConfigValueBuilder withProblems(List<ConfigValidationException.Problem> problems) {
            this.problems = problems;
            return this;
        }

//         public ConfigValue build() {
//             return new ConfigValue(this);
//         }
    }

    /**
     * Minimal placeholder for the {@code ConfigValidationException} used in the tests.
     * Only the nested {@code Problem} type is needed.
     */
    public static class ConfigValidationException extends RuntimeException {

        // No behaviour required for the current test suite.
        public static final class Problem {
        }
    }

    // No behaviour required for the current test suite.
//     public static final class Problem {
    }

    // No behaviour required for the current test suite.
//     public static final class Problem {
    }

    // ----------------------------------------------------------------------
    public static ConfigValueBuilder builder() {
        return new ConfigValueBuilder();
    }

    // ----------------------------------------------------------------------
    public ConfigValueBuilder from() {
        return new ConfigValueBuilder().withName(this.name).withValue(this.value).withRawValue(this.rawValue).withProfile(this.profile).withConfigSourceName(this.configSourceName).withConfigSourceOrdinal(this.configSourceOrdinal).withConfigSourcePosition(this.configSourcePosition).withLineNumber(this.lineNumber).withProblems(this.problems);
    }

    // ----------------------------------------------------------------------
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

//     @Test
//     void builderCreatesConfigValueWithOnlyName() {
//         final String name = "my.prop";
//         ConfigValue configValue = ConfigValue.builder().withName(name).build();
//         assertEquals(name, configValue.getName(), "The name should be set");
//         // The rest of the fields should have their default values (null or 0)
//         assertNull(configValue.getValue(), "Value should be null when not set");
//         assertNull(configValue.getRawValue(), "Raw value should be null when not set");
//         assertNull(configValue.getProfile(), "Profile should be null when not set");
//         assertEquals(0, configValue.getConfigSourceOrdinal(), "Ordinal defaults to 0");
//         assertEquals(0, configValue.getConfigSourcePosition(), "Position defaults to 0");
//         assertEquals(0, configValue.getLineNumber(), "Line number defaults to 0");
//         assertEquals(Collections.emptyList(), configValue.getProblems(), "Problems list should be empty");
//     }

//     @Test
//     void builderSetsAllOptionalFields() {
//         final String name = "my.prop";
//         final String value = "1234";
//         final String profile = "dev";
//         final List<ConfigValidationException.Problem> problems = Collections.emptyList();
//         ConfigValue configValue = ConfigValue.builder().withName(name).withValue(value).withRawValue("raw-" + value).withProfile(profile).withConfigSourceName("mySource").withConfigSourceOrdinal(200).withConfigSourcePosition(5).withLineNumber(42).withProblems(problems).build();
//         assertEquals(name, configValue.getName());
//         assertEquals(value, configValue.getValue());
//         assertEquals("raw-" + value, configValue.getRawValue());
//         assertEquals(profile, configValue.getProfile());
//         assertEquals("mySource", configValue.getConfigSourceName());
//         assertEquals(200, configValue.getConfigSourceOrdinal());
//         assertEquals(5, configValue.getConfigSourcePosition());
//         assertEquals(42, configValue.getLineNumber());
//         assertEquals(problems, configValue.getProblems());
//     }

//     @Test
//     void twoBuildersWithSameDataProduceEqualConfigValues() {
//         ConfigValue v1 = ConfigValue.builder().withName("my.prop").withValue("v").withLineNumber(10).build();
//         ConfigValue v2 = ConfigValue.builder().withName("my.prop").withValue("v").withLineNumber(10).build();
//         assertEquals(v1, v2, "ConfigValues built with identical data must be equal");
//         assertEquals(v1.hashCode(), v2.hashCode(), "Equal objects must have the same hashCode");
//     }

//     @Test
//     void builderReturnsFreshInstanceEachCall() {
//         ConfigValue.ConfigValueBuilder firstBuilder = ConfigValue.builder();
//         ConfigValue.ConfigValueBuilder secondBuilder = ConfigValue.builder();
//         // Mutate the first builder; the second must stay unaffected.
//         firstBuilder.withName("first");
//         secondBuilder.withName("second");
//         ConfigValue first = firstBuilder.build();
//         ConfigValue second = secondBuilder.build();
//         assertNotEquals(first.getName(), second.getName(), "Two builders obtained from separate builder() calls must be independent");
//     }

//     @Test
//     void cloningViaFromProducesEqualButIndependentInstance() {
//         ConfigValue original = ConfigValue.builder().withName("original").withValue("value").withLineNumber(7).build();
//         // Clone and change only the name
//         ConfigValue clone = original.from().withName("clone").build();
//         // The clone must differ in name but keep the other fields identical
//         assertEquals("clone", clone.getName());
//         assertEquals(original.getValue(), clone.getValue());
//         assertEquals(original.getLineNumber(), clone.getLineNumber());
//         // Equality must reflect the changed name
//         assertNotEquals(original, clone);
//     }

//     @Test
//     @DisplayName("ConfigValue.builder() returns a non‑null ConfigValueBuilder")
//     void builderReturnsNonNullBuilderInstance() {
//         ConfigValue.ConfigValueBuilder builder = ConfigValue.builder();
//         assertNotNull(builder, "builder() must not return null");
//         // The concrete type is an inner static class; we only check assignability.
//         assertTrue(builder instanceof ConfigValue.ConfigValueBuilder, "builder() must return an instance of ConfigValueBuilder");
//     }

//     @Test
//     @DisplayName("Successive calls to ConfigValue.builder() return distinct instances")
//     void builderReturnsDistinctInstancesOnSuccessiveCalls() {
//         ConfigValue.ConfigValueBuilder builder1 = ConfigValue.builder();
//         ConfigValue.ConfigValueBuilder builder2 = ConfigValue.builder();
//         assertNotSame(builder1, builder2, "Each call to builder() should produce a new builder object");
//     }

//     @Test
//     @DisplayName("Builder can build a ConfigValue without throwing exceptions")
//     void builderCanBuildWithoutException() {
//         // Minimal valid build: only a name is required for a sensible ConfigValue.
//         ConfigValue config = ConfigValue.builder().withName("minimal").build();
//         assertNotNull(config, "build() must return a non‑null ConfigValue");
//         assertEquals("minimal", config.getName(), "The name set via the builder must be present");
//     }

//     @Test
//     @DisplayName("Default builder state yields a ConfigValue with all defaults")
//     void defaultBuilderStateProducesDefaults() {
//         // Build without setting anything. The builder may still allow a null name.
//         ConfigValue config = ConfigValue.builder().build();
//         assertNull(config.getName(), "Default name should be null");
//         assertNull(config.getValue(), "Default value should be null");
//         assertNull(config.getRawValue(), "Default raw value should be null");
//         assertNull(config.getProfile(), "Default profile should be null");
//         assertNull(config.getConfigSourceName(), "Default config source name should be null");
//         assertEquals(0, config.getConfigSourceOrdinal(), "Default ordinal should be 0");
//         assertEquals(0, config.getConfigSourcePosition(), "Default position should be 0");
//         assertEquals(0, config.getLineNumber(), "Default line number should be 0");
//         assertEquals(Collections.emptyList(), config.getProblems(), "Default problems list should be empty");
//     }

//     @Test
//     @DisplayName("Fluent API returns the same builder instance for each withX call")
//     void fluentInterfaceReturnsSameBuilderReference() {
//         ConfigValue.ConfigValueBuilder builder = ConfigValue.builder();
//         ConfigValue.ConfigValueBuilder afterName = builder.withName("test");
//         ConfigValue.ConfigValueBuilder afterValue = afterName.withValue("val");
//         ConfigValue.ConfigValueBuilder afterSource = afterValue.withConfigSourceName("src");
//         ConfigValue.ConfigValueBuilder afterOrdinal = afterSource.withConfigSourceOrdinal(100);
//         ConfigValue.ConfigValueBuilder afterPosition = afterOrdinal.withConfigSourcePosition(2);
//         ConfigValue.ConfigValueBuilder afterLine = afterPosition.withLineNumber(10);
//         ConfigValue.ConfigValueBuilder afterProfile = afterLine.withProfile("dev");
//         ConfigValue.ConfigValueBuilder afterProblems = afterProfile.withProblems(Collections.emptyList());
//         // All references must be identical to the original builder
//         assertSame(builder, afterName, "withName should return the same builder");
//         assertSame(builder, afterValue, "withValue should return the same builder");
//         assertSame(builder, afterSource, "withConfigSourceName should return the same builder");
//         assertSame(builder, afterOrdinal, "withConfigSourceOrdinal should return the same builder");
//         assertSame(builder, afterPosition, "withConfigSourcePosition should return the same builder");
//         assertSame(builder, afterLine, "withLineNumber should return the same builder");
//         assertSame(builder, afterProfile, "withProfile should return the same builder");
//         assertSame(builder, afterProblems, "withProblems should return the same builder");
//     }

//     @Test
//     @DisplayName("Builder accepts null values for optional fields without throwing")
//     void builderAcceptsNullForOptionalFields() {
//         ConfigValue config = ConfigValue.builder().withName(null).withValue(null).withRawValue(null).withProfile(null).withConfigSourceName(null).withConfigSourceOrdinal(0).withConfigSourcePosition(0).withLineNumber(0).withProblems(null).build();
//         // Verify that nulls are preserved (or defaulted) and no exception was thrown
//         assertNull(config.getName(), "Name should be null when set to null");
//         assertNull(config.getValue(), "Value should be null when set to null");
//         assertNull(config.getRawValue(), "Raw value should be null when set to null");
//         assertNull(config.getProfile(), "Profile should be null when set to null");
//         assertNull(config.getConfigSourceName(), "Config source name should be null when set to null");
//         // Primitive defaults remain zero
//         assertEquals(0, config.getConfigSourceOrdinal());
//         assertEquals(0, config.getConfigSourcePosition());
//         assertEquals(0, config.getLineNumber());
//         // Problems list – implementation may convert null to empty list; we accept either.
//         List<?> problems = config.getProblems();
//         assertTrue(problems == null || problems.isEmpty(), "Problems should be null or empty when set to null");
//     }

//     @Test
//     @DisplayName("Two independent builders produce independent ConfigValue instances")
//     void independentBuildersProduceIndependentConfigValues() {
//         // First builder
//         ConfigValue.ConfigValueBuilder builder1 = ConfigValue.builder().withName("first").withValue("one");
//         // Second builder
//         ConfigValue.ConfigValueBuilder builder2 = ConfigValue.builder().withName("second").withValue("two");
//         ConfigValue cv1 = builder1.build();
//         ConfigValue cv2 = builder2.build();
//         // Verify each ConfigValue reflects its own builder's data
//         assertEquals("first", cv1.getName());
//         assertEquals("one", cv1.getValue());
//         assertEquals("second", cv2.getName());
//         assertEquals("two", cv2.getValue());
//         // Ensure they are not equal (different data) and not the same instance
//         assertNotEquals(cv1, cv2);
//         assertNotSame(cv1, cv2);
//     }

    // ----------------------------------------------------------------------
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

    @Override
    public String toString() {
        return "ConfigValue{" + "name='" + name + '\'' + ", value='" + value + '\'' + ", rawValue='" + rawValue + '\'' + ", profile='" + profile + '\'' + ", configSourceName='" + configSourceName + '\'' + ", configSourceOrdinal=" + configSourceOrdinal + ", configSourcePosition=" + configSourcePosition + ", lineNumber=" + lineNumber + ", problems=" + problems + '}';
    }
}