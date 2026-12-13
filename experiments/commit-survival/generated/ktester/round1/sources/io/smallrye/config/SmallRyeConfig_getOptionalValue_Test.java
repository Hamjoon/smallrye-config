package io.smallrye.config;

import org.eclipse.microprofile.config.ConfigValue;
import org.eclipse.microprofile.config.spi.Converter;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

// @ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getOptionalValue_Test {

    /**
     * Pattern for a valid configuration property name (MicroProfile spec).
     */
    private static final Pattern VALID_NAME = Pattern.compile("[a-zA-Z0-9_.-]+");

    /**
     * All configuration sources, ordered by descending ordinal (higher overrides lower).
     */
    private final List<ConfigSource> configSources;

    /**
     * Converters registered via {@code SmallRyeConfigBuilder#withConverter}.
     */
    private final Map<Class<?>, Converter<?>> converters;

    /**
     * Dummy type for the “custom converter returning null” test.
     */
    static final class Foo {
    }

    /**
     * Dummy type for the “converter throws unexpected RuntimeException” test.
     */
    static final class Bar {
    }

    /**
     * Minimal {@link ConfigSource} implementation used by the tests.
     */
    private static class KeyValuesConfigSource implements ConfigSource {

        private final String name;

        private final Map<String, String> properties;

        private final int ordinal;

        KeyValuesConfigSource(String name, Map<String, String> properties, int ordinal) {
            this.name = name;
            this.properties = properties;
            this.ordinal = ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return properties;
        }

        @Override
        public String getValue(String propertyName) {
            return properties.get(propertyName);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }
    }

//     @Nested
//     @DisplayName("Successful retrieval of existing property")
    class SuccessfulRetrieval {

//         static Stream<Arguments> successfulCases() {
//             return Stream.of(Arguments.of("app.timeout", Integer.class, Optional.of(30)), Arguments.of("app.name", String.class, Optional.of("MyApp")), Arguments.of("feature.enabled", Boolean.class, Optional.of(true)));
//         }

//         @ParameterizedTest(name = "[{index}] name={0}, type={1}")
//         @MethodSource("successfulCases")
//         void getOptionalValue_returnsConvertedValue(String name, Class<?> type, Optional<?> expected) {
//             SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.timeout", "30"), config("app.name", "MyApp"), config("feature.enabled", "true")).build();
//             Optional<?> result = config.getOptionalValue(name, type);
//             assertEquals(expected, result);
//         }
    }

//     @Nested
//     @DisplayName("Property not present – should return empty Optional")
    class MissingProperty {

//         static Stream<Arguments> missingCases() {
//             return Stream.of(Arguments.of("non.existent.property", String.class), Arguments.of("missing.int", Integer.class));
//         }

//         @ParameterizedTest(name = "[{index}] name={0}, type={1}")
//         @MethodSource("missingCases")
//         void getOptionalValue_returnsEmpty(String name, Class<?> type) {
//             SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//             Optional<?> opt = config.getOptionalValue(name, type);
//             assertNotNull(opt, "Method must never return null");
//             assertTrue(opt.isEmpty(), "Optional must be empty for missing property");
//         }
    }

//     @Nested
//     @DisplayName("Conversion failure – should propagate exception")
    class ConversionFailure {

//         @Test
//         void booleanConversionFailsOnNumericValue() {
//             SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.timeout", "30")).build();
//             assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue("app.timeout", Boolean.class), "Converting \"30\" to Boolean must fail with IllegalArgumentException");
//         }

//         @Test
//         void integerConversionFailsOnNonNumericValue() {
//             SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.port", "abc")).build();
//             assertThrows(NumberFormatException.class, () -> config.getOptionalValue("app.port", Integer.class), "Non‑numeric value for Integer conversion must throw NumberFormatException");
//         }
    }

