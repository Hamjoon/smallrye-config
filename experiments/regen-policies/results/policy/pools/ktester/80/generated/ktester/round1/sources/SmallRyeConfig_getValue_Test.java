import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.ConfigValue;
import org.eclipse.microprofile.config.spi.Converter;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
// SmallRye Config imports
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.Set;

class SmallRyeConfig_getValue_Test {

    private SmallRyeConfig config;

    /* -------------------------------------------------------------
       Helper ConfigSource implementation used in a few tests
    ------------------------------------------------------------- */
    private static class SimpleMapConfigSource implements ConfigSource {

        private final Map<String, String> map;

        private final int ordinal;

        SimpleMapConfigSource(Map<String, String> map, int ordinal) {
            this.map = new HashMap<>(map);
            this.ordinal = ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(map);
        }

        @Override
        public String getValue(String propertyName) {
            return map.get(propertyName);
        }

        @Override
        public String getName() {
            return "SimpleMapConfigSource[ordinal=" + ordinal + "]";
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        // New method required by ConfigSource
        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(map.keySet());
        }
    }

    /**
     * Simple converter that pretends to resolve a secret
     */
    static class SecretString implements Converter<String> {

        @Override
        public String convert(String value) {
            // value will be the masked representation, we return the resolved secret
            return "superSecretValue";
        }
    }

    /**
     * Target type for a faulty converter
     */
    static class FaultyTarget {
    }

    /**
     * Converter that always throws a runtime exception
     */
    static class FaultyConverter implements Converter<FaultyTarget> {

        @Override
        public FaultyTarget convert(String value) {
            throw new RuntimeException("boom");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // a minimal config – each test will replace it with a more specific one when needed
        config = new SmallRyeConfigBuilder().withSources(configSource("placeholder", "value")).build();
    }

    @AfterEach
    void teardownAfterEach() {
        config = null;
    }

    static Stream<Arguments> successfulRetrievalProvider() {
        return Stream.of(Arguments.of("app.timeout", Integer.class, 30), Arguments.of("app.enabled", Boolean.class, true), Arguments.of("app.name", String.class, "MyApp"));
    }

    static Stream<Arguments> propertyNotPresentProvider() {
        return Stream.of(Arguments.of("non.existent.property", String.class, NoSuchElementException.class), Arguments.of("empty.property", Integer.class, NoSuchElementException.class));
    }

    static Stream<Arguments> unsupportedConverterProvider() {
        return Stream.of(Arguments.of("app.timeout", java.time.LocalDate.class), Arguments.of("app.timeout", void.class));
    }

    static Stream<Arguments> conversionFailureProvider() {
        return Stream.of(Arguments.of("app.timeout", Integer.class, "notAnInt"), Arguments.of("app.boolean", Boolean.class, "maybe"));
    }

    static Stream<Arguments> invalidPropertyNameProvider() {
        return Stream.of(Arguments.of(""), Arguments.of("invalid name"));
    }

    static Stream<Arguments> unsupportedPrimitiveProvider() {
        return Stream.of(Arguments.of("app.timeout", int.class), Arguments.of("app.enabled", boolean.class));
    }

    /**
     * tiny helper to create a one‑entry {@link ConfigSource}
     */
    private static ConfigSource configSource(String name, String value) {
        return new SimpleMapConfigSource(Map.of(name, value), 0);
    }

    @Test
    void getValueString() {
        String value = config.getValue("my.string", String.class);
        assertEquals("hello", value);
    }

    @Test
    void getValueInteger() {
        Integer value = config.getValue("my.prop", Integer.class);
        assertEquals(1234, value);
    }

    @Test
    void getValueBoolean() {
        Boolean value = config.getValue("my.bool", Boolean.class);
        assertTrue(value);
    }

    @Test
    void getValueConfigValue() {
        ConfigValue cv = config.getValue("my.prop", ConfigValue.class);
        assertNotNull(cv);
        assertEquals("my.prop", cv.getName());
        assertEquals("1234", cv.getValue());
    }

    @Test
    void getValueMissingPropertyThrows() {
        assertThrows(NoSuchElementException.class, () -> config.getValue("does.not.exist", String.class));
    }

    @Test
    void getValueWithNullValueReturnsNull() {
        // Build a config where the property exists but its value is null
        SmallRyeConfig nullConfig = new SmallRyeConfigBuilder().withSources(configSource("null.prop", null)).build();
        assertNull(nullConfig.getValue("null.prop", String.class));
    }

    /* -------------------------------------------------------------
     Successful value retrieval
    -------------------------------------------------------------
     */
    @ParameterizedTest(name = "{index}: getValue({0}, {1}) = {2}")
    @MethodSource("successfulRetrievalProvider")
    void successfulValueRetrieval(String name, Class<?> targetClass, Object expected) {
        config = new SmallRyeConfigBuilder().withSources(configSource(name, expected.toString())).build();
        Object result = config.getValue(name, targetClass);
        assertEquals(expected, result);
    }

    /* -------------------------------------------------------------
     Property not present
    -------------------------------------------------------------
     */
    @ParameterizedTest(name = "{index}: getValue({0}, {1}) throws {2}")
    @MethodSource("propertyNotPresentProvider")
    void propertyNotPresent(String name, Class<?> targetClass, Class<? extends Throwable> exception) {
        config = new SmallRyeConfigBuilder().withSources(configSource("some.other", "value")).build();
        assertThrows(exception, () -> config.getValue(name, targetClass));
    }

