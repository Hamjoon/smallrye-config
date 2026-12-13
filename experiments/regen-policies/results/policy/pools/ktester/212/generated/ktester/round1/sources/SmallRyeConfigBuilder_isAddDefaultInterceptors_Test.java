package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.params.provider.Arguments.arguments;
// import needed for disambiguation
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_isAddDefaultInterceptors_Test {

    private SmallRyeConfigBuilder builder;

    /* --------------------------------------------------------------------- */
    @FunctionalInterface
    private interface BuilderAction {

        void accept(SmallRyeConfigBuilder builder);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        builder = null;
    }

    /**
     * Provides pairs of (builder action, expected flag value) where the action
     * does NOT touch the {@code addDefaultInterceptors} flag.
     */
    private static Stream<Arguments> unrelatedMethodsProvider() {
        return Stream.of(// withDefaultValue(String name, String value)
        arguments((BuilderAction) b -> b.withDefaultValue("my.prop", "123"), false), // withInterceptors(ConfigSourceInterceptor...)
        arguments((BuilderAction) b -> {
            ConfigSourceInterceptor interceptor = org.mockito.Mockito.mock(ConfigSourceInterceptor.class);
            b.withInterceptors(interceptor);
        }, false), // withSources(ConfigSource...) – use an empty array to avoid ambiguity
        arguments((BuilderAction) b -> b.withSources(new ConfigSource[0]), false));
    }

    @Test
    void defaultValueShouldBeFalse() {
        // Given a newly created builder (setup in @BeforeEach)
        // When we query the flag
        boolean result = builder.isAddDefaultInterceptors();
        // Then it should be false by default
        assertFalse(result, "addDefaultInterceptors should be false by default");
    }

    @Test
    void setAddDefaultInterceptorsTrueShouldReturnTrue() {
        // Given a builder
        // When we explicitly enable the flag
        builder.setAddDefaultInterceptors(true);
        // Then the getter should reflect the change
        assertTrue(builder.isAddDefaultInterceptors(), "addDefaultInterceptors should be true after setAddDefaultInterceptors(true)");
    }

    @Test
    void setAddDefaultInterceptorsFalseShouldReturnFalse() {
        // Given a builder where the flag has been turned on
        builder.setAddDefaultInterceptors(true);
        // When we disable it again
        builder.setAddDefaultInterceptors(false);
        // Then the getter should report false
        assertFalse(builder.isAddDefaultInterceptors(), "addDefaultInterceptors should be false after setAddDefaultInterceptors(false)");
    }

    @Test
    void addDefaultInterceptorsMethodShouldEnableFlag() {
        // Given a builder with the default flag state (false)
        // When we call the convenience method
        builder.addDefaultInterceptors();
        // Then the flag should be true
        assertTrue(builder.isAddDefaultInterceptors(), "addDefaultInterceptors() should set addDefaultInterceptors to true");
    }

    @Test
    void addDefaultInterceptorsIdempotent() {
        // Calling the method multiple times must leave the flag true
        builder.addDefaultInterceptors();
        // second call – should be a no‑op
        builder.addDefaultInterceptors();
        assertTrue(builder.isAddDefaultInterceptors(), "Repeated calls to addDefaultInterceptors() must keep the flag true");
    }

    @Test
    void addDefaultInterceptorsThenSetFalse() {
        // addDefaultInterceptors() sets the flag to true
        builder.addDefaultInterceptors();
        // setAddDefaultInterceptors(false) must turn it off again
        builder.setAddDefaultInterceptors(false);
        assertFalse(builder.isAddDefaultInterceptors(), "Flag should be false after addDefaultInterceptors() followed by setAddDefaultInterceptors(false)");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("unrelatedMethodsProvider")
    void unrelatedBuilderMethodsMustNotChangeFlag(BuilderAction action, boolean expected) {
        // Given a fresh builder (flag defaults to false)
        // When we invoke an unrelated method
        action.accept(builder);
        // Then the flag must remain unchanged (expected = false)
        assertEquals(expected, builder.isAddDefaultInterceptors(), "Unrelated builder method should not modify addDefaultInterceptors flag");
    }
}
