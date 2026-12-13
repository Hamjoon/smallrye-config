package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.function.Function;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ConfigMappingContext_propertyName_Test {

    @Mock
    SmallRyeConfig mockConfig;

    @Mock
    SmallRyeConfigBuilder.MappingBuilder mockMappingBuilder;

    ConfigMappingContext context;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor only stores the provided arguments and performs some internal
        // initialisation. Using mocks is sufficient for exercising the `propertyName`
        // method.
        context = new ConfigMappingContext(mockConfig, mockMappingBuilder);
        // The real constructor only needs the two collaborators; mocks are sufficient.
        context = new ConfigMappingContext(mockConfig, mockMappingBuilder);
    }

    /**
     * Sets the private {@code namingStrategy} field via reflection.
     */
    private static void setNamingStrategy(ConfigMappingContext ctx, ConfigMapping.NamingStrategy strategy) throws Exception {
        Field f = ConfigMappingContext.class.getDeclaredField("namingStrategy");
        f.setAccessible(true);
        f.set(ctx, strategy);
    }

    /**
     * Sets the private {@code namingStrategy} field to an arbitrary {@link Function}
     * (used for the custom UPPERCASE mock). The field type is {@code NamingStrategy},
     * but we can assign a mock that implements the same functional interface.
     */
    private static void setNamingStrategyFunction(ConfigMappingContext ctx, Function<String, String> fn) throws Exception {
        Field f = ConfigMappingContext.class.getDeclaredField("namingStrategy");
        f.setAccessible(true);
        f.set(ctx, fn);
    }

    /**
     * Sets the private {@code namingStrategy} field to {@code null}.
     */
    private static void setNamingStrategyNull(ConfigMappingContext ctx) throws Exception {
        Field f = ConfigMappingContext.class.getDeclaredField("namingStrategy");
        f.setAccessible(true);
        f.set(ctx, null);
    }

    private static Stream<Arguments> beanEnabledKebabCaseProvider() {
        return Stream.of(Arguments.of("getMyProperty", "my-property"), Arguments.of("isEnabled", "enabled"), Arguments.of("myProperty", "my-property"), Arguments.of("get", "get"), Arguments.of("is", "is"));
    }

    private static Stream<Arguments> beanEnabledSnakeCaseProvider() {
        return Stream.of(Arguments.of("getMyProperty", "my_property"), Arguments.of("isEnabled", "enabled"), Arguments.of("myProperty", "my_property"));
    }

    private static Stream<Arguments> beanDisabledSnakeCaseProvider() {
        return Stream.of(Arguments.of("myProperty", "my_property"), Arguments.of("getMyProperty", "get_my_property"));
    }

    private static Stream<Arguments> beanEnabledUppercaseProvider() {
        return Stream.of(Arguments.of("getMyProperty", "MY_PROPERTY"), Arguments.of("isEnabled", "ENABLED"));
    }

    @Test
    void propertyName_withoutBeanStyleGetters_usesNamingStrategyDirectly() {
        // beanStyleGetters defaults to false; namingStrategy defaults to KEBAB_CASE.
        Function<String, String> fn = context.propertyName();
        assertEquals("my-property", fn.apply("myProperty"), "Kebab‑case conversion must be applied when beanStyleGetters is false");
        assertEquals("simple", fn.apply("simple"), "Already kebab‑cased identifiers must stay unchanged");
        assertEquals("get", fn.apply("get"), "\"get\" is too short for bean‑style conversion and must be left as‑is");
    }

    @Test
    void propertyName_withBeanStyleGetters_appliesBeanStyleThenNamingStrategy() {
        // Enable bean‑style getter handling
        context.applyBeanStyleGetters(true);
        Function<String, String> fn = context.propertyName();
        // The BEAN_STYLE_GETTERS part should strip the "get"/"is" prefix and lower‑case the first
        // character of the remaining name. The resulting string is then processed by KEBAB_CASE.
        String input = "getMyPropertyName";
        // stripped "get" and lower‑cased 'M'
        String afterBeanStyle = "myPropertyName";
        // kebab‑case conversion
        String expected = "my-property-name";
        assertEquals(expected, fn.apply(input), "When beanStyleGetters is true the function should first apply bean‑style conversion then the naming strategy");
        // Also verify handling of an "is" getter
        String isInput = "isEnabled";
        // bean style yields "enabled", kebab‑case leaves it unchanged
        String isExpected = "enabled";
        assertEquals(isExpected, fn.apply(isInput), "Bean‑style handling should also work for 'is' getters");
    }

    @ParameterizedTest(name = "[{index}] key=''{0}'' → expected=''{1}''")
    @MethodSource("beanEnabledKebabCaseProvider")
    void propertyName_beanEnabled_KebabCase(String propertyKey, String expected) {
        // enable bean‑style handling
        context.applyBeanStyleGetters(true);
        // namingStrategy is already KEBAB_CASE by default
        Function<String, String> fn = context.propertyName();
        assertEquals(expected, fn.apply(propertyKey));
    }

    @ParameterizedTest(name = "[{index}] key=''{0}'' → expected=''{1}''")
    @MethodSource("beanEnabledSnakeCaseProvider")
    void propertyName_beanEnabled_SnakeCase(String propertyKey, String expected) throws Exception {
        context.applyBeanStyleGetters(true);
        context.applyNamingStrategy(ConfigMapping.NamingStrategy.SNAKE_CASE);
        Function<String, String> fn = context.propertyName();
        assertEquals(expected, fn.apply(propertyKey));
    }

    @ParameterizedTest(name = "[{index}] key=''{0}'' → expected=''{1}''")
    @MethodSource("beanDisabledSnakeCaseProvider")
    void propertyName_beanDisabled_SnakeCase(String propertyKey, String expected) throws Exception {
        context.applyBeanStyleGetters(false);
        context.applyNamingStrategy(ConfigMapping.NamingStrategy.SNAKE_CASE);
        Function<String, String> fn = context.propertyName();
        assertEquals(expected, fn.apply(propertyKey));
    }

    @ParameterizedTest(name = "[{index}] key=''{0}'' → expected=''{1}''")
    @MethodSource("beanEnabledUppercaseProvider")
    void propertyName_beanEnabled_CustomUppercase(String propertyKey, String expected) throws Exception {
        // Enable bean‑style getters
        context.applyBeanStyleGetters(true);
        // Create a mock NamingStrategy that simply upper‑cases the input.
        @SuppressWarnings("unchecked")
        ConfigMapping.NamingStrategy uppercaseStrategy = (ConfigMapping.NamingStrategy) org.mockito.Mockito.mock(ConfigMapping.NamingStrategy.class);
        org.mockito.Mockito.when(uppercaseStrategy.apply(org.mockito.ArgumentMatchers.anyString())).thenAnswer(invocation -> ((String) invocation.getArgument(0)).toUpperCase());
        // Inject the mock via reflection (the public API only accepts the enum values).
        setNamingStrategyFunction(context, uppercaseStrategy);
        Function<String, String> fn = context.propertyName();
        assertEquals(expected, fn.apply(propertyKey));
    }

    @Test
    void propertyName_nullNamingStrategy_beanStyleDisabled_returnsNullFunction() throws Exception {
        context.applyBeanStyleGetters(false);
        setNamingStrategyNull(context);
        // The method should simply return the (null) namingStrategy.
        assertNull(context.propertyName(), "When beanStyleGetters is false and namingStrategy is null, propertyName() must return null");
    }

    @Test
    void propertyName_nullNamingStrategy_beanStyleEnabled_throwsNPE() throws Exception {
        context.applyBeanStyleGetters(true);
        setNamingStrategyNull(context);
        // Accessing the function triggers composition and must throw NPE.
        assertThrows(NullPointerException.class, () -> context.propertyName(), "Composing BEAN_STYLE_GETTERS with a null namingStrategy must throw NullPointerException");
    }

    @Test
    void applyNamingStrategy_changesStrategy() {
        // Verify that the public method really changes the internal strategy.
        context.applyNamingStrategy(ConfigMapping.NamingStrategy.SNAKE_CASE);
        Function<String, String> fn = context.propertyName();
        assertEquals("my_property", fn.apply("myProperty"));
    }
}
