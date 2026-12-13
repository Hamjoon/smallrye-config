package io.smallrye.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SecretKeysHandlerConfigSourceInterceptor_getValue_Test {

    // -----------------------------------------------------------------------
    @Mock
    ConfigSourceInterceptorContext mockContext;

    @Mock
    ConfigValue mockOriginalConfigValue;

    @Mock
    SecretKeysHandler mockHandler;

    @Mock
    SecretKeysHandler mockEmptyNameHandler;

    @Mock
    SecretKeysHandler mockIdentityHandler;

    SecretKeysHandlerConfigSourceInterceptor interceptorEnabled;

    SecretKeysHandlerConfigSourceInterceptor interceptorDisabled;

    @BeforeEach
    void setupBeforeEach() {
        // ----- common mock behaviour -------------------------------------------------
        when(mockHandler.getName()).thenReturn("myHandler");
        when(mockEmptyNameHandler.getName()).thenReturn("");
        when(mockIdentityHandler.getName()).thenReturn("identityHandler");
        // ----- interceptor instances -------------------------------------------------
        // Interceptor with secret‑handling enabled (contains a known handler)
        interceptorEnabled = new SecretKeysHandlerConfigSourceInterceptor(true, Arrays.asList(mockHandler, mockEmptyNameHandler, mockIdentityHandler));
        // Interceptor with secret‑handling disabled
        interceptorDisabled = new SecretKeysHandlerConfigSourceInterceptor(false, Collections.singletonList(mockHandler));
    }

    static Stream<ConfigSourceInterceptorContext> disabledNullConfigValueProvider() {
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        when(ctx.proceed(anyString())).thenReturn(null);
        return Stream.of(ctx);
    }

    @Test
    void getValue_whenEnabledAndAllConditionsMet_shouldDecodeAndReturnNewConfigValue() {
        // given
        when(mockContext.proceed("my.prop")).thenReturn(mockOriginalConfigValue);
        when(mockOriginalConfigValue.getValue()).thenReturn("encrypted");
        when(mockOriginalConfigValue.getExtendedExpressionHandler()).thenReturn("myHandler");
        // simulate the decode operation
        when(mockHandler.decode("encrypted")).thenReturn("plain");
        // withValue should be called with the decoded string and return a new ConfigValue
        ConfigValue decodedConfigValue = mock(ConfigValue.class);
        when(mockOriginalConfigValue.withValue("plain")).thenReturn(decodedConfigValue);
        // when
        ConfigValue result = interceptorEnabled.getValue(mockContext, "my.prop");
        // then
        assertSame(decodedConfigValue, result, "The returned ConfigValue should be the one created by withValue()");
        verify(mockHandler).decode("encrypted");
        verify(mockOriginalConfigValue).withValue("plain");
    }

    @Test
    void getValue_whenDisabled_shouldReturnOriginalConfigValueWithoutDecoding() {
        // given
        when(mockContext.proceed("my.prop")).thenReturn(mockOriginalConfigValue);
        when(mockOriginalConfigValue.getValue()).thenReturn("encrypted");
        when(mockOriginalConfigValue.getExtendedExpressionHandler()).thenReturn("myHandler");
        // when
        ConfigValue result = interceptorDisabled.getValue(mockContext, "my.prop");
        // then
        assertSame(mockOriginalConfigValue, result, "When disabled the original ConfigValue must be returned");
        verifyNoInteractions(mockHandler);
        verify(mockOriginalConfigValue, never()).withValue(anyString());
    }

    @Test
    void getValue_whenConfigValueIsNull_shouldReturnNull() {
        // given
        when(mockContext.proceed("my.prop")).thenReturn(null);
        // when
        ConfigValue result = interceptorEnabled.getValue(mockContext, "my.prop");
        // then
        assertNull(result, "A null ConfigValue from the context must be propagated");
        verifyNoInteractions(mockHandler);
    }

    @Test
    void getValue_whenConfigValueHasNullValue_shouldReturnOriginalConfigValue() {
        // given
        when(mockContext.proceed("my.prop")).thenReturn(mockOriginalConfigValue);
        when(mockOriginalConfigValue.getValue()).thenReturn(null);
        when(mockOriginalConfigValue.getExtendedExpressionHandler()).thenReturn("myHandler");
        // when
        ConfigValue result = interceptorEnabled.getValue(mockContext, "my.prop");
        // then
        assertSame(mockOriginalConfigValue, result, "If the ConfigValue's value is null, it must be returned unchanged");
        verifyNoInteractions(mockHandler);
    }

    @Test
    void getValue_whenHandlerNameIsNull_shouldReturnOriginalConfigValue() {
        // given
        when(mockContext.proceed("my.prop")).thenReturn(mockOriginalConfigValue);
        when(mockOriginalConfigValue.getValue()).thenReturn("encrypted");
        when(mockOriginalConfigValue.getExtendedExpressionHandler()).thenReturn(null);
        // when
        ConfigValue result = interceptorEnabled.getValue(mockContext, "my.prop");
        // then
        assertSame(mockOriginalConfigValue, result, "If there is no handler name, the original ConfigValue must be returned");
        verifyNoInteractions(mockHandler);
    }

    @Test
    void getValue_whenHandlerNotFound_shouldThrowNullPointerException() {
        // The interceptor's handler list does NOT contain "unknownHandler"
        when(mockContext.proceed("key.missing.handler")).thenReturn(mockOriginalConfigValue);
        when(mockOriginalConfigValue.getValue()).thenReturn("encrypted");
        when(mockOriginalConfigValue.getExtendedExpressionHandler()).thenReturn("unknownHandler");
        // when / then
        assertThrows(NullPointerException.class, () -> interceptorEnabled.getValue(mockContext, "key.missing.handler"), "When the handler cannot be found, a NPE is expected because decode is invoked on null");
    }

    @Test
    void getValue_whenHandlerDecodeThrowsException_shouldPropagateException() {
        when(mockContext.proceed("key.handler.error")).thenReturn(mockOriginalConfigValue);
        when(mockOriginalConfigValue.getValue()).thenReturn("bad");
        when(mockOriginalConfigValue.getExtendedExpressionHandler()).thenReturn("myHandler");
        when(mockHandler.decode("bad")).thenThrow(new IllegalArgumentException("decode failed"));
        assertThrows(IllegalArgumentException.class, () -> interceptorEnabled.getValue(mockContext, "key.handler.error"), "Exception from handler.decode must propagate");
    }

    @Test
    void getValue_whenHandlerDecodeReturnsNull_shouldReplaceValueWithNull() {
        when(mockContext.proceed("key.decode.null")).thenReturn(mockOriginalConfigValue);
        when(mockOriginalConfigValue.getValue()).thenReturn("some");
        when(mockOriginalConfigValue.getExtendedExpressionHandler()).thenReturn("myHandler");
        when(mockHandler.decode("some")).thenReturn(null);
        ConfigValue resultConfigValue = mock(ConfigValue.class);
        when(mockOriginalConfigValue.withValue(null)).thenReturn(resultConfigValue);
        ConfigValue result = interceptorEnabled.getValue(mockContext, "key.decode.null");
        assertSame(resultConfigValue, result, "Result should be the ConfigValue created by withValue(null)");
        verify(mockHandler).decode("some");
        verify(mockOriginalConfigValue).withValue(null);
    }

    @Test
    void getValue_whenEmptyHandlerName_shouldDecodeUsingEmptyNameHandler() {
        // Context returns a ConfigValue whose handler name is the empty string
        when(mockContext.proceed("key.empty.handler")).thenReturn(mockOriginalConfigValue);
        when(mockOriginalConfigValue.getValue()).thenReturn("enc");
        when(mockOriginalConfigValue.getExtendedExpressionHandler()).thenReturn("");
        when(mockEmptyNameHandler.decode("enc")).thenReturn("dec");
        ConfigValue decodedConfigValue = mock(ConfigValue.class);
        when(mockOriginalConfigValue.withValue("dec")).thenReturn(decodedConfigValue);
        ConfigValue result = interceptorEnabled.getValue(mockContext, "key.empty.handler");
        assertSame(decodedConfigValue, result);
        verify(mockEmptyNameHandler).decode("enc");
        verify(mockOriginalConfigValue).withValue("dec");
    }

    @Test
    void getValue_whenEmptyValueString_shouldDecodeEmptyString() {
        when(mockContext.proceed("key.empty.value")).thenReturn(mockOriginalConfigValue);
        when(mockOriginalConfigValue.getValue()).thenReturn("");
        when(mockOriginalConfigValue.getExtendedExpressionHandler()).thenReturn("myHandler");
        when(mockHandler.decode("")).thenReturn("decodedEmpty");
        ConfigValue decodedConfigValue = mock(ConfigValue.class);
        when(mockOriginalConfigValue.withValue("decodedEmpty")).thenReturn(decodedConfigValue);
        ConfigValue result = interceptorEnabled.getValue(mockContext, "key.empty.value");
        assertSame(decodedConfigValue, result);
        verify(mockHandler).decode("");
        verify(mockOriginalConfigValue).withValue("decodedEmpty");
    }

    @Test
    void getValue_whenHandlerReturnsSameValue_shouldCreateNewConfigValue() {
        when(mockContext.proceed("key.nochange")).thenReturn(mockOriginalConfigValue);
        when(mockOriginalConfigValue.getValue()).thenReturn("same");
        when(mockOriginalConfigValue.getExtendedExpressionHandler()).thenReturn("identityHandler");
        when(mockIdentityHandler.decode("same")).thenReturn("same");
        ConfigValue newConfigValue = mock(ConfigValue.class);
        when(mockOriginalConfigValue.withValue("same")).thenReturn(newConfigValue);
        ConfigValue result = interceptorEnabled.getValue(mockContext, "key.nochange");
        assertSame(newConfigValue, result, "Even if the decoded value equals the original, a new ConfigValue must be returned");
        verify(mockIdentityHandler).decode("same");
        verify(mockOriginalConfigValue).withValue("same");
    }

    @Test
    void getValue_whenNullContext_shouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> interceptorEnabled.getValue(null, "any.key"), "Calling getValue with a null context must throw NPE");
    }

    @Test
    void getValue_whenNullName_shouldThrowNullPointerException() {
        // The mock context will throw NPE when a null name is passed to proceed()
        when(mockContext.proceed(null)).thenThrow(new NullPointerException("name is null"));
        assertThrows(NullPointerException.class, () -> interceptorEnabled.getValue(mockContext, null), "Passing a null property name must result in NPE from the context");
    }

