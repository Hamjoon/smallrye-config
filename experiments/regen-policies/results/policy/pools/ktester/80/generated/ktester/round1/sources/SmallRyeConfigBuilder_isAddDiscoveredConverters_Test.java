package io.smallrye.config;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_isAddDiscoveredConverters_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder before each test to avoid state leakage.
        builder = new SmallRyeConfigBuilder();
    }

    static Stream<Arguments> defaultBehaviorProvider() {
        return Stream.of(Arguments.of("A newly created SmallRyeConfigBuilder should have addDiscoveredConverters set to its default value (false).", (Consumer<SmallRyeConfigBuilder>) b -> {
        }, /* no action */
        false));
    }

    static Stream<Arguments> setterBehaviorProvider() {
        return Stream.of(Arguments.of("Calling setAddDiscoveredConverters(true) must enable the flag.", (Consumer<SmallRyeConfigBuilder>) b -> b.setAddDiscoveredConverters(true), true), Arguments.of("Calling setAddDiscoveredConverters(false) must disable the flag.", (Consumer<SmallRyeConfigBuilder>) b -> b.setAddDiscoveredConverters(false), false));
    }

    static Stream<Arguments> methodBehaviorProvider() {
        return Stream.of(// simple invocation
        Arguments.of("Invoking addDiscoveredConverters() on a builder should set the flag to true.", (Consumer<SmallRyeConfigBuilder>) b -> b.addDiscoveredConverters(), true), // flag already true, then call addDiscoveredConverters()
        Arguments.of("When the flag is already true via the setter, calling addDiscoveredConverters() must keep it true.", (Consumer<SmallRyeConfigBuilder>) b -> {
            b.setAddDiscoveredConverters(true);
            b.addDiscoveredConverters();
        }, true), // set true, then call addDiscoveredConverters(), then set false
        Arguments.of("After addDiscoveredConverters() has set the flag to true, a subsequent call to setAddDiscoveredConverters(false) must override it, resulting in false.", (Consumer<SmallRyeConfigBuilder>) b -> {
            b.setAddDiscoveredConverters(true);
            b.addDiscoveredConverters();
            b.setAddDiscoveredConverters(false);
        }, false));
    }

    static Stream<Arguments> idempotentAddProvider() {
        return Stream.of(Arguments.of("Calling addDiscoveredConverters() twice should leave the flag enabled (true) – the operation is idempotent.", (Consumer<SmallRyeConfigBuilder>) b -> {
            b.addDiscoveredConverters();
            b.addDiscoveredConverters();
        }, true));
    }

    static Stream<Arguments> toggleSequenceProvider() {
        return Stream.of(// start false, enable via addDiscoveredConverters, then disable via setter
        Arguments.of("Start with the flag disabled, enable it via addDiscoveredConverters(), then disable it again with the setter; final state must be false.", (Consumer<SmallRyeConfigBuilder>) b -> {
            b.setAddDiscoveredConverters(false);
            b.addDiscoveredConverters();
            b.setAddDiscoveredConverters(false);
        }, false), // set true, then false, then addDiscoveredConverters()
        Arguments.of("Set the flag to true, then false, and finally invoke addDiscoveredConverters(); the last operation should turn the flag back on.", (Consumer<SmallRyeConfigBuilder>) b -> {
            b.setAddDiscoveredConverters(true);
            b.setAddDiscoveredConverters(false);
            b.addDiscoveredConverters();
        }, true));
    }

    static Stream<Arguments> independenceProvider() {
        return Stream.of(// enable unrelated discovery flag
        Arguments.of("Enabling a different discovery flag (addDiscoveredSources) must not affect addDiscoveredConverters; it remains false by default.", (Consumer<SmallRyeConfigBuilder>) b -> b.setAddDiscoveredSources(true), false), // set unrelated default sources & interceptors
        Arguments.of("Setting unrelated flags (default sources & interceptors) should leave addDiscoveredConverters unchanged (still false).", (Consumer<SmallRyeConfigBuilder>) b -> {
            b.setAddDefaultSources(true);
            b.setAddDefaultInterceptors(true);
        }, false), // withConverters empty array
        Arguments.of("Providing an empty array of custom converters via withConverters() must not toggle the addDiscoveredConverters flag.", (Consumer<SmallRyeConfigBuilder>) b -> b.withConverters(new Converter<?>[0]), false));
    }

    static Stream<Arguments> repeatedSetterProvider() {
        return Stream.of(// true then true
        Arguments.of("Calling setAddDiscoveredConverters(true) multiple times should keep the flag true.", (Consumer<SmallRyeConfigBuilder>) b -> {
            b.setAddDiscoveredConverters(true);
            b.setAddDiscoveredConverters(true);
        }, true), // true, false, false
        Arguments.of("Multiple setter invocations with false after a true must result in the flag being false.", (Consumer<SmallRyeConfigBuilder>) b -> {
            b.setAddDiscoveredConverters(true);
            b.setAddDiscoveredConverters(false);
            b.setAddDiscoveredConverters(false);
        }, false));
    }

    @Test
    void defaultIsAddDiscoveredConverters_isFalse() {
        // Given a newly created builder (setup in @BeforeEach)
        // When we query the flag
        boolean result = builder.isAddDiscoveredConverters();
        // Then it should be false by default
        assertFalse(result, "addDiscoveredConverters should be false by default");
    }

    @Test
    void setAddDiscoveredConverters_trueMakesFlagTrue() {
        // Given a builder
        // When we enable the flag via the setter
        builder.setAddDiscoveredConverters(true);
        // Then the getter should reflect the change
        assertTrue(builder.isAddDiscoveredConverters(), "addDiscoveredConverters should be true after setAddDiscoveredConverters(true)");
    }

    @Test
    void setAddDiscoveredConverters_falseMakesFlagFalse() {
        // Given a builder with the flag already true
        builder.setAddDiscoveredConverters(true);
        assertTrue(builder.isAddDiscoveredConverters(), "pre‑condition failed: flag should be true");
        // When we disable the flag via the setter
        builder.setAddDiscoveredConverters(false);
        // Then the getter should return false
        assertFalse(builder.isAddDiscoveredConverters(), "addDiscoveredConverters should be false after setAddDiscoveredConverters(false)");
    }

    @Test
    void addDiscoveredConverters_methodEnablesFlag() {
        // Given a builder with the default flag value (false)
        assertFalse(builder.isAddDiscoveredConverters(), "pre‑condition failed: flag should be false before calling addDiscoveredConverters()");
        // When we invoke the convenience method
        builder.addDiscoveredConverters();
        // Then the flag should be true
        assertTrue(builder.isAddDiscoveredConverters(), "addDiscoveredConverters() should set addDiscoveredConverters to true");
    }

    // ---------- Default behavior ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("defaultBehaviorProvider")
    @DisplayName("Default behavior")
    void testDefaultBehavior(String description, Consumer<SmallRyeConfigBuilder> actions, boolean expected) {
        actions.accept(builder);
        assertEquals(expected, builder.isAddDiscoveredConverters(), () -> "Unexpected flag value after actions: " + description);
    }

    // ---------- Setter behavior ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("setterBehaviorProvider")
    @DisplayName("Setter behavior")
    void testSetterBehavior(String description, Consumer<SmallRyeConfigBuilder> actions, boolean expected) {
        actions.accept(builder);
        assertEquals(expected, builder.isAddDiscoveredConverters(), () -> "Unexpected flag value after actions: " + description);
    }

    // ---------- Method behavior (addDiscoveredConverters) ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("methodBehaviorProvider")
    @DisplayName("Method behavior (addDiscoveredConverters)")
    void testMethodBehavior(String description, Consumer<SmallRyeConfigBuilder> actions, boolean expected) {
        actions.accept(builder);
        assertEquals(expected, builder.isAddDiscoveredConverters(), () -> "Unexpected flag value after actions: " + description);
    }

    // ---------- Idempotent addDiscoveredConverters ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("idempotentAddProvider")
    @DisplayName("Idempotent addDiscoveredConverters")
    void testIdempotentAdd(String description, Consumer<SmallRyeConfigBuilder> actions, boolean expected) {
        actions.accept(builder);
        assertEquals(expected, builder.isAddDiscoveredConverters(), () -> "Unexpected flag value after actions: " + description);
    }

    // ---------- Toggle sequence after addDiscoveredConverters ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("toggleSequenceProvider")
    @DisplayName("Toggle sequence after addDiscoveredConverters")
    void testToggleSequence(String description, Consumer<SmallRyeConfigBuilder> actions, boolean expected) {
        actions.accept(builder);
        assertEquals(expected, builder.isAddDiscoveredConverters(), () -> "Unexpected flag value after actions: " + description);
    }

    // ---------- Independence from other builder flags ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("independenceProvider")
    @DisplayName("Independence from other builder flags")
    void testIndependence(String description, Consumer<SmallRyeConfigBuilder> actions, boolean expected) {
        actions.accept(builder);
        assertEquals(expected, builder.isAddDiscoveredConverters(), () -> "Unexpected flag value after actions: " + description);
    }

    // ---------- Repeated setter calls ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("repeatedSetterProvider")
    @DisplayName("Repeated setter calls")
    void testRepeatedSetterCalls(String description, Consumer<SmallRyeConfigBuilder> actions, boolean expected) {
        actions.accept(builder);
        assertEquals(expected, builder.isAddDiscoveredConverters(), () -> "Unexpected flag value after actions: " + description);
    }
}
