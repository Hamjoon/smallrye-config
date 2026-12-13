package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.function.Function;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import io.smallrye.config.ConfigMapping.NamingStrategy;

@ExtendWith(MockitoExtension.class)
class ConfigMappingContext_applyNamingStrategy_Test {

    /**
     * Mocked configuration used only to satisfy the constructor – its behaviour is not exercised here.
     */
    @Mock
    SmallRyeConfig mockConfig;

    /**
     * Mocked mapping builder – the constructor only stores a reference, no interaction is required for these tests.
     */
    @Mock
    SmallRyeConfigBuilder.MappingBuilder mockMappingBuilder;

    /**
     * Instance under test.
     */
    ConfigMappingContext context;

    @BeforeEach
    void setupBeforeEach() {
        context = new ConfigMappingContext(mockConfig, mockMappingBuilder);
    }

    @AfterEach
    void teardownAfterEach() {
        context = null;
    }

    /**
     * Provides the test matrix derived from the JSON cases.
     *
     * @return a stream of arguments: (input naming strategy, expected strategy after call, description)
     */
    private static Stream<Arguments> namingStrategyProvider() {
        return Stream.of(// null – the default KEBAB_CASE should stay unchanged
        Arguments.of(null, ConfigMapping.NamingStrategy.KEBAB_CASE, "null input should leave default KEBAB_CASE unchanged"), // explicit non‑null strategies
        Arguments.of(ConfigMapping.NamingStrategy.SNAKE_CASE, ConfigMapping.NamingStrategy.SNAKE_CASE, "non‑null SNAKE_CASE should replace the current strategy"), Arguments.of(ConfigMapping.NamingStrategy.KEBAB_CASE, ConfigMapping.NamingStrategy.KEBAB_CASE, "supplying KEBAB_CASE again should still result in KEBAB_CASE"));
    }

    /**
     * Helper that uses reflection to read the private {@code namingStrategy} field from the context.
     *
     * @param ctx the {@link ConfigMappingContext} instance
     * @return the current {@link ConfigMapping.NamingStrategy}
     * @throws Exception if reflection fails (should not happen in the test environment)
     */
    private static NamingStrategy getNamingStrategyViaReflection(ConfigMappingContext ctx) throws Exception {
        Field field = ConfigMappingContext.class.getDeclaredField("namingStrategy");
        field.setAccessible(true);
        return (NamingStrategy) field.get(ctx);
    }

    /**
     * The default naming strategy of {@link ConfigMappingContext} is {@code NamingStrategy.KEBAB_CASE}.
     * For a kebab‑case strategy the input {@code "myProperty"} should be transformed to {@code "my-property"}.
     */
    @Test
    void applyNamingStrategy_withNonNullStrategy_changesStrategy() {
        // default behaviour – KEBAB_CASE
        Function<String, String> defaultFn = context.propertyName();
        assertEquals("my-property", defaultFn.apply("myProperty"), "Default naming strategy should convert camelCase to kebab‑case");
        // apply a different built‑in strategy (SNAKE_CASE)
        context.applyNamingStrategy(ConfigMapping.NamingStrategy.SNAKE_CASE);
        Function<String, String> snakeFn = context.propertyName();
        assertEquals("my_property", snakeFn.apply("myProperty"), "After applying SNAKE_CASE the propertyName() should convert to snake_case");
    }

    /**
     * Supplying {@code null} must leave the existing naming strategy untouched.
     */
    @Test
    void applyNamingStrategy_withNullDoesNotOverrideExistingStrategy() {
        // set a known non‑default strategy first
        context.applyNamingStrategy(ConfigMapping.NamingStrategy.SNAKE_CASE);
        Function<String, String> afterFirst = context.propertyName();
        assertEquals("sample_value", afterFirst.apply("sampleValue"), "Strategy should be SNAKE_CASE after the first call");
        // invoke with null – the strategy must stay the same
        context.applyNamingStrategy(null);
        Function<String, String> afterNull = context.propertyName();
        assertEquals("sample_value", afterNull.apply("sampleValue"), "Calling applyNamingStrategy(null) must not change the existing strategy");
    }

    /**
     * Parameterized test that verifies {@link ConfigMappingContext#applyNamingStrategy(ConfigMapping.NamingStrategy)}
     * correctly updates (or preserves) the internal {@code namingStrategy} field.
     *
     * @param inputStrategy   the strategy passed to {@code applyNamingStrategy} (may be {@code null})
     * @param expectedStrategy the strategy we expect the context to hold after the call
     * @param description     a human‑readable description of the scenario (used as test name)
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("namingStrategyProvider")
    @DisplayName("applyNamingStrategy – behaviour with various inputs")
    void applyNamingStrategy_behaviour(NamingStrategy inputStrategy, NamingStrategy expectedStrategy, String description) throws Exception {
        // 1. Verify the initial state is the default KEBAB_CASE.
        NamingStrategy before = getNamingStrategyViaReflection(context);
        assertEquals(ConfigMapping.NamingStrategy.KEBAB_CASE, before, "Pre‑condition: default strategy must be KEBAB_CASE");
        // 2. Apply the supplied strategy.
        context.applyNamingStrategy(inputStrategy);
        // 3. Retrieve the private field via reflection and compare.
        NamingStrategy after = getNamingStrategyViaReflection(context);
        assertEquals(expectedStrategy, after, "After applyNamingStrategy, the internal strategy should match the expected one");
    }
}