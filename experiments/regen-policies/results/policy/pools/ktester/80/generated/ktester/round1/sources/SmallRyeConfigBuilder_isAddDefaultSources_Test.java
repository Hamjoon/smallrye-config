package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_isAddDefaultSources_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no leftover reference interferes with other tests
        builder = null;
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> idempotentCallsProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(1, true), org.junit.jupiter.params.provider.Arguments.of(3, true), org.junit.jupiter.params.provider.Arguments.of(1, false), org.junit.jupiter.params.provider.Arguments.of(5, false));
    }

    @Test
    @DisplayName("Default value of addDefaultSources should be false")
    void testDefaultIsAddDefaultSources() {
        // given – a freshly created builder (handled in @BeforeEach)
        // when
        boolean result = builder.isAddDefaultSources();
        // then
        assertFalse(result, "addDefaultSources should be false by default");
    }

    @Test
    @DisplayName("setAddDefaultSources(true) should make isAddDefaultSources() return true")
    void testSetAddDefaultSourcesTrue() {
        // given
        builder.setAddDefaultSources(true);
        // when
        boolean result = builder.isAddDefaultSources();
        // then
        assertTrue(result, "addDefaultSources should be true after setting it to true");
    }

    @Test
    @DisplayName("setAddDefaultSources(false) should make isAddDefaultSources() return false")
    void testSetAddDefaultSourcesFalse() {
        // given – first enable the flag to ensure the setter really flips it back
        builder.setAddDefaultSources(true);
        assertTrue(builder.isAddDefaultSources(), "pre‑condition failed: flag should be true");
        // when
        builder.setAddDefaultSources(false);
        boolean result = builder.isAddDefaultSources();
        // then
        assertFalse(result, "addDefaultSources should be false after setting it to false");
    }

    @Test
    @DisplayName("addDefaultSources() builder method should enable default sources")
    void testAddDefaultSourcesMethod() {
        // given – builder with default state (addDefaultSources = false)
        assertFalse(builder.isAddDefaultSources(), "pre‑condition failed: flag should start as false");
        // when
        builder.addDefaultSources();
        // then
        assertTrue(builder.isAddDefaultSources(), "addDefaultSources() should set addDefaultSources flag to true");
    }

    @Test
    @DisplayName("Idempotence: multiple calls to addDefaultSources() keep flag true")
    void testIdempotentAddDefaultSourcesMultipleCalls() {
        builder.addDefaultSources();
        // second call should be a no‑op
        builder.addDefaultSources();
        assertTrue(builder.isAddDefaultSources(), "Flag must remain true after calling addDefaultSources() repeatedly");
    }

    @Test
    @DisplayName("Idempotence: multiple calls to setAddDefaultSources(true) keep flag true")
    void testIdempotentSetAddDefaultSourcesTrueMultipleCalls() {
        builder.setAddDefaultSources(true);
        // second call should not change the state
        builder.setAddDefaultSources(true);
        assertTrue(builder.isAddDefaultSources(), "Flag must remain true after setting it to true repeatedly");
    }

    @Test
    @DisplayName("Mixed calls – setter then fluent: false → true")
    void testMixedSetterThenFluent() {
        builder.setAddDefaultSources(false);
        assertFalse(builder.isAddDefaultSources(), "pre‑condition failed: flag should be false");
        // fluent call should turn it true
        builder.addDefaultSources();
        assertTrue(builder.isAddDefaultSources(), "After calling addDefaultSources() the flag must be true");
    }

    @Test
    @DisplayName("Mixed calls – fluent then setter: true → false")
    void testMixedFluentThenSetter() {
        builder.addDefaultSources();
        assertTrue(builder.isAddDefaultSources(), "pre‑condition failed: flag should be true");
        builder.setAddDefaultSources(false);
        assertFalse(builder.isAddDefaultSources(), "After calling setAddDefaultSources(false) the flag must be false");
    }

    @Test
    @DisplayName("Sequential toggles – true → false → true")
    void testSequentialTogglesTrueFalseTrue() {
        builder.setAddDefaultSources(true);
        builder.setAddDefaultSources(false);
        builder.setAddDefaultSources(true);
        assertTrue(builder.isAddDefaultSources(), "Final flag state should be true after true → false → true sequence");
    }

    @Test
    @DisplayName("Sequential toggles – true → false")
    void testSequentialTogglesTrueFalse() {
        builder.setAddDefaultSources(true);
        builder.setAddDefaultSources(false);
        assertFalse(builder.isAddDefaultSources(), "Final flag state should be false after true → false sequence");
    }

    @Test
    @DisplayName("Unrelated builder methods do not affect flag (default false)")
    void testUnrelatedMethodsDoNotAffectFlagWhenFalse() {
        // invoke a couple of unrelated fluent methods
        builder.withDefaultValue("my.key", "myValue");
        builder.withDefaultValues(java.util.Map.of("another.key", "anotherValue"));
        // flag must still be false
        assertFalse(builder.isAddDefaultSources(), "Calling unrelated methods must not switch the flag to true");
    }

    @Test
    @DisplayName("Unrelated builder methods do not affect flag (already true)")
    void testUnrelatedMethodsDoNotAffectFlagWhenTrue(@Mock ConfigValidator dummyValidator) {
        // first enable the flag
        builder.addDefaultSources();
        assertTrue(builder.isAddDefaultSources(), "pre‑condition failed: flag should be true");
        // invoke unrelated methods
        builder.withDefaultValue("key", "value");
        builder.withValidator(dummyValidator);
        // flag must stay true
        assertTrue(builder.isAddDefaultSources(), "Unrelated method calls must not reset the flag once it is true");
    }

    @Test
    @DisplayName("Fluent method returns the same builder instance")
    void testAddDefaultSourcesReturnsSameInstance() {
        SmallRyeConfigBuilder returned = builder.addDefaultSources();
        assertSame(builder, returned, "addDefaultSources() must return the same builder instance for fluent chaining");
        assertTrue(builder.isAddDefaultSources(), "Returned builder must have the flag set to true");
    }

    /* -------------------------------------------------------------
     *  Parameterized test for the "Idempotence" group (both setter & fluent)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ callCount={0}")
    @MethodSource("idempotentCallsProvider")
    @DisplayName("Idempotence: repeated calls (setter or fluent) keep flag true")
    void testIdempotentRepeatedCalls(int callCount, boolean useFluent) {
        for (int i = 0; i < callCount; i++) {
            if (useFluent) {
                builder.addDefaultSources();
            } else {
                builder.setAddDefaultSources(true);
            }
        }
        assertTrue(builder.isAddDefaultSources(), "After " + callCount + " repeated " + (useFluent ? "fluent" : "setter") + " calls flag must be true");
    }
}