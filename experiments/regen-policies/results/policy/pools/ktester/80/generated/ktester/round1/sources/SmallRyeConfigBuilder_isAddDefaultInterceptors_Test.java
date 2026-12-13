package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Stream;
import java.util.function.Consumer;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_isAddDefaultInterceptors_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage.
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        builder = null;
    }

    private static Stream<Arguments> group1Scenarios() {
        return Stream.of(// 1. Default value – no action.
        Arguments.of("Default value of addDefaultInterceptors is false", (Consumer<SmallRyeConfigBuilder>) b -> {
        }, /* no op */
        false), // 2. Fluent method enables the flag.
        Arguments.of("Fluent method addDefaultInterceptors() enables the flag", (Consumer<SmallRyeConfigBuilder>) SmallRyeConfigBuilder::addDefaultInterceptors, true), // 3. Setter enables the flag.
        Arguments.of("Setter setAddDefaultInterceptors(true) makes flag true", (Consumer<SmallRyeConfigBuilder>) b -> b.setAddDefaultInterceptors(true), true), // 4. setAddDefaultInterceptors(false) after true resets flag.
        Arguments.of("Calling setAddDefaultInterceptors(false) after true resets flag", (Consumer<SmallRyeConfigBuilder>) b -> {
            b.setAddDefaultInterceptors(true);
            b.setAddDefaultInterceptors(false);
        }, false), // 5. setAddDefaultInterceptors(false) on a fresh builder keeps flag false.
        Arguments.of("Calling setAddDefaultInterceptors(false) on fresh builder keeps flag false", (Consumer<SmallRyeConfigBuilder>) b -> b.setAddDefaultInterceptors(false), false));
    }

    private static Stream<Arguments> group2Scenarios() {
        return Stream.of(// 6. addDefaultInterceptors() twice – still true (idempotent).
        Arguments.of("Calling addDefaultInterceptors() twice leaves flag true", (Consumer<SmallRyeConfigBuilder>) b -> {
            b.addDefaultInterceptors();
            b.addDefaultInterceptors();
        }, true), // 7. setAddDefaultInterceptors(true) twice – still true.
        Arguments.of("Calling setAddDefaultInterceptors(true) twice keeps flag true", (Consumer<SmallRyeConfigBuilder>) b -> {
            b.setAddDefaultInterceptors(true);
            b.setAddDefaultInterceptors(true);
        }, true), // 8. setAddDefaultInterceptors(false) twice – still false.
        Arguments.of("Calling setAddDefaultInterceptors(false) twice keeps flag false", (Consumer<SmallRyeConfigBuilder>) b -> {
            b.setAddDefaultInterceptors(false);
            b.setAddDefaultInterceptors(false);
        }, false), // 9. setAddDefaultInterceptors(true) then addDefaultInterceptors() – true.
        Arguments.of("setAddDefaultInterceptors(true) followed by addDefaultInterceptors() leaves flag true", (Consumer<SmallRyeConfigBuilder>) b -> {
            b.setAddDefaultInterceptors(true);
            b.addDefaultInterceptors();
        }, true), // 10. addDefaultInterceptors() then setAddDefaultInterceptors(false) – false.
        Arguments.of("addDefaultInterceptors() followed by setAddDefaultInterceptors(false) makes flag false", (Consumer<SmallRyeConfigBuilder>) b -> {
            b.addDefaultInterceptors();
            b.setAddDefaultInterceptors(false);
        }, false), // 11. Unrelated configuration method does not change default flag (remains false).
        Arguments.of("Unrelated builder method (withDefaultValue) does not affect flag (still false)", (Consumer<SmallRyeConfigBuilder>) b -> b.withDefaultValue("some.key", "someValue"), false), // 12. Unrelated configuration method after enabling flag does not affect flag (remains true).
        Arguments.of("Unrelated builder method after addDefaultInterceptors() does not affect flag (still true)", (Consumer<SmallRyeConfigBuilder>) b -> {
            b.addDefaultInterceptors();
            b.withDefaultValue("another.key", "anotherValue");
        }, true));
    }

    @Test
    @DisplayName("Default value of addDefaultInterceptors is false")
    void testDefaultIsFalse() {
        Assertions.assertFalse(builder.isAddDefaultInterceptors(), "When a SmallRyeConfigBuilder is created the default for addDefaultInterceptors should be false");
    }

    @Test
    @DisplayName("Setter setAddDefaultInterceptors(true) makes isAddDefaultInterceptors() return true")
    void testSetterEnablesFlag() {
        builder.setAddDefaultInterceptors(true);
        Assertions.assertTrue(builder.isAddDefaultInterceptors(), "After calling setAddDefaultInterceptors(true) the flag should be true");
    }

    @Test
    @DisplayName("Fluent method addDefaultInterceptors() enables the flag")
    void testFluentMethodEnablesFlag() {
        // The fluent method returns the builder itself; we ignore the return value here.
        builder.addDefaultInterceptors();
        Assertions.assertTrue(builder.isAddDefaultInterceptors(), "Calling addDefaultInterceptors() should set the flag to true");
    }

    @Test
    @DisplayName("Fluent method addDefaultInterceptors() is chainable")
    void testFluentMethodChainability() {
        SmallRyeConfigBuilder returned = builder.addDefaultInterceptors();
        Assertions.assertSame(builder, returned, "addDefaultInterceptors() should return the same builder instance for chaining");
    }

    /* -------------------------------------------------------------
     *  Group 1 – basic scenarios (default value & single‑step changes)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("group1Scenarios")
    @DisplayName("Group 1 – basic flag manipulation scenarios")
    void testGroup1BasicScenarios(String description, Consumer<SmallRyeConfigBuilder> actions, boolean expected) {
        // Apply the actions (if any) on the freshly created builder.
        actions.accept(builder);
        // Verify the flag state matches the expectation.
        Assertions.assertEquals(expected, builder.isAddDefaultInterceptors(), () -> "Unexpected flag state after actions: " + description);
    }

    /* -------------------------------------------------------------
     *  Group 2 – additional / edge‑case scenarios
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("group2Scenarios")
    @DisplayName("Group 2 – additional flag manipulation scenarios")
    void testGroup2AdditionalScenarios(String description, Consumer<SmallRyeConfigBuilder> actions, boolean expected) {
        actions.accept(builder);
        Assertions.assertEquals(expected, builder.isAddDefaultInterceptors(), () -> "Unexpected flag state after actions: " + description);
    }
}