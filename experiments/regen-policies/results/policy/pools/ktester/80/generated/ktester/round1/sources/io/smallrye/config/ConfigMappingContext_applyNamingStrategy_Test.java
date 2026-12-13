package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import static io.smallrye.config.ConfigMapping.NamingStrategy.*;

@ExtendWith(MockitoExtension.class)
class ConfigMappingContext_applyNamingStrategy_Test {

    @Mock
    SmallRyeConfig // mocked – no real behavior required for these tests
    smallRyeConfig;

    ConfigMappingContext context;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor we use is package‑private, therefore the test class is placed in the same package.
        // We pass empty maps for names and roots – the constructor only calls matchPropertiesWithEnv,
        // which safely works with a mocked SmallRyeConfig.
        Map<String, Map<String, java.util.Set<String>>> emptyNames = Collections.emptyMap();
        Map<Class<?>, java.util.Set<String>> emptyRoots = Collections.emptyMap();
        context = new ConfigMappingContext(smallRyeConfig, emptyNames, emptyRoots);
    }

    @Test
    void whenNonNullNamingStrategyProvided_itIsStoredAndReturned() {
        // given
        ConfigMapping.NamingStrategy givenStrategy = ConfigMapping.NamingStrategy.SNAKE_CASE;
        // when
        ConfigMapping.NamingStrategy returned = context.applyNamingStrategy(givenStrategy);
        // then
        assertEquals(givenStrategy, returned, "The method should return the strategy that was supplied");
        // calling with null must return the same strategy (i.e. it was stored)
        assertEquals(givenStrategy, context.applyNamingStrategy(null), "Subsequent null call should keep the previously set strategy");
    }

    @Test
    void whenNullAndStrategyAlreadySet_itKeepsExistingStrategy() {
        // given: set an initial strategy
        ConfigMapping.NamingStrategy initial = ConfigMapping.NamingStrategy.SNAKE_CASE;
        context.applyNamingStrategy(initial);
        // when
        ConfigMapping.NamingStrategy afterNull = context.applyNamingStrategy(null);
        // then
        assertEquals(initial, afterNull, "A null argument should not change an already set strategy");
    }

    @Test
    void whenNullAndNoStrategySet_itDefaultsToKebabCase() {
        // given: a fresh context with no prior strategy (setupBeforeEach already provides this)
        // when
        ConfigMapping.NamingStrategy result = context.applyNamingStrategy(null);
        // then
        assertEquals(ConfigMapping.NamingStrategy.KEBAB_CASE, result, "A null argument on a fresh context should default to KEBAB_CASE");
    }

    @Test
    void whenNonNullStrategyOverridesExistingDefault_itReplacesAndReturns() {
        // given: default strategy is set by a prior null call
        // should set to KEBAB_CASE
        context.applyNamingStrategy(null);
        // when: we supply a different non‑null strategy
        ConfigMapping.NamingStrategy returned = context.applyNamingStrategy(SNAKE_CASE);
        // then: the new strategy overrides the default
        assertEquals(SNAKE_CASE, returned, "Supplying a non‑null strategy should override the existing default");
        // and a subsequent null call must keep the newly set strategy
        assertEquals(SNAKE_CASE, context.applyNamingStrategy(null), "After overriding, a null call must retain the overridden strategy");
    }

    @Test
    void whenNullCalledMultipleTimesAfterDefault_itKeepsKEBAB_CASE() {
        // given: first null call defaults to KEBAB_CASE
        ConfigMapping.NamingStrategy first = context.applyNamingStrategy(null);
        assertEquals(KEBAB_CASE, first, "First null call should set KEBAB_CASE");
        // when: second null call is made
        ConfigMapping.NamingStrategy second = context.applyNamingStrategy(null);
        // then: strategy must remain KEBAB_CASE
        assertEquals(KEBAB_CASE, second, "Subsequent null calls must keep the already set KEBAB_CASE");
    }

    @Test
    void sequentialCalls_changeAndPreserveStrategyAccordingToInput() {
        // 1️⃣ First call – set to SNAKE_CASE
        ConfigMapping.NamingStrategy step1 = context.applyNamingStrategy(SNAKE_CASE);
        assertEquals(SNAKE_CASE, step1, "First call should store SNAKE_CASE");
        // 2️⃣ Second call – null, should retain SNAKE_CASE
        ConfigMapping.NamingStrategy step2 = context.applyNamingStrategy(null);
        assertEquals(SNAKE_CASE, step2, "Null call after SNAKE_CASE must retain SNAKE_CASE");
        // 3️⃣ Third call – set to KEBAB_CASE, overriding previous
        ConfigMapping.NamingStrategy step3 = context.applyNamingStrategy(KEBAB_CASE);
        assertEquals(KEBAB_CASE, step3, "Third call should override with KEBAB_CASE");
    }
}