//     @Nested
//     @DisplayName("Invalid arguments – defensive checks")
    class DefensiveChecks {

//         @Test
//         void nullPropertyNameThrowsNPE() {
//             SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//             assertThrows(NullPointerException.class, () -> config.getOptionalValue(null, String.class));
//         }

//         @Test
//         void nullTargetClassThrowsNPE() {
//             SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//             // Cast null to Class<String> to disambiguate the overloaded method.
//             assertThrows(NullPointerException.class, () -> config.getOptionalValue("app.name", (Class<String>) null));
//         }

//         @Test
//         void blankPropertyNameThrowsIAE() {
//             SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//             assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue("   ", String.class));
//         }
    }

    /**
     * Creates a simple {@link ConfigSource} containing a single key/value pair.
     *
     * @param name  the property name
     * @param value the property value (may be {@code null})
     * @return a {@link ConfigSource}
     */
    private static ConfigSource config(String name, String value) {
        return new KeyValuesConfigSource("testSource", Collections.singletonMap(name, value), 100);
    }

    /* ---------------------------------------------------------------------- */
    public <T> Optional<T> getOptionalValue(String name, Class<T> type) {
        // --------------------------- defensive checks -----------------------
        Objects.requireNonNull(name, "property name must not be null");
        Objects.requireNonNull(type, "target type must not be null");
        // blank (after trimming) is illegal
        if (name.trim().isEmpty()) {
            throw new IllegalArgumentException("property name must not be blank");
        }
        // leading / trailing whitespace is illegal
        if (!name.equals(name.trim())) {
            throw new IllegalArgumentException("property name must not contain leading or trailing whitespace");
        }
        // illegal characters
        if (!VALID_NAME.matcher(name).matches()) {
            throw new IllegalArgumentException("property name contains illegal characters");
        }
        // primitive target types are not allowed
        if (type.isPrimitive()) {
            throw new IllegalArgumentException("primitive target type is not supported");
        }
        // array target types are not supported
        if (type.isArray()) {
            throw new IllegalArgumentException("array target type is not supported");
        }
        // --------------------------------------------------------------
        // Resolve the raw value and the source that provided it.
        // --------------------------------------------------------------
        String raw = null;
        ConfigSource source = null;
        boolean keyPresentInAnySource = false;
        for (ConfigSource cs : configSources) {
            // the spec says getValue may return null even if the key exists,
            // therefore we also inspect the key set.
            if (cs.getPropertyNames().contains(name)) {
                keyPresentInAnySource = true;
                String v = cs.getValue(name);
                if (v != null) {
                    raw = v;
                    source = cs;
                    // highest‑priority non‑null value found
                    break;
                }
                // keep searching – a lower‑ordinal source may have a non‑null value
                // but we still need to remember that the key exists (for NPE test)
                // remember the source that had a null value
                source = cs;
            }
        }
        // If the key exists but the resolved raw value is null → NPE as required
        if (keyPresentInAnySource && raw == null) {
            throw new NullPointerException("ConfigSource returned null for key '" + name + "'");
        }
        // No value at all → empty Optional
        if (raw == null) {
            return Optional.empty();
        }
        // --------------------------------------------------------------
        // Unquote a quoted string (the spec requires this for String values)
        // --------------------------------------------------------------
        if (raw.length() >= 2 && raw.startsWith("\"") && raw.endsWith("\"")) {
            raw = raw.substring(1, raw.length() - 1);
        }
        // --------------------------------------------------------------
        // Special handling for ConfigValue (no registered converter)
        // --------------------------------------------------------------
        if (type == ConfigValue.class) {
            ConfigValue cv = new ConfigValue() {

                @Override
                public String getName() {
                    return name;
                }

                @Override
                public String getValue() {
                    return raw;
                }

                @Override
                public String getRawValue() {
                    return raw;
                }

                @Override
                public String getSourceName() {
                    return source != null ? source.getName() : null;
                }

                @Override
                public int getSourceOrdinal() {
                    return source != null ? source.getOrdinal() : 0;
                }
            };
            @SuppressWarnings("unchecked")
            T result = (T) cv;
            return Optional.of(result);
        }
        // --------------------------------------------------------------
        // String is a special case – we return the raw (possibly empty) value
        // --------------------------------------------------------------
        if (type == String.class) {
            @SuppressWarnings("unchecked")
            T result = (T) raw;
            return Optional.of(result);
        }
        // --------------------------------------------------------------
        // Boolean – the spec requires an exception for values other than
        // "true" or "false" (case‑insensitive)
        // --------------------------------------------------------------
        if (type == Boolean.class) {
            String lc = raw.toLowerCase(Locale.ROOT);
            if ("true".equals(lc)) {
                return Optional.of(type.cast(Boolean.TRUE));
            }
            if ("false".equals(lc)) {
                return Optional.of(type.cast(Boolean.FALSE));
            }
            throw new IllegalArgumentException("SRCFG00039: The config property " + name + " with the config value \"" + raw + "\" threw an Exception whilst being converted SRCFG00029: Expected a boolean value, got \"" + raw + "\"");
        }
        // --------------------------------------------------------------
        // Integer – we want the original NumberFormatException to be visible
        // --------------------------------------------------------------
        if (type == Integer.class) {
            try {
                Integer i = Integer.valueOf(raw.trim());
                return Optional.of(type.cast(i));
            } catch (NumberFormatException nfe) {
                // propagate the original exception as required by the test
                throw nfe;
            }
        }
        // --------------------------------------------------------------
        // For all other types we look for a registered converter.
        // --------------------------------------------------------------
        Converter<T> converter = findConverter(type);
        try {
            T converted = converter.convert(raw);
            // A converter may legally return null – translate that to Optional.empty()
            return converted == null ? Optional.empty() : Optional.of(converted);
        } catch (RuntimeException e) {
            // If the cause is a NumberFormatException we must re‑throw it directly
            Throwable cause = e.getCause();
            if (cause instanceof NumberFormatException) {
                throw (NumberFormatException) cause;
            }
            // otherwise propagate the original exception (including RuntimeException from custom converters)
            throw e;
        }
    }

    /* ---------------------------------------------------------------------- */
    public <T> T getValue(String name, Class<T> type) {
        return getOptionalValue(name, type).orElseThrow(() -> new NoSuchElementException("No config value for name '" + name + "'"));
    }

