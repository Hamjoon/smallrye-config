package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
// <-- added import
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_setAddDefaultInterceptors_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to guarantee isolation
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC in larger test suites
        builder = null;
    }

    private static Stream<Arguments> provideBooleanValues() {
        return Stream.of(Arguments.of(true, true), Arguments.of(false, false));
    }

    @Test
    void defaultAddDefaultInterceptorsIsFalse() {
        // Given a newly created builder (setup in @BeforeEach)
        // When we query the flag without having called the setter
        boolean defaultValue = builder.isAddDefaultInterceptors();
        // Then it should be false (the default defined in the class)
        assertFalse(defaultValue, "addDefaultInterceptors should be false by default");
    }

    @Test
    void setAddDefaultInterceptorsTrue() {
        // Given
        // (builder is already instantiated)
        // When
        builder.setAddDefaultInterceptors(true);
        // Then
        assertTrue(builder.isAddDefaultInterceptors(), "addDefaultInterceptors should be true after calling setAddDefaultInterceptors(true)");
    }

    @Test
    void setAddDefaultInterceptorsFalse() {
        // Given the flag is true first
        builder.setAddDefaultInterceptors(true);
        assertTrue(builder.isAddDefaultInterceptors(), "pre‑condition failed");
        // When
        builder.setAddDefaultInterceptors(false);
        // Then
        assertFalse(builder.isAddDefaultInterceptors(), "addDefaultInterceptors should be false after calling setAddDefaultInterceptors(false)");
    }

    @Test
    void setAddDefaultInterceptorsReturnsSameBuilder() {
        // When
        SmallRyeConfigBuilder returned = builder.setAddDefaultInterceptors(true);
        // Then
        assertSame(builder, returned, "setAddDefaultInterceptors should return the same SmallRyeConfigBuilder instance for chaining");
    }

    @ParameterizedTest(name = "setAddDefaultInterceptors({0}) → flag = {1}")
    @MethodSource("provideBooleanValues")
    void setAddDefaultInterceptorsBehaviour(boolean input, boolean expected) {
        // When
        SmallRyeConfigBuilder returned = builder.setAddDefaultInterceptors(input);
        // Then
        assertSame(builder, returned, "Method must return the same builder instance for fluent usage");
        assertEquals(expected, builder.isAddDefaultInterceptors(), "Builder flag should reflect the value passed to setAddDefaultInterceptors");
    }

    @Test
    void idempotentCallsWhenSettingTrueTwice() {
        // First call
        SmallRyeConfigBuilder r1 = builder.setAddDefaultInterceptors(true);
        // Second call with the same value
        SmallRyeConfigBuilder r2 = builder.setAddDefaultInterceptors(true);
        // Both calls must return the original builder
        assertSame(builder, r1, "First call should return the original builder");
        assertSame(builder, r2, "Second call should also return the original builder");
        // The flag stays true
        assertTrue(builder.isAddDefaultInterceptors(), "Flag must remain true after two identical true settings");
    }

    @Test
    void multipleInvocationsOverwritePreviousValue() {
        builder.setAddDefaultInterceptors(true);
        assertTrue(builder.isAddDefaultInterceptors(), "After first true call flag must be true");
        builder.setAddDefaultInterceptors(false);
        assertFalse(builder.isAddDefaultInterceptors(), "After second false call flag must be false");
    }

    @Test
    void toggleFromFalseToTrue() {
        builder.setAddDefaultInterceptors(false);
        assertFalse(builder.isAddDefaultInterceptors(), "Initial false setting");
        builder.setAddDefaultInterceptors(true);
        assertTrue(builder.isAddDefaultInterceptors(), "Flag must be true after toggling to true");
    }

    @Test
    void threeStepToggleSequence_true_false_true() {
        builder.setAddDefaultInterceptors(true);
        builder.setAddDefaultInterceptors(false);
        builder.setAddDefaultInterceptors(true);
        assertTrue(builder.isAddDefaultInterceptors(), "Final flag state should be true after true → false → true sequence");
    }

    @Test
    void setAddDefaultInterceptorsCanBeChainedWithAddDefaultSources() {
        // Chain a call to addDefaultSources() after setting the flag to true
        SmallRyeConfigBuilder returned = builder.setAddDefaultInterceptors(true).addDefaultSources();
        // The builder instance must stay the same and the flag must still be true
        assertSame(builder, returned, "Chaining must preserve the original builder instance");
        assertTrue(builder.isAddDefaultInterceptors(), "Flag must remain true after chaining with addDefaultSources()");
    }

    @Test
    void setAddDefaultInterceptorsCanBeChainedWithWithSources() {
        // Mock a ConfigSource – the concrete behaviour is irrelevant for this test
        ConfigSource mockSource = mock(ConfigSource.class);
        // Chain a call to withSources(...) after setting the flag to false
        SmallRyeConfigBuilder returned = builder.setAddDefaultInterceptors(false).withSources(mockSource);
        // Verify fluent behaviour and flag preservation
        assertSame(builder, returned, "Chaining must preserve the original builder instance");
        assertFalse(builder.isAddDefaultInterceptors(), "Flag must remain false after chaining with withSources()");
    }

    @Test
    void eachCallReturnsSameBuilderInstance() {
        SmallRyeConfigBuilder r1 = builder.setAddDefaultInterceptors(true);
        SmallRyeConfigBuilder r2 = builder.setAddDefaultInterceptors(false);
        SmallRyeConfigBuilder r3 = builder.setAddDefaultInterceptors(true);
        assertAll(() -> assertSame(builder, r1, "First call should return the original builder"), () -> assertSame(builder, r2, "Second call should return the original builder"), () -> assertSame(builder, r3, "Third call should return the original builder"));
    }
}
