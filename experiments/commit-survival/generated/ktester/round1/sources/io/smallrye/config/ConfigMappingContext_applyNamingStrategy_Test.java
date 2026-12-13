package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ConfigMappingContext_applyNamingStrategy_Test {

    private ConfigMappingContext context;

    @Mock
    SmallRyeConfig // mocked dependency required by the constructor
    mockConfig;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor needs three arguments; we provide a mock config and empty maps.
        Map<String, java.util.List<Class<?>>> roots = new HashMap<>();
        Map<String, Map<String, java.util.Set<String>>> names = new HashMap<>();
        context = new ConfigMappingContext(mockConfig, roots, names);
    }

    private static Stream<Arguments> nonNullReplaceProvider() {
        return Stream.of(// initial set – context starts with null
        Arguments.of(null, ConfigMapping.NamingStrategy.SNAKE_CASE, ConfigMapping.NamingStrategy.SNAKE_CASE, "Initial non‑null strategy should be stored and returned"), // overwrite – context already holds SNAKE_CASE
        Arguments.of(ConfigMapping.NamingStrategy.SNAKE_CASE, ConfigMapping.NamingStrategy.KEBAB_CASE, ConfigMapping.NamingStrategy.KEBAB_CASE, "Providing a different non‑null strategy should overwrite the existing one"));
    }

    private static Stream<Arguments> nullArgumentProvider() {
        return Stream.of(// no prior strategy → defaults to KEBAB_CASE
        Arguments.of(null, ConfigMapping.NamingStrategy.KEBAB_CASE, "Null argument with no prior strategy should default to KEBAB_CASE"), // prior strategy SNAKE_CASE → should stay unchanged
        Arguments.of(ConfigMapping.NamingStrategy.SNAKE_CASE, ConfigMapping.NamingStrategy.SNAKE_CASE, "Null argument with existing strategy should keep the current value"));
    }

    private static Stream<Arguments> sameNonNullProvider() {
        return Stream.of(// already SNAKE_CASE, apply SNAKE_CASE again
        Arguments.of(ConfigMapping.NamingStrategy.SNAKE_CASE, ConfigMapping.NamingStrategy.SNAKE_CASE, ConfigMapping.NamingStrategy.SNAKE_CASE, "Re‑applying the same non‑null strategy should leave the value unchanged"), // after defaulting to KEBAB_CASE, apply KEBAB_CASE again
        Arguments.of(ConfigMapping.NamingStrategy.KEBAB_CASE, ConfigMapping.NamingStrategy.KEBAB_CASE, ConfigMapping.NamingStrategy.KEBAB_CASE, "Re‑applying KEBAB_CASE after it has become the default should keep the value"));
    }

    @Test
    void applyNamingStrategy_givenNonNull_shouldReplaceAndReturnProvidedStrategy() {
        // GIVEN
        ConfigMapping.NamingStrategy provided = ConfigMapping.NamingStrategy.SNAKE_CASE;
        // WHEN
        ConfigMapping.NamingStrategy result = context.applyNamingStrategy(provided);
        // THEN
        assertSame(provided, result, "The returned naming strategy must be the one that was supplied");
    }

    @Test
    void applyNamingStrategy_givenNullAndNoPriorStrategy_shouldDefaultToKebabCase() {
        // GIVEN – the context has never had a naming strategy set (constructor leaves it null)
        // WHEN
        ConfigMapping.NamingStrategy result = context.applyNamingStrategy(null);
        // THEN
        assertEquals(ConfigMapping.NamingStrategy.KEBAB_CASE, result, "When no strategy is supplied and none was set before, the default KEBAB_CASE must be used");
    }

    @Test
    void applyNamingStrategy_givenNullWhenStrategyAlreadySet_shouldKeepExistingStrategy() {
        // GIVEN
        ConfigMapping.NamingStrategy first = ConfigMapping.NamingStrategy.SNAKE_CASE;
        // set an initial strategy
        context.applyNamingStrategy(first);
        // WHEN
        ConfigMapping.NamingStrategy result = context.applyNamingStrategy(null);
        // THEN
        assertSame(first, result, "When a null strategy is supplied but a strategy is already present, the existing one must be retained");
    }

    /**
     * Non‑null argument replaces the current value (initial set and overwrite).
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("nonNullReplaceProvider")
    void applyNamingStrategy_nonNullReplacesCurrent(ConfigMapping.NamingStrategy preExisting, ConfigMapping.NamingStrategy toApply, ConfigMapping.NamingStrategy expected, String description) {
        // set up pre‑existing strategy if required
        if (preExisting != null) {
            context.applyNamingStrategy(preExisting);
        }
        // apply the new strategy
        ConfigMapping.NamingStrategy result = context.applyNamingStrategy(toApply);
        // verify
        assertSame(expected, result, description);
    }

    /**
     * Null argument handling – defaulting when no prior strategy, otherwise preserving.
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("nullArgumentProvider")
    void applyNamingStrategy_nullArgumentHandling(ConfigMapping.NamingStrategy preExisting, ConfigMapping.NamingStrategy expected, String description) {
        // set up pre‑existing strategy if any
        if (preExisting != null) {
            context.applyNamingStrategy(preExisting);
        }
        // invoke with null
        ConfigMapping.NamingStrategy result = context.applyNamingStrategy(null);
        // verify
        assertSame(expected, result, description);
    }

    /**
     * Supplying the same non‑null strategy retains the current value.
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("sameNonNullProvider")
    void applyNamingStrategy_sameNonNullArgumentRetains(ConfigMapping.NamingStrategy preExisting, ConfigMapping.NamingStrategy toApply, ConfigMapping.NamingStrategy expected, String description) {
        // ensure the pre‑existing strategy is in place
        if (preExisting != null) {
            context.applyNamingStrategy(preExisting);
        }
        // apply the same strategy again
        ConfigMapping.NamingStrategy result = context.applyNamingStrategy(toApply);
        assertSame(expected, result, description);
    }

    /**
     * Null argument when the default KEBAB_CASE has already been set.
     */
    @Test
    void applyNamingStrategy_nullWhenDefaultAlreadySet() {
        // Arrange – first call with null to establish the default
        context.applyNamingStrategy(null);
        ConfigMapping.NamingStrategy afterFirstCall = context.applyNamingStrategy(null);
        assertEquals(ConfigMapping.NamingStrategy.KEBAB_CASE, afterFirstCall, "First null call should have set KEBAB_CASE");
        // Act – second null call
        ConfigMapping.NamingStrategy result = context.applyNamingStrategy(null);
        // Assert – should remain KEBAB_CASE
        assertEquals(ConfigMapping.NamingStrategy.KEBAB_CASE, result, "Subsequent null calls must preserve the already‑set default strategy");
    }

    /**
     * Mixed sequence: SNAKE_CASE → null → KEBAB_CASE → null.
     * The final stored strategy must be KEBAB_CASE.
     */
    @Test
    void applyNamingStrategy_mixedNullAndNonNullSequence() {
        // 1. set SNAKE_CASE
        ConfigMapping.NamingStrategy step1 = context.applyNamingStrategy(ConfigMapping.NamingStrategy.SNAKE_CASE);
        assertEquals(ConfigMapping.NamingStrategy.SNAKE_CASE, step1, "Step 1 – set SNAKE_CASE");
        // 2. null – should keep SNAKE_CASE
        ConfigMapping.NamingStrategy step2 = context.applyNamingStrategy(null);
        assertEquals(ConfigMapping.NamingStrategy.SNAKE_CASE, step2, "Step 2 – null should retain SNAKE_CASE");
        // 3. set KEBAB_CASE – overwrites previous
        ConfigMapping.NamingStrategy step3 = context.applyNamingStrategy(ConfigMapping.NamingStrategy.KEBAB_CASE);
        assertEquals(ConfigMapping.NamingStrategy.KEBAB_CASE, step3, "Step 3 – set KEBAB_CASE should overwrite");
        // 4. null – should keep KEBAB_CASE
        ConfigMapping.NamingStrategy step4 = context.applyNamingStrategy(null);
        assertEquals(ConfigMapping.NamingStrategy.KEBAB_CASE, step4, "Step 4 – null should retain KEBAB_CASE");
        // Final assertion (redundant but explicit)
        assertEquals(ConfigMapping.NamingStrategy.KEBAB_CASE, step4, "Final strategy after the mixed sequence must be KEBAB_CASE");
    }

    /**
     * Retrieves the current {@code namingStrategy} field via reflection.
     * This helper is not used in the main assertions (the method returns the
     * same value) but can be handy for debugging or future extensions.
     */
    @SuppressWarnings("unused")
    private ConfigMapping.NamingStrategy getInternalNamingStrategy() {
        try {
            Field field = ConfigMappingContext.class.getDeclaredField("namingStrategy");
            field.setAccessible(true);
            return (ConfigMapping.NamingStrategy) field.get(context);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to access namingStrategy field", e);
        }
    }
}
