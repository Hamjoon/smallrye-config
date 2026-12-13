package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Optional;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.util.Collections;
import java.util.Map;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
// import org.eclipse.microprofile.config.ConfigException;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getOptionalValue_2_Test {

    /**
     * The configuration instance used in the tests.
     */
    private SmallRyeConfig config;

    /**
     * A mock converter that will be supplied to {@code getOptionalValue}.
     */
    @Mock
    Converter<Integer> integerConverter;

    /**
     * Simple String → Integer converter.
     */
    static class StringToIntegerConverter implements Converter<Integer> {

        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    /**
     * Simple String → Boolean converter.
     */
    static class StringToBooleanConverter implements Converter<Boolean> {

        @Override
        public Boolean convert(String value) {
            return Boolean.parseBoolean(value);
        }
    }

    /**
     * String → {@link AppMode} enum converter.
     */
//     static class StringToAppModeEnumConverter implements Converter<AppMode> {

//         @Override
//         public AppMode convert(String value) {
//             return AppMode.valueOf(value);
//         }
    }

    /**
     * Converter that deliberately returns {@code null}.
     */
    static class ConverterReturningNull implements Converter<Object> {

        @Override
        public Object convert(String value) {
            return null;
        }
    }

    /**
     * Converter that throws a {@link RuntimeException}.
     */
    static class ExceptionThrowingConverter implements Converter<Object> {

        @Override
        public Object convert(String value) {
            throw new RuntimeException("forced exception");
        }
    }

    /**
     * Converter that throws a checked exception wrapped in a {@link RuntimeException}.
     */
    static class CheckedExceptionThrowingConverter implements Converter<Object> {

        @Override
        public Object convert(String value) {
            try {
                throw new IOException("checked");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * Identity converter for String values (including empty strings).
     */
    static class IdentityStringConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Trims a string and returns {@code null} when the result is empty.
     */
    static class TrimToNullStringConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            String trimmed = value.trim();
            return trimmed.isEmpty() ? null : trimmed;
        }
    }

    /**
     * Returns a {@link Long} (subclass of {@link Number}) to test subtype handling.
     */
    static class StringToNumberConverterReturningLong implements Converter<Number> {

        @Override
        public Number convert(String value) {
            return Long.valueOf(value);
        }
    }

    /**
     * Simple POJO used by the JSON‑to‑Credentials test.
     */
    static class Credentials {

        final String user;

        final String password;

        Credentials(String user, String password) {
            this.user = user;
            this.password = password;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Credentials))
                return false;
            Credentials that = (Credentials) o;
            return user.equals(that.user) && password.equals(that.password);
        }

        @Override
        public int hashCode() {
            return 31 * user.hashCode() + password.hashCode();
        }

        @Override
        public String toString() {
            return "Credentials{user='" + user + "', password='" + password + "'}";
        }
    }

    /**
     * Converter that parses a tiny JSON object into {@link Credentials}.
     */
    static class JsonToCredentialsConverter implements Converter<Credentials> {

        @Override
        public Credentials convert(String value) {
            // Very naive parsing – sufficient for the test data.
            String trimmed = value.trim().replace("{", "").replace("}", "").replace("\"", "");
            String[] parts = trimmed.split(",");
            String user = null, password = null;
            for (String part : parts) {
                String[] kv = part.split(":");
                if (kv[0].trim().equals("user")) {
                    user = kv[1].trim();
                } else if (kv[0].trim().equals("password")) {
                    password = kv[1].trim();
                }
            }
            return new Credentials(user, password);
        }
    }

    /**
     * ConfigSource that returns {@code null} for a given key.
     */
    static class NullValueConfigSource implements ConfigSource {

        private final String key;

        NullValueConfigSource(String key) {
            this.key = key;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            return key.equals(propertyName) ? null : null;
        }

        @Override
        public String getName() {
            return "NullValueConfigSource";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }
    }

    /**
     * ConfigSource that returns an {@link Integer} raw value (to provoke a {@link ClassCastException}).
     */
    static class IntegerRawValueConfigSource implements ConfigSource {

        private final String key;

        private final Integer raw;

        IntegerRawValueConfigSource(String key, Integer raw) {
            this.key = key;
            this.raw = raw;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            // Returning a non‑String value; SmallRyeConfig will attempt to treat it as a String.
            return key.equals(propertyName) ? (String) (Object) raw : null;
        }

        @Override
        public String getName() {
            return "IntegerRawValueConfigSource";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }
    }

    /**
     * ConfigSource that throws a {@link ConfigException} when the value is requested.
     */
    static class ExceptionThrowingConfigSource implements ConfigSource {

        private final String key;

        ExceptionThrowingConfigSource(String key) {
            this.key = key;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            if (key.equals(propertyName)) {
                throw new ConfigException("forced config exception");
            }
            return null;
        }

        @Override
        public String getName() {
            return "ExceptionThrowingConfigSource";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build a configuration containing a single property "my.prop" = "42".
        config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("my.prop", "42")).build();
        // Reset the mock before each test to avoid cross‑test interference.
        reset(integerConverter);
    }

    @Test
    void getOptionalValue_propertyPresent_converterInvoked() {
        // Arrange: the mock converter should return the integer 42 when it receives the string "42".
        when(integerConverter.convert("42")).thenReturn(42);
        // Act: ask the config for the optional value using the mock converter.
        Optional<Integer> result = config.getOptionalValue("my.prop", integerConverter);
        // Assert: the optional is present and contains the converted value.
        assertTrue(result.isPresent(), "Optional should be present for an existing property");
        assertEquals(42, result.get());
        // Verify that the converter was called exactly once with the raw string value.
        verify(integerConverter, times(1)).convert("42");
        verifyNoMoreInteractions(integerConverter);
    }

    @Test
    void getOptionalValue_propertyMissing_returnsEmptyAndDoesNotInvokeConverter() {
        // Act: request a property that does not exist.
        Optional<Integer> result = config.getOptionalValue("missing.prop", integerConverter);
        // Assert: the result must be empty.
        assertFalse(result.isPresent(), "Optional should be empty when the property is missing");
        // The converter must not have been called at all.
        verifyNoInteractions(integerConverter);
    }

    @Test
    void propertyPresent_successfulConversion() {
        // app.timeout = "30"
        config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("app.timeout", "30")).build();
        Optional<Integer> result = config.getOptionalValue("app.timeout", new StringToIntegerConverter());
        assertEquals(Optional.of(30), result);
    }

    @Test
    void propertyAbsent_returnsEmptyOptional() {
        // No source contains the key.
        config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.empty()).build();
        Optional<Boolean> result = config.getOptionalValue("non.existent.property", new StringToBooleanConverter());
        assertTrue(result.isEmpty());
    }

    @Test
    void converterReturnsNull_resultsInEmptyOptional() {
        config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("app.nullable", "any")).build();
        Optional<Object> result = config.getOptionalValue("app.nullable", new ConverterReturningNull());
        assertTrue(result.isEmpty());
    }

    @Test
    void converterThrowsRuntimeException_isPropagated() {
        config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("app.badvalue", "bad")).build();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> config.getOptionalValue("app.badvalue", new ExceptionThrowingConverter()));
        assertEquals("forced exception", ex.getMessage());
    }

    @Test
    void nullConverter_throwsIllegalArgumentException() {
        config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("app.timeout", "10")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue("app.timeout", null));
    }

    @Test
    void emptyStringPropertyName_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue("", new StringToIntegerConverter()));
    }

    @Test
    void booleanConversion_successful() {
        config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("feature.enabled", "true")).build();
        Optional<Boolean> result = config.getOptionalValue("feature.enabled", new StringToBooleanConverter());
        assertEquals(Optional.of(Boolean.TRUE), result);
    }

    @Test
    void enumConversion_successful() {
        config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("app.mode", "PRODUCTION")).build();
        Optional<AppMode> result = config.getOptionalValue("app.mode", new StringToAppModeEnumConverter());
        assertEquals(Optional.of(AppMode.PRODUCTION), result);
    }

    @Test
    void customObjectConversion_successful() {
        String json = "{\"user\":\"admin\",\"password\":\"secret\"}";
        config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("db.credentials", json)).build();
        Optional<Credentials> result = config.getOptionalValue("db.credentials", new JsonToCredentialsConverter());
        assertEquals(Optional.of(new Credentials("admin", "secret")), result);
    }

    @Test
    void rawValueIsNull_returnsEmptyOptional() {
        config = new SmallRyeConfigBuilder().withSources(new NullValueConfigSource("app.nullvalue")).build();
        Optional<Integer> result = config.getOptionalValue("app.nullvalue", new StringToIntegerConverter());
        assertTrue(result.isEmpty());
    }

    @Test
    void emptyStringRawValue_converterReturnsEmptyString() {
        config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("app.emptystring", "")).build();
        Optional<String> result = config.getOptionalValue("app.emptystring", new IdentityStringConverter());
        assertEquals(Optional.of(""), result);
    }

    @Test
    void emptyStringRawValue_converterTrimsToNull_resultsInEmptyOptional() {
        config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("app.blankvalue", "   ")).build();
        Optional<String> result = config.getOptionalValue("app.blankvalue", new TrimToNullStringConverter());
        assertTrue(result.isEmpty());
    }

    @Test
    void propertyNameWithLeadingTrailingWhitespace_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue("  app.timeout  ", new StringToIntegerConverter()));
    }

    @Test
    void propertyNameWithIllegalCharacters_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue("app.timeout!", new StringToIntegerConverter()));
    }

    @Test
    void converterThrowsCheckedException_propagatedAsRuntimeException() {
        config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("app.checkedexception", "value")).build();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> config.getOptionalValue("app.checkedexception", new CheckedExceptionThrowingConverter()));
        assertTrue(ex.getCause() instanceof IOException);
    }

    @Test
    void converterReturnsSubclassInstance_optionalHoldsSubclass() {
        config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("app.subtype", "123")).build();
        Optional<Number> result = config.getOptionalValue("app.subtype", new StringToNumberConverterReturningLong());
        assertTrue(result.isPresent());
        assertEquals(Long.valueOf(123L), result.get());
        assertTrue(result.get() instanceof Long);
    }

    @Test
    void nullPropertyName_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue(null, new StringToIntegerConverter()));
    }

    @Test
    void whitespaceOnlyPropertyName_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue("   ", new StringToBooleanConverter()));
    }

    @Test
    void rawValueTypeMismatch_throwsClassCastException() {
        // The ConfigSource pretends to return an Integer raw value.
        config = new SmallRyeConfigBuilder().withSources(new IntegerRawValueConfigSource("app.rawInt", 123)).build();
        // The converter expects a String and will cause a ClassCastException when the
        // framework tries to cast the raw Integer to String before invoking the converter.
        assertThrows(ClassCastException.class, () -> config.getOptionalValue("app.rawInt", new StringToIntegerConverter()));
    }

    @Test
    void configSourceThrowsConfigException_isPropagated() {
        config = new SmallRyeConfigBuilder().withSources(new ExceptionThrowingConfigSource("app.unavailable")).build();
        ConfigException ex = assertThrows(ConfigException.class, () -> config.getOptionalValue("app.unavailable", new StringToIntegerConverter()));
        assertEquals("forced config exception", ex.getMessage());
    }
}