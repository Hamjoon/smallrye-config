package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import io.smallrye.config.ConfigValidationException.Problem;
import static io.smallrye.config.ConfigValidationException.Problem;

@ExtendWith(MockitoExtension.class)
class ConfigValue_withExtendedExpressionHandler_Test {

    /**
     * Supplies a stream of arguments: each argument is an array where
     * <ul>
     *   <li>[0] – the handler value to pass to {@code withExtendedExpressionHandler}</li>
     *   <li>[1] – a description used for the test name (optional)</li>
     * </ul>
     */
    private static Stream<Arguments> handlerProvider() {
        return Stream.of(Arguments.of("customHandler", "non‑null, non‑empty handler"), Arguments.of(null, "null handler"), Arguments.of("", "empty string handler"));
    }

    @Test
    void withExtendedExpressionHandlerAddsHandlerAndKeepsOtherData() {
        // given – a ConfigValue without an extended expression handler
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("1234").withRawValue("1234").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).withLineNumber(42).build();
        // when – we add an extended expression handler
        ConfigValue withHandler = original.withExtendedExpressionHandler("myHandler");
        // then – the new instance contains the handler
        assertEquals("myHandler", withHandler.getExtendedExpressionHandler(), "Extended expression handler should be set on the new ConfigValue");
        // and – all other properties are identical to the original
        assertEquals(original.getName(), withHandler.getName());
        assertEquals(original.getValue(), withHandler.getValue());
        assertEquals(original.getRawValue(), withHandler.getRawValue());
        assertEquals(original.getConfigSourceName(), withHandler.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), withHandler.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), withHandler.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), withHandler.getLineNumber());
        // and – the original instance is unchanged
        assertNull(original.getExtendedExpressionHandler(), "Original ConfigValue must not be modified");
    }

    @Test
    void withExtendedExpressionHandlerReplacesExistingHandler() {
        // given – a ConfigValue that already carries a handler
        ConfigValue original = ConfigValue.builder().withName("my.prop").withExtendedExpressionHandler("firstHandler").build();
        // when – we replace the handler with a new one
        ConfigValue replaced = original.withExtendedExpressionHandler("secondHandler");
        // then – the new instance reflects the new handler
        assertEquals("secondHandler", replaced.getExtendedExpressionHandler());
        // and – the original still holds the first handler
        assertEquals("firstHandler", original.getExtendedExpressionHandler());
    }

    /**
     * Verifies that {@link ConfigValue#withExtendedExpressionHandler(String)} updates only the
     * {@code extendedExpressionHandler} field while leaving every other attribute untouched.
     *
     * @param handler the value to pass to the method under test
     */
    @ParameterizedTest(name = "handler = \"{0}\" ({1})")
    @MethodSource("handlerProvider")
    void withExtendedExpressionHandlerPreservesAllOtherAttributes(String handler, String _desc) {
        // given – a fully populated ConfigValue (including a problems list)
        List<Problem> problems = List.of(new Problem("msg1"), new Problem("msg2"));
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("value").withRawValue("raw").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(200).withConfigSourcePosition(5).withLineNumber(99).withExtendedExpressionHandler("originalHandler").withProblems(problems).build();
        // when – we call the method under test with the supplied handler
        ConfigValue result = original.withExtendedExpressionHandler(handler);
        // then – the handler is exactly what we supplied (including null / empty)
        assertEquals(handler, result.getExtendedExpressionHandler(), "Extended expression handler should match the supplied value");
        // and – every other attribute matches the original
        assertAll("preserved attributes", () -> assertEquals(original.getName(), result.getName()), () -> assertEquals(original.getValue(), result.getValue()), () -> assertEquals(original.getRawValue(), result.getRawValue()), () -> assertEquals(original.getProfile(), result.getProfile()), () -> assertEquals(original.getConfigSourceName(), result.getConfigSourceName()), () -> assertEquals(original.getConfigSourceOrdinal(), result.getConfigSourceOrdinal()), () -> assertEquals(original.getConfigSourcePosition(), result.getConfigSourcePosition()), () -> assertEquals(original.getLineNumber(), result.getLineNumber()), () -> assertEquals(original.getProblems(), result.getProblems(), "Problems list must be identical"));
        // and – the original instance is unchanged
        assertEquals("originalHandler", original.getExtendedExpressionHandler(), "Original ConfigValue must retain its original handler");
    }

    @Test
    void withExtendedExpressionHandlerCreatesNewInstanceAndPreservesState() {
        // given – a ConfigValue populated with all relevant fields
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("value").withRawValue("raw").withProfile("test").withConfigSourceName("source").withConfigSourceOrdinal(300).withConfigSourcePosition(2).withLineNumber(7).withProblems(Collections.emptyList()).build();
        // when – we add a new handler
        ConfigValue newInstance = original.withExtendedExpressionHandler("handlerX");
        // then – the returned object is a different instance
        assertNotSame(original, newInstance, "Method must return a new ConfigValue instance");
        // and – the new instance has the supplied handler
        assertEquals("handlerX", newInstance.getExtendedExpressionHandler());
        // and – all other attributes are exactly equal to the original's
        assertAll("state preservation", () -> assertEquals(original.getName(), newInstance.getName()), () -> assertEquals(original.getValue(), newInstance.getValue()), () -> assertEquals(original.getRawValue(), newInstance.getRawValue()), () -> assertEquals(original.getProfile(), newInstance.getProfile()), () -> assertEquals(original.getConfigSourceName(), newInstance.getConfigSourceName()), () -> assertEquals(original.getConfigSourceOrdinal(), newInstance.getConfigSourceOrdinal()), () -> assertEquals(original.getConfigSourcePosition(), newInstance.getConfigSourcePosition()), () -> assertEquals(original.getLineNumber(), newInstance.getLineNumber()), () -> assertEquals(original.getProblems(), newInstance.getProblems()));
        // and – the original remains unchanged (handler should still be null)
        assertNull(original.getExtendedExpressionHandler(), "Original ConfigValue must not be modified");
    }
}