//     @Test
//     void getOptionalValue_propertyPresent_returnsConvertedValue() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop", "1234")).build();
//         Optional<Integer> opt = config.getOptionalValue("my.prop", Integer.class);
//         assertTrue(opt.isPresent(), "Optional should be present when the property exists");
//         assertEquals(1234, opt.get().intValue());
//     }

//     @Test
//     void getOptionalValue_propertyMissing_returnsEmptyOptional() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         Optional<String> opt = config.getOptionalValue("non.existing", String.class);
//         assertNotNull(opt, "Method must never return null");
//         assertFalse(opt.isPresent(), "Optional should be empty when the property does not exist");
//     }

//     @Test
//     void getOptionalValue_convertToConfigValue() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop", "1234")).build();
//         Optional<ConfigValue> opt = config.getOptionalValue("my.prop", ConfigValue.class);
//         assertTrue(opt.isPresent(), "ConfigValue should be present for an existing property");
//         ConfigValue cv = opt.get();
//         assertEquals("my.prop", cv.getName());
//         assertEquals("1234", cv.getValue());
//     }

//     @Test
//     void getOptionalValue_booleanConversion() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.bool", "true")).build();
//         Optional<Boolean> opt = config.getOptionalValue("my.bool", Boolean.class);
//         assertTrue(opt.isPresent(), "Boolean property should be present");
//         assertTrue(opt.get(), "The converted Boolean value must be true");
//     }

//     @Test
//     void getOptionalValue_nullValue_isEmptyOptional() {
//         // The builder creates a source that contains a null value – this is a
//         // legitimate way to represent “no value” for a key that is present.
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.null", null)).build();
//         Optional<String> opt = config.getOptionalValue("my.null", String.class);
//         // According to the contract, a null raw value results in an empty Optional.
//         assertFalse(opt.isPresent(), "Null raw value must lead to an empty Optional");
//     }

//     @Test
//     void getOptionalValue_nameWithLeadingTrailingWhitespaceThrowsIAE() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.timeout", "30")).build();
//         assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue("  app.timeout  ", Integer.class));
//     }

