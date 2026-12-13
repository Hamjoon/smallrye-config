package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;

class SmallRyeConfigBuilder_isAddDiscoveredCustomizers_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage.
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – not strictly necessary but keeps the pattern consistent.
        builder = null;
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> addDiscoveredCustomizersProvider() {
        // single invocation – flag becomes true
        // double invocation – flag remains true (idempotent)
        return Stream.of(Arguments.of(1, true), Arguments.of(2, true));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> setAddDiscoveredCustomizersProvider() {
        // set true → true
        // set true then false → false
        // set false then true → true
        return Stream.of(Arguments.of(new boolean[] { true }, true), Arguments.of(new boolean[] { true, false }, false), Arguments.of(new boolean[] { false, true }, true));
    }

    private void setAddDiscoveredCustomizers(boolean value) {
        try {
            Field f = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredCustomizers");
            f.setAccessible(true);
            f.setBoolean(builder, value);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void defaultIsAddDiscoveredCustomizers_isFalse() {
        // GIVEN a newly created builder (setup in @BeforeEach)
        // WHEN we query the flag
        boolean result = builder.isAddDiscoveredCustomizers();
        // THEN it should be false by default
        assertFalse(result, "addDiscoveredCustomizers should be false for a fresh builder");
    }

//     @Test
//     void addDiscoveredCustomizers_enablesFlag() {
//         // GIVEN a fresh builder (flag = false)
//         // WHEN we invoke addDiscoveredCustomizers the requested number of times
//         for (int i = 0; i < repetitions; i++) {
//             builder.addDiscoveredCustomizers();
//         }
//         // THEN the flag should reflect the expected value (true after first call, stays true)
//         assertEquals(expected, builder.isAddDiscoveredCustomizers(), "After " + repetitions + " call(s) to addDiscoveredCustomizers(), flag should be " + expected);
//     }

    @Test
    void setAddDiscoveredCustomizers_canToggleFlag() {
        // GIVEN a builder where we explicitly set the flag to true
        setAddDiscoveredCustomizers(true);
        assertTrue(builder.isAddDiscoveredCustomizers(), "Flag should be true after setAddDiscoveredCustomizers(true)");
        // WHEN we set it back to false
        setAddDiscoveredCustomizers(false);
        // THEN the flag should be false again
        assertFalse(builder.isAddDiscoveredCustomizers(), "Flag should be false after setAddDiscoveredCustomizers(false)");
    }

    @Test
    void combination_addThenSetOverridesToFalse() {
        // GIVEN a builder where we first enable via addDiscoveredCustomizers()
        builder.addDiscoveredCustomizers();
        assertTrue(builder.isAddDiscoveredCustomizers(), "Flag should be true after addDiscoveredCustomizers()");
        // WHEN we explicitly disable it via the setter (reflection)
        setAddDiscoveredCustomizers(false);
        // THEN the flag must be false (setter wins)
        assertFalse(builder.isAddDiscoveredCustomizers(), "setAddDiscoveredCustomizers(false) should override previous true state");
    }

    @Test
    void combination_setTrueThenAddKeepsTrue() {
        // GIVEN a builder where we first set the flag to true
        setAddDiscoveredCustomizers(true);
        assertTrue(builder.isAddDiscoveredCustomizers(), "Flag should be true after setAddDiscoveredCustomizers(true)");
        // WHEN we call addDiscoveredCustomizers() (which also sets true)
        builder.addDiscoveredCustomizers();
        // THEN the flag remains true
        assertTrue(builder.isAddDiscoveredCustomizers(), "Flag should stay true after addDiscoveredCustomizers() following a true setter");
    }

    @ParameterizedTest
    @MethodSource("setAddDiscoveredCustomizersProvider")
    void setAddDiscoveredCustomizers_multipleCalls(boolean[] calls, boolean expected) {
        // Apply each call in order using reflection helper
        for (boolean v : calls) {
            setAddDiscoveredCustomizers(v);
        }
        assertEquals(expected, builder.isAddDiscoveredCustomizers(), "After applying calls " + java.util.Arrays.toString(calls) + " the flag should be " + expected);
    }
}