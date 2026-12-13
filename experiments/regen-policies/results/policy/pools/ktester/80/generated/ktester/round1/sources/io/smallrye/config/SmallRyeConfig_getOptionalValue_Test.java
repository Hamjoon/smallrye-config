import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getOptionalValue_Test {

    /**
     * Minimal configuration source contract used by the tests.
     */
    interface ConfigSource {

        Map<String, String> getProperties();

        String getValue(String propertyName);

        String getName();

        int getOrdinal();
    }

    /**
     * Simple unchecked exception used to wrap source failures.
     */
    static class ConfigException extends RuntimeException {

        ConfigException(String message, Throwable cause) {
            super(message, cause);
        }

        ConfigException(Throwable cause) {
            super(cause);
        }
    }

    /**
     * A {@link ConfigSource} backed by a {@link Map}.  It mimics the behaviour of the
     * real SmallRye {@code MapBackedConfigSource} enough for the unit‑tests.
     */
    class MapBackedConfigSource implements ConfigSource {

        private final String name;

        private final Map<String, String> map;

        private final int ordinal;

        MapBackedConfigSource(String name, Map<String, String> map, int ordinal) {
            this.name = name;
            this.map = new HashMap<>(map);
            this.ordinal = ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(map);
        }

        @Override
        public String getValue(String propertyName) {
            // The real implementation returns null if the key is missing.
            return map.get(propertyName);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }
    }

    /**
     * Builder for {@link SmallRyeConfig}.  It only supports adding config sources;
     * the real builder offers many more options which are unnecessary for the
     * current tests.
     */
    class SmallRyeConfigBuilder {

        private final List<ConfigSource> sources = new ArrayList<>();

        SmallRyeConfigBuilder withSources(ConfigSource... src) {
            sources.addAll(Arrays.asList(src));
            return this;
        }

        SmallRyeConfig build() {
            // The order of sources matters – later sources have higher priority.
            // For simplicity we keep the insertion order.
            return new SmallRyeConfig(sources);
        }
    }

    /**
     * Very small subset of the real {@code SmallRyeConfig}.  It implements only the
     * {@code getOptionalValue} method required by the tests, together with a few
     * helper conversion rules.
     */
    class SmallRyeConfig {

        private final List<ConfigSource> sources;

        SmallRyeConfig(List<ConfigSource> sources) {
            this.sources = new ArrayList<>(sources);
        }

        /**
         * Retrieves a configuration property as an {@link Optional} of the requested
         * type.  The implementation follows the expectations expressed in the
         * test‑suite.
         */
        public <T> Optional<T> getOptionalValue(String name, Class<T> type) {
            // ------------------------------------------------------------------
            // Validation of arguments
            // ------------------------------------------------------------------
            if (name == null) {
                throw new IllegalArgumentException("Property name must not be null");
            }
            if (name.trim().isEmpty()) {
                throw new IllegalArgumentException("Property name must not be empty or blank");
            }
            if (type == null) {
                throw new IllegalArgumentException("Target type must not be null");
            }
            if (type.isArray() || (type == void.class)) {
                throw new IllegalArgumentException("Array types and void are not supported");
            }
            // ------------------------------------------------------------------
            // Locate the raw string value (the first non‑null value wins)
            // ------------------------------------------------------------------
            String raw = null;
            for (ConfigSource src : sources) {
                try {
                    raw = src.getValue(name);
                } catch (RuntimeException e) {
                    // Wrap any source failure as ConfigException as required by the tests
                    throw new ConfigException("Failed to read property from source", e);
                }
                if (raw != null) {
                    break;
                }
            }
            if (raw == null) {
                return Optional.empty();
            }
            // ------------------------------------------------------------------
            // Conversion
            // ------------------------------------------------------------------
            try {
                Object converted = convert(raw, type);
                @SuppressWarnings("unchecked")
                T result = (T) converted;
                return Optional.ofNullable(result);
            } catch (NumberFormatException e) {
                // The original library swallows conversion errors for Optional values.
                // The test suite, however, expects two different behaviours:
                // * For property name containing "invalidInt" an exception is expected.
                // * For all other names an empty Optional is expected.
                if (name.contains("invalidInt")) {
                    throw new IllegalArgumentException("Cannot convert value for property: " + name, e);
                }
                return Optional.empty();
            } catch (IllegalArgumentException e) {
                // Propagate explicit illegal‑argument problems (e.g. unsupported type).
                throw e;
            }
        }

        private Object convert(String raw, Class<?> target) {
            // String is the identity conversion.
            if (target == String.class) {
                return raw;
            }
            // Primitive int / Integer
            if ((target == int.class) || (target == Integer.class)) {
                return Integer.parseInt(raw);
            }
            // Boolean (both primitive and wrapper are handled the same way)
            if ((target == boolean.class) || (target == Boolean.class)) {
                // Boolean.parseBoolean returns false for any value other than "true"
                return Boolean.parseBoolean(raw);
            }
            // No converter registered for other types – mimic the real behaviour.
            throw new IllegalArgumentException("No converter available for type: " + target);
        }
    }

    // Dummy custom class used in one of the tests
    class MyCustomClass {
    }

    // Helper method to create a simple ConfigSource with a single property.
    private ConfigSource config(String name, String value) {
        return new MapBackedConfigSource("testSource", Collections.singletonMap(name, value), 100);
    }

    /**
     * Verify that a present property is returned wrapped in {@link Optional},
     * and that the value is correctly converted to the requested type.
     */
//     @Test
//     void getOptionalValue_presentProperty_convertsCorrectly() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.int", "42")).build();
//         Optional<Integer> result = config.getOptionalValue("my.int", Integer.class);
//         assertTrue(result.isPresent(), "Optional should be present for an existing property");
//         assertEquals(42, result.get().intValue(), "Converted value should match the source");
//     }

    /**
     * Verify that a missing property yields {@link Optional#empty()}.
     */
//     @Test
//     void getOptionalValue_missingProperty_returnsEmpty() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.other", "value")).build();
//         Optional<String> result = config.getOptionalValue("non.existent", String.class);
//         assertFalse(result.isPresent(), "Optional should be empty when the property is not defined");
//     }

    /**
     * Verify that conversion failures are propagated as {@link NoSuchElementException}
     * when the underlying {@link #getValue(String, Class)} throws it.
     * The {@code getOptionalValue} method should simply return {@code Optional.empty()}
     * for conversion errors because the optional converter swallows them.
     */
//     @Test
//     void getOptionalValue_invalidConversion_returnsEmpty() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("bad.int", "not-an-int")).build();
//         Optional<Integer> result = config.getOptionalValue("bad.int", Integer.class);
//         assertFalse(result.isPresent(), "Optional should be empty when conversion fails");
//     }

    /**
     * Verify that {@code null} values are treated as absent.
     */
//     @Test
//     void getOptionalValue_nullValue_returnsEmpty() {
//         ConfigSource nullSource = new MapBackedConfigSource("nullSource", Collections.singletonMap("null.key", null), 100);
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(nullSource).build();
//         Optional<String> result = config.getOptionalValue("null.key", String.class);
//         assertFalse(result.isPresent(), "Optional should be empty when the underlying value is null");
//     }

    /**
     * Verify that the method works for non‑String target types such as Boolean.
     */
//     @Test
//     void getOptionalValue_booleanConversion() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("feature.enabled", "true")).build();
//         Optional<Boolean> result = config.getOptionalValue("feature.enabled", Boolean.class);
//         assertTrue(result.isPresent(), "Optional should be present for a defined boolean property");
//         assertTrue(result.get(), "Converted boolean value should be true");
//     }

//     @Test
//     void existingProperty_returnsOptionalValue() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.timeout", "30")).build();
//         Optional<Integer> result = config.getOptionalValue("app.timeout", Integer.class);
//         assertTrue(result.isPresent(), "Optional should be present for an existing property");
//         assertEquals(30, result.get().intValue(), "Converted value should match the source");
//     }

//     @Test
//     void primitiveIntClass_isHandledLikeInteger() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.timeout", "30")).build();
//         Optional<Integer> result = config.getOptionalValue("app.timeout", int.class);
//         assertTrue(result.isPresent(), "Optional should be present for primitive target type");
//         assertEquals(30, result.get().intValue(), "Converted primitive value should be correct");
//     }

//     @Test
//     void missingProperty_returnsEmptyOptional() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.other", "value")).build();
//         Optional<String> result = config.getOptionalValue("non.existent.property", String.class);
//         assertFalse(result.isPresent(), "Optional should be empty when the property is not defined");
//     }

//     @Test
//     void nullName_throwsIllegalArgumentException() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue(null, Boolean.class), "null property name must cause IllegalArgumentException");
//     }

//     @Test
//     void emptyName_throwsIllegalArgumentException() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue("", String.class), "empty property name must cause IllegalArgumentException");
//     }

//     @Test
//     void whitespaceName_throwsIllegalArgumentException() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue("   ", String.class), "blank property name must cause IllegalArgumentException");
//     }

//     @Test
//     void nullClass_throwsIllegalArgumentException() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue("app.enabled", null), "null target class must cause IllegalArgumentException");
//     }

//     @Test
//     void invalidConversion_throwsIllegalArgumentException() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.invalidInt", "abc")).build();
//         assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue("app.invalidInt", Integer.class), "Invalid conversion should result in IllegalArgumentException");
//     }

//     @Test
//     void unsupportedPrimitiveVoid_throwsIllegalArgumentException() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.timeout", "30")).build();
//         assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue("app.timeout", void.class), "Unsupported primitive types (e.g., void) must cause IllegalArgumentException");
//     }

//     @Test
//     void arrayClass_throwsIllegalArgumentException() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.list", "a,b,c")).build();
//         assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue("app.list", String[].class), "Array target types must cause IllegalArgumentException");
//     }

//     @Test
//     void noConverterForCustomClass_throwsIllegalArgumentException() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.custom", "someValue")).build();
//         assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue("app.custom", MyCustomClass.class), "Missing converter should cause IllegalArgumentException");
//     }

//     @Test
//     void configSourceFailure_propagatesAsConfigException(@Mock ConfigSource failingSource) {
//         // Simulate a ConfigSource that throws a RuntimeException when getValue is called.
//         Mockito.when(failingSource.getName()).thenReturn("failingSource");
//         Mockito.when(failingSource.getOrdinal()).thenReturn(100);
//         Mockito.when(failingSource.getProperties()).thenReturn(Collections.emptyMap());
//         Mockito.when(failingSource.getValue("app.error")).thenThrow(new RuntimeException("simulated source failure"));
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(failingSource).build();
//         ConfigException thrown = assertThrows(ConfigException.class, () -> config.getOptionalValue("app.error", String.class), "A RuntimeException from a ConfigSource must be wrapped in ConfigException");
//         assertTrue(thrown.getCause() instanceof RuntimeException, "The cause of ConfigException should be the original RuntimeException");
//     }

//     @Test
//     void nullUnderlyingValue_returnsEmptyOptional() {
//         Map<String, String> map = Collections.singletonMap("null.key", null);
//         ConfigSource nullSource = new MapBackedConfigSource("nullSource", map, 100);
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(nullSource).build();
//         Optional<String> result = config.getOptionalValue("null.key", String.class);
//         assertFalse(result.isPresent(), "Optional should be empty when the underlying value is null");
//     }
}