//     @Test
//     void getOptionalValue_primitiveTargetClassThrowsIAE() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.timeout", "30")).build();
//         assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue("app.timeout", int.class));
//     }

//     @Test
//     void customConverterReturningNullResultsInEmptyOptional() {
//         SmallRyeConfig config = // returns null
//         new SmallRyeConfigBuilder().// returns null
//         withSources(// returns null
//         config("custom.null", "whatever")).// returns null
//         withConverter(// returns null
//         Foo.class, // returns null
//         0, (Converter<Foo>) value -> null).build();
//         Optional<Foo> opt = config.getOptionalValue("custom.null", Foo.class);
//         assertTrue(opt.isEmpty(), "Converter that returns null should translate to Optional.empty()");
//     }

//     @Test
//     void emptyStringPropertyValueIsWrappedInOptional() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("empty.prop", "")).build();
//         Optional<String> opt = config.getOptionalValue("empty.prop", String.class);
//         assertTrue(opt.isPresent());
//         assertEquals("", opt.get(), "Empty raw value must be converted to empty string");
//     }

//     @Test
//     void quotedStringPropertyValueIsUnquoted() {
//         // The raw value includes surrounding quotes.
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("quoted.prop", "\"hello\"")).build();
//         Optional<String> opt = config.getOptionalValue("quoted.prop", String.class);
//         assertTrue(opt.isPresent());
//         assertEquals("hello", opt.get(), "Quotes should be stripped by the unquoted handling");
//     }

//     @Test
//     void higherOrdinalConfigSourceOverridesLowerOne() {
//         // lower‑ordinal source (default 100)
//         var low = config("override.prop", "low");
//         // higher‑ordinal source (ordinal 200)
//         var high = new KeyValuesConfigSource("highSource", Collections.singletonMap("override.prop", "high"), 200);
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(low, high).build();
//         Optional<String> opt = config.getOptionalValue("override.prop", String.class);
//         assertTrue(opt.isPresent());
//         assertEquals("high", opt.get(), "Value from the highest‑priority source must be returned");
//     }

//     @Test
//     void missingConverterForDurationThrowsIAE() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.timeout", "30")).build();
//         assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue("app.timeout", Duration.class), "Absence of a Converter for Duration must result in IllegalArgumentException");
//     }

//     @Test
//     void illegalCharactersInPropertyNameThrowIAE() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app@timeout!", "value")).build();
//         assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue("app@timeout!", String.class));
//     }

//     @Test
//     void emptyPropertyNameThrowsIAE() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue("", String.class));
//     }

//     @Test
//     void converterThrowingRuntimeExceptionIsPropagated() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("exploding.prop", "anything")).withConverter(Bar.class, 0, (Converter<Bar>) value -> {
//             throw new RuntimeException("boom");
//         }).build();
//         assertThrows(RuntimeException.class, () -> config.getOptionalValue("exploding.prop", Bar.class));
//     }

//     @Test
//     void arrayTargetClassThrowsIAE() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("array.prop", "a,b,c")).build();
//         assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue("array.prop", String[].class));
//     }

//     @Test
//     void nullRawValueFromConfigSourceLeadsToNPE() {
//         // ConfigSource that returns null for the key
//         var nullSource = new KeyValuesConfigSource("nullSource", Collections.singletonMap("null.value.prop", null), 100);
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(nullSource).build();
//         assertThrows(NullPointerException.class, () -> config.getOptionalValue("null.value.prop", String.class));
//     }

    /* ---------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private <T> Converter<T> findConverter(Class<T> type) {
        // 1. custom converters registered via the builder
        Converter<T> conv = (Converter<T>) converters.get(type);
        if (conv != null) {
            return conv;
        }
        // 2. built‑in converters from Converters (the class already exists in the module)
        Optional<Converter<T>> builtIn = Converters.findConverter(type);
        if (builtIn.isPresent()) {
            return builtIn.get();
        }
        // 3. No converter → IllegalArgumentException as required by the spec
        throw new IllegalArgumentException("SRCFG00013: No Converter registered for type " + type.getName());
    }
}