import static org.junit.jupiter.api.Assertions.*;
import java.util.AbstractList;
import java.util.List;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
// SmallRye Config imports
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.Collections;
import java.util.Map;
// SmallRye Config imports
// import io.smallrye.config.ConfigException;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_requireConverter_Test {

    private SmallRyeConfig config;

    /**
     * Empty placeholder class – no converter is registered for it.
     */
    static class UnregisteredType {
    }

    /**
     * A class that does not exist in the classpath – used only as a type token.
     */
    static class NonExistentType {
    }

    /**
     * Simple custom type used in a dedicated test.
     */
    static class CustomType {

        final String value;

        CustomType(String value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomType))
                return false;
            return value.equals(((CustomType) o).value);
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build a config instance with the default builder – it registers the built‑in converters
        config = new SmallRyeConfigBuilder().build();
    }

    private static Stream<Arguments> provideSuccessfulTypes() {
        return Stream.of(Arguments.of(String.class), Arguments.of(Integer.class), Arguments.of(Number.class), Arguments.of(List.class));
    }

    private static Stream<Arguments> provideMissingConverterTypes() {
        // Primitive type – not registered
        // Boolean is deliberately omitted from the default set in this test context
        // Completely unknown class
        // Abstract class – no concrete converter
        return Stream.of(Arguments.of(int.class), Arguments.of(Boolean.class), Arguments.of(NonExistentType.class), Arguments.of(AbstractList.class));
    }

    /**
     * Verify that a known type (Integer) returns a non‑null converter.
     */
    @Test
    void requireConverterReturnsRegisteredConverter() {
        // Act
        @SuppressWarnings("unchecked")
        Converter<Object> converter = (Converter<Object>) config.requireConverter(type);
        // Assert – the converter must be non‑null
        assertNotNull(converter, "Converter for " + type.getName() + " should be registered");
        // Simple behaviour check for a few well‑known types
        if (type == Integer.class) {
            assertEquals(42, converter.convert("42"));
        } else if (type == String.class) {
            assertEquals("hello", converter.convert("hello"));
        } else if (type == Number.class) {
            Object result = converter.convert("123");
            assertTrue(result instanceof Number, "Result should be a Number");
            assertEquals(123, ((Number) result).intValue());
        } else if (type == List.class) {
            // The default List converter splits by commas and returns List<String>
            @SuppressWarnings("unchecked")
            List<String> list = (List<String>) converter.convert("a,b,c");
            assertEquals(List.of("a", "b", "c"), list);
        }
    }

    /**
     * Verify that calling {@code requireConverter} for a type without a registered converter
     * throws the expected exception.
     */
    @Test
    void requireConverterThrowsWhenNoConverterRegistered() {
        assertThrows(RuntimeException.class, () -> config.requireConverter(UnregisteredType.class), "Expected an exception because no converter is registered for UnregisteredType");
    }

    /* -----------------------------------------------------------
     Null argument handling
    -----------------------------------------------------------
     */
    @Test
    void requireConverterThrowsOnNullArgument() {
        assertThrows(NullPointerException.class, () -> config.requireConverter(null), "Passing null should result in NullPointerException");
    }

    /* -----------------------------------------------------------
     Custom user‑registered converter
    -----------------------------------------------------------
     */
    @Test
    void requireConverterReturnsCustomRegisteredConverter() {
        Converter<CustomType> customConverter = source -> new CustomType(source);
        SmallRyeConfig customConfig = new SmallRyeConfigBuilder().addConverter(CustomType.class, customConverter, Collections.emptyMap()).build();
        // Retrieve the converter via requireConverter
        Converter<CustomType> retrieved = customConfig.requireConverter(CustomType.class);
        assertNotNull(retrieved, "Custom converter should be registered and returned");
        assertSame(customConverter, retrieved, "The returned converter should be the same instance that was registered");
        // Verify conversion behaviour
        CustomType result = retrieved.convert("test");
        assertEquals(new CustomType("test"), result);
    }

    /* -----------------------------------------------------------
     Repeated invocation returns the same instance
    -----------------------------------------------------------
     */
    @Test
    void requireConverterRepeatedInvocationReturnsSameInstance() {
        Converter<String> first = config.requireConverter(String.class);
        Converter<String> second = config.requireConverter(String.class);
        assertSame(first, second, "Subsequent calls for the same type should return the identical Converter instance");
    }

    /* -----------------------------------------------------------
     Additional explicit tests for Boolean (expected missing)
    -----------------------------------------------------------
     */
    @Test
    void requireConverterThrowsForBooleanWhenNotRegistered() {
        assertThrows(ConfigException.class, () -> config.requireConverter(Boolean.class), "Boolean converter is not registered by default and should cause ConfigException");
    }
}