    /* -------------------------------------------------------------
     Converter not found / unsupported type
    -------------------------------------------------------------
     */
    @ParameterizedTest(name = "{index}: getValue({0}, {1}) throws IllegalArgumentException")
    @MethodSource("unsupportedConverterProvider")
    void unsupportedConverter(String name, Class<?> targetClass) {
        config = new SmallRyeConfigBuilder().withSources(configSource(name, "123")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getValue(name, targetClass));
    }

    /* -------------------------------------------------------------
     Invalid arguments (nulls)
    -------------------------------------------------------------
     */
    @Test
    void getValueNullName() {
        assertThrows(NullPointerException.class, () -> config.getValue(null, String.class));
    }

    @Test
    void getValueNullClass() {
        // Cast null to Class<?> to disambiguate the overloaded method
        assertThrows(NullPointerException.class, () -> config.getValue("app.timeout", (Class<?>) null));
    }

    /* -------------------------------------------------------------
     Conversion failure
    -------------------------------------------------------------
     */
    @ParameterizedTest(name = "{index}: getValue({0}, {1}) conversion fails")
    @MethodSource("conversionFailureProvider")
    void conversionFailure(String name, Class<?> targetClass, String rawValue) {
        config = new SmallRyeConfigBuilder().withSources(configSource(name, rawValue)).build();
        assertThrows(IllegalArgumentException.class, () -> config.getValue(name, targetClass));
    }

    /* -------------------------------------------------------------
     Property precedence (higher ordinal wins)
    -------------------------------------------------------------
     */
    @Test
    void propertyPrecedenceHigherOrdinalWins() {
        ConfigSource low = new SimpleMapConfigSource(Map.of("app.timeout", "30"), 100);
        ConfigSource high = new SimpleMapConfigSource(Map.of("app.timeout", "45"), 200);
        config = new SmallRyeConfigBuilder().withSources(low, high).build();
        Integer value = config.getValue("app.timeout", Integer.class);
        assertEquals(45, value);
    }

    /* -------------------------------------------------------------
     Empty string value
    -------------------------------------------------------------
     */
    @Test
    void emptyStringValueIsReturned() {
        config = new SmallRyeConfigBuilder().withSources(configSource("empty.string.property", "")).build();
        String result = config.getValue("empty.string.property", String.class);
        assertEquals("", result);
    }

    /* -------------------------------------------------------------
     Whitespace handling
    -------------------------------------------------------------
     */
    @Test
    void whitespaceIsTrimmedBeforeConversion() {
        config = new SmallRyeConfigBuilder().withSources(configSource("app.enabled", "   true   ")).build();
        Boolean result = config.getValue("app.enabled", Boolean.class);
        assertTrue(result);
    }

    /* -------------------------------------------------------------
     Quoted value handling
    -------------------------------------------------------------
     */
    @Test
    void quotedValueIsUnquotedBeforeConversion() {
        config = new SmallRyeConfigBuilder().withSources(configSource("app.port", "\"8080\"")).build();
        Integer result = config.getValue("app.port", Integer.class);
        assertEquals(8080, result);
    }

    /* -------------------------------------------------------------
     Secret handling
    -------------------------------------------------------------
     */
    @Test
    void secretHandlerResolvesSecretValue() {
        config = new SmallRyeConfigBuilder().withSources(configSource("my.secret", "*****")).withConverters(new Converter<?>[] { new SecretString() }).build();
        String result = config.getValue("my.secret", String.class);
        assertEquals("superSecretValue", result);
    }

    /* -------------------------------------------------------------
     Profile‑specific property
    -------------------------------------------------------------
     */
    @Test
    void profileSpecificPropertyOverridesGenericOne() {
        config = new SmallRyeConfigBuilder().withSources(configSource("smallrye.config.profile", "dev"), configSource("app.timeout%dev%", "10"), configSource("app.timeout", "20")).build();
        Integer result = config.getValue("app.timeout", Integer.class);
        assertEquals(10, result);
    }

    /* -------------------------------------------------------------
     Default values source
    -------------------------------------------------------------
     */
    @Test
    void defaultValuesSourceProvidesFallback() {
        ConfigSource defaults = new SimpleMapConfigSource(Map.of("default.only", "fallback"), 0);
        config = new SmallRyeConfigBuilder().withSources(defaults).build();
        String result = config.getValue("default.only", String.class);
        assertEquals("fallback", result);
    }

    /* -------------------------------------------------------------
     Invalid property name
    -------------------------------------------------------------
     */
    @ParameterizedTest(name = "{index}: getValue(\"{0}\") throws IllegalArgumentException")
    @MethodSource("invalidPropertyNameProvider")
    void invalidPropertyName(String name) {
        config = new SmallRyeConfigBuilder().withSources(configSource("some.prop", "value")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getValue(name, String.class));
    }

    /* -------------------------------------------------------------
     Unsupported primitive type
    -------------------------------------------------------------
     */
    @ParameterizedTest(name = "{index}: getValue({0}, primitive) throws IllegalArgumentException")
    @MethodSource("unsupportedPrimitiveProvider")
    void unsupportedPrimitiveType(String name, Class<?> primitiveClass) {
        config = new SmallRyeConfigBuilder().withSources(configSource(name, "123")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getValue(name, primitiveClass));
    }

    /* -------------------------------------------------------------
     Converter runtime exception propagation
    -------------------------------------------------------------
     */
    @Test
    void converterRuntimeExceptionIsPropagated() {
        config = new SmallRyeConfigBuilder().withSources(configSource("app.custom", "whatever")).withConverters(new Converter<?>[] { new FaultyConverter() }).build();
        assertThrows(RuntimeException.class, () -> config.getValue("app.custom", FaultyTarget.class));
    }
}
