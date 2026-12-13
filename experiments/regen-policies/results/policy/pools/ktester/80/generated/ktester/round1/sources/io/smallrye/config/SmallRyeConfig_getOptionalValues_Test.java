package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Set;
// <-- added import
// import org.eclipse.microprofile.config.spi.ConfigException;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getOptionalValues_Test {

    /**
     * Simple placeholder type with no registered converter.
     */
    private static final class UnknownType {
        // empty – just a placeholder type with no converter
    }

    private static Stream<Arguments> provideSuccessfulRetrievalCases() {
        return Stream.of(// app.ports -> [8080, 8443]
        Arguments.of("Integer list – normal comma‑separated values", "app.ports", Integer.class, "8080,8443", Optional.of(Arrays.asList(8080, 8443))), // feature.enabled -> [true]
        Arguments.of("Boolean list – single value", "feature.enabled", Boolean.class, "true", Optional.of(Collections.singletonList(true))), // app.spaces -> [10,20,30] (whitespace around commas)
        Arguments.of("Integer list – whitespace handling", "app.spaces", Integer.class, " 10 , 20 ,30 ", Optional.of(Arrays.asList(10, 20, 30))), // csv.quotes -> ["a,b","c"] (quoted token containing a comma)
        Arguments.of("String list – quoted values containing commas", "csv.quotes", String.class, "\"a,b\",c", Optional.of(Arrays.asList("a,b", "c"))));
    }

    /**
     * Helper that creates a minimal {@link ConfigSource} containing a single
     * property. This replaces the missing static {@code config(...)} method that
     * the original test expected.
     */
    private static ConfigSource config(String key, String value) {
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap(key, value);
            }

            @Override
            public String getValue(String propertyName) {
                return key.equals(propertyName) ? value : null;
            }

            @Override
            public String getName() {
                return "test-source-" + key;
            }

            @Override
            public int getOrdinal() {
                // any ordinal > 0 will make the source visible to SmallRyeConfig
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.singleton(key);
            }
        };
    }

    @Test
    void getOptionalValues_whenPropertyPresent_returnsListWrappedInOptional() {
        // given – a configuration source that defines a comma‑separated list
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list", "1,2,3,4")).build();
        // when – the optional‑values API is invoked
        Optional<List<Integer>> result = config.getOptionalValues("my.list", Integer.class);
        // then – the optional is present and contains the correctly converted list
        assertTrue(result.isPresent(), "Optional should be present for an existing property");
        List<Integer> expected = Arrays.asList(1, 2, 3, 4);
        assertEquals(expected, result.get(), "Converted list does not match expected values");
    }

    @Test
    void getOptionalValues_whenPropertyAbsent_returnsEmptyOptional() {
        // given – a configuration without the queried property
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // when – the optional‑values API is invoked for a missing key
        Optional<List<Integer>> result = config.getOptionalValues("non.existent", Integer.class);
        // then – the optional is empty
        assertFalse(result.isPresent(), "Optional should be empty when the property is not defined");
    }

    @Test
    void getOptionalValues_whenPropertyHasEmptyValue_returnsEmptyOptional() {
        // given – a property that is defined but has an empty string as its value
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("empty.list", "")).build();
        // when – the optional‑values API is invoked
        Optional<List<Integer>> result = config.getOptionalValues("empty.list", Integer.class);
        // then – the optional is empty (no values could be parsed)
        assertFalse(result.isPresent(), "Optional should be empty for a property with an empty value");
    }

    @Test
    void getOptionalValues_whenConverterFails_throwsException() {
        // given – a property whose value cannot be converted to the requested type
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("bad.list", "a,b,c")).build();
        // when / then – invoking the method should propagate the conversion exception
        assertThrows(RuntimeException.class, () -> config.getOptionalValues("bad.list", Integer.class), "A conversion failure must result in a RuntimeException (ConfigException wrapped)");
    }

    /**
     * Successful retrieval scenarios – integer list, boolean list, whitespace handling,
     * and quoted CSV values.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideSuccessfulRetrievalCases")
    void getOptionalValues_successfulRetrieval(String description, String propertyName, Class<?> propertyType, String propertyValue, Optional<?> expectedOptional) {
        // given
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config(propertyName, propertyValue)).build();
        // when
        Optional<?> result = config.getOptionalValues(propertyName, propertyType);
        // then
        assertEquals(expectedOptional, result, description);
    }

    /**
     * Property absent – should return {@code Optional.empty()}.
     */
    @Test
    void getOptionalValues_propertyAbsent_returnsEmptyOptional() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Optional<List<String>> result = config.getOptionalValues("non.existing.property", String.class);
        assertEquals(Optional.empty(), result, "Missing property must yield Optional.empty()");
    }

    /**
     * Empty property value – should return {@code Optional.empty()}.
     */
    @Test
    void getOptionalValues_emptyPropertyValue_returnsEmptyOptional() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("empty.list", "")).build();
        Optional<List<Integer>> result = config.getOptionalValues("empty.list", Integer.class);
        assertEquals(Optional.empty(), result, "Empty property value must yield Optional.empty()");
    }

    /**
     * Conversion failure – the underlying implementation throws {@link ConfigException},
     * which is a subclass of {@link RuntimeException}. The test verifies that the exception
     * propagates.
     */
    @Test
    void getOptionalValues_conversionFailure_propagatesConfigException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("invalid.numbers", "10,abc,30")).build();
        assertThrows(ConfigException.class, () -> config.getOptionalValues("invalid.numbers", Integer.class), "A token that cannot be converted must cause ConfigException");
    }

    /**
     * Null property name – the contract states that a {@code NullPointerException}
     * must be thrown before any processing.
     */
    @Test
    void getOptionalValues_nullPropertyName_throwsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(NullPointerException.class, () -> config.getOptionalValues(null, String.class), "Passing a null property name must throw NullPointerException");
    }

    /**
     * Null property type – the contract states that a {@code NullPointerException}
     * must be thrown before any processing.
     */
    @Test
    void getOptionalValues_nullPropertyType_throwsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.ports", "8080")).build();
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("app.ports", null), "Passing a null property type must throw NullPointerException");
    }

    /**
     * Unsupported target type – the requested element type has no registered converter.
     * The method must fail with {@link ConfigException}.
     */
    @Test
    void getOptionalValues_unsupportedTargetType_throwsConfigException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.list", "x,y")).build();
        assertThrows(ConfigException.class, () -> config.getOptionalValues("some.list", UnknownType.class), "Requesting a type without a converter must throw ConfigException");
    }
}