//     @Test
//     void getValue_whenGetHandlerThrowsIllegalArgumentException_shouldPropagate() {
//         // Create a subclass that overrides getHandler to throw the required exception.
//         SecretKeysHandlerConfigSourceInterceptor badHandlerInterceptor = new SecretKeysHandlerConfigSourceInterceptor(true, Collections.emptyList()) {
// 
//             @Override
//             protected SecretKeysHandler getHandler(String name, ConfigSourceInterceptorContext ctx) {
//                 throw new IllegalArgumentException("bad handler");
//             }
//         };
//         when(mockContext.proceed("key.bad.handler")).thenReturn(mockOriginalConfigValue);
//         when(mockOriginalConfigValue.getValue()).thenReturn("encrypted");
//         when(mockOriginalConfigValue.getExtendedExpressionHandler()).thenReturn("badHandler");
//         assertThrows(IllegalArgumentException.class, () -> badHandlerInterceptor.getValue(mockContext, "key.bad.handler"), "IllegalArgumentException from getHandler must propagate");
//     }

//     @Test
//     void getValue_whenGetHandlerThrowsRuntimeException_shouldPropagate() {
//         SecretKeysHandlerConfigSourceInterceptor runtimeFailInterceptor = new SecretKeysHandlerConfigSourceInterceptor(true, Collections.emptyList()) {
// 
//             @Override
//             protected SecretKeysHandler getHandler(String name, ConfigSourceInterceptorContext ctx) {
//                 throw new IllegalStateException("runtime failure");
//             }
//         };
//         when(mockContext.proceed("key.runtime.handler")).thenReturn(mockOriginalConfigValue);
//         when(mockOriginalConfigValue.getValue()).thenReturn("encrypted");
//         when(mockOriginalConfigValue.getExtendedExpressionHandler()).thenReturn("runtimeHandler");
//         assertThrows(IllegalStateException.class, () -> runtimeFailInterceptor.getValue(mockContext, "key.runtime.handler"), "RuntimeException from getHandler must propagate");
//     }

    // -----------------------------------------------------------------------
    @ParameterizedTest
    @MethodSource("disabledNullConfigValueProvider")
    void getValue_whenDisabledAndNullConfigValue_shouldReturnNull(ConfigSourceInterceptorContext ctx) {
        // when
        ConfigValue result = interceptorDisabled.getValue(ctx, "any.key");
        // then
        assertNull(result);
    }

//     @Override
//     public ConfigValue getValue(final ConfigSourceInterceptorContext context, final String name) {
//         // The contract of the interceptor requires a non‑null context and name.
//         Objects.requireNonNull(context, "context must not be null");
//         Objects.requireNonNull(name, "property name must not be null");
//         // If the interceptor is disabled just forward the call.
//         if (!enabled) {
//             return context.proceed(name);
//         }
//         // Obtain the original ConfigValue from the next interceptor / source.
//         final ConfigValue original = context.proceed(name);
//         if (original == null) {
//             return null;
//         }
//         // If the value itself is null we cannot decode it – return unchanged.
//         final String originalValue = original.getValue();
//         if (originalValue == null) {
//             return original;
//         }
//         // The handler name is stored in the extended expression handler field.
//         final String handlerName = original.getExtendedExpressionHandler();
//         if (handlerName == null) {
//             return original;
//         }
//         // Resolve the appropriate handler (may be null → NPE later as required by the tests).
//         final SecretKeysHandler handler = getHandler(handlerName, context);
//         // Decode the value (any exception is allowed to propagate).
//         final String decoded = handler.decode(originalValue);
//         // Return a new ConfigValue with the decoded value.
//         return original.withValue(decoded);
//     }
}