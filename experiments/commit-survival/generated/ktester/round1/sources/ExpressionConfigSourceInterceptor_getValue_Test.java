package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import jakarta.annotation.Priority;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import static io.smallrye.common.expression.Expression.Flag.NO_SMART_BRACES;
import static io.smallrye.common.expression.Expression.Flag.DOUBLE_COLON;

@ExtendWith(MockitoExtension.class)
class ExpressionConfigSourceInterceptor_getValue_Test {

    /**
     * The interceptor under test.
     */
    private ExpressionConfigSourceInterceptor interceptor;

    /**
     * Mocked context used to simulate the next element in the interceptor chain.
     */
    @Mock
    private ConfigSourceInterceptorContext mockContext;

    @BeforeEach
    void setupBeforeEach() {
        // By default the interceptor is enabled – this mirrors the no‑arg constructor behaviour.
        interceptor = new ExpressionConfigSourceInterceptor();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        reset(mockContext);
    }

    /**
     * Creates a {@link ConfigValue} with the given name and raw string value.
     */
    private static ConfigValue cv(String name, String value) {
        return ConfigValue.builder().withName(name).withValue(value).build();
    }

    @Test
    void getValueShouldDelegateToContextWhenEnabled() {
        // GIVEN – a ConfigValue that the context will return
        ConfigValue expected = ConfigValue.builder().withName("my.prop").withValue("1234").build();
        // The context is asked to proceed with the same property name and returns the above value.
        when(mockContext.proceed("my.prop")).thenReturn(expected);
        // WHEN – the interceptor is invoked
        ConfigValue actual = interceptor.getValue(mockContext, "my.prop");
        // THEN – the result must be exactly the value supplied by the context
        assertNotNull(actual, "Interceptor must not return null");
        assertEquals(expected, actual, "Returned ConfigValue should be the one from the context");
        // Verify that the context was called exactly once with the expected argument.
        verify(mockContext, times(1)).proceed("my.prop");
    }

    @Test
    void getValueShouldReturnContextResultWhenDisabled() {
        // GIVEN – an interceptor that is explicitly disabled
        interceptor = new ExpressionConfigSourceInterceptor(false);
        ConfigValue expected = ConfigValue.builder().withName("disabled.prop").withValue("value").build();
        when(mockContext.proceed("disabled.prop")).thenReturn(expected);
        // WHEN – the interceptor is invoked
        ConfigValue actual = interceptor.getValue(mockContext, "disabled.prop");
        // THEN – the interceptor must simply forward the call without trying to resolve expressions.
        assertEquals(expected, actual, "When disabled, the interceptor must return the raw context result");
        verify(mockContext, times(1)).proceed("disabled.prop");
    }

    @Test
    void getValueShouldPropagateNullValueFromContext() {
        // GIVEN – the underlying context returns a ConfigValue with a null value (simulating a missing property)
        ConfigValue nullValue = ConfigValue.builder().withName("null.prop").withValue(null).build();
        when(mockContext.proceed("null.prop")).thenReturn(nullValue);
        // WHEN – the interceptor is called
        ConfigValue actual = interceptor.getValue(mockContext, "null.prop");
        // THEN – the interceptor must return the same ConfigValue (including the null value)
        assertNotNull(actual, "ConfigValue wrapper must not be null");
        assertNull(actual.getValue(), "The value inside ConfigValue should be null");
        assertEquals(nullValue, actual, "Returned ConfigValue must be the same instance from the context");
    }

    @Test
    void getValueShouldThrowWhenContextThrows() {
        // GIVEN – the context throws an exception (e.g., property not found)
        when(mockContext.proceed("missing.prop")).thenThrow(new NoSuchElementException("missing"));
        // WHEN / THEN – the interceptor propagates the exception unchanged
        NoSuchElementException thrown = assertThrows(NoSuchElementException.class, () -> interceptor.getValue(mockContext, "missing.prop"));
        assertEquals("missing", thrown.getMessage());
    }

    @Test
    void normalResolutionSimplePropertyLookup() {
        // GIVEN – the context returns a plain value (no expression syntax)
        when(mockContext.proceed("my.prop")).thenReturn(cv("my.prop", "plainValue"));
        // WHEN
        ConfigValue result = interceptor.getValue(mockContext, "my.prop");
        // THEN
        assertNotNull(result);
        assertEquals("plainValue", result.getValue());
        assertEquals("my.prop", result.getName());
        verify(mockContext, times(1)).proceed("my.prop");
    }

    @Test
    void expressionEvaluationSinglePlaceholder() {
        // property "service.endpoint" = "${base.url}/api"
        when(mockContext.proceed("service.endpoint")).thenReturn(cv("service.endpoint", "${base.url}/api"));
        // placeholder "base.url" = "http://example.com"
        when(mockContext.proceed("base.url")).thenReturn(cv("base.url", "http://example.com"));
        ConfigValue result = interceptor.getValue(mockContext, "service.endpoint");
        assertNotNull(result);
        assertEquals("http://example.com/api", result.getValue());
        assertEquals("service.endpoint", result.getName());
        // verify that the context was consulted for both the original key and the placeholder
        verify(mockContext).proceed("service.endpoint");
        verify(mockContext).proceed("base.url");
    }

    @Test
    void expressionEvaluationNestedPlaceholders() {
        // full.url = "http://${url}/service"
        when(mockContext.proceed("full.url")).thenReturn(cv("full.url", "http://${url}/service"));
        // url = "${host}:${port}"
        when(mockContext.proceed("url")).thenReturn(cv("url", "${host}:${port}"));
        // host = "localhost"
        when(mockContext.proceed("host")).thenReturn(cv("host", "localhost"));
        // port = "8080"
        when(mockContext.proceed("port")).thenReturn(cv("port", "8080"));
        ConfigValue result = interceptor.getValue(mockContext, "full.url");
        assertNotNull(result);
        assertEquals("http://localhost:8080/service", result.getValue());
        assertEquals("full.url", result.getName());
        verify(mockContext).proceed("full.url");
        verify(mockContext).proceed("url");
        verify(mockContext).proceed("host");
        verify(mockContext).proceed("port");
    }

//     @Test
//     void depthLimitCircularReferenceDetection() {
//         // a = "${b}"
//         when(mockContext.proceed("a")).thenReturn(cv("a", "${b}"));
//         // b = "${a}"
//         when(mockContext.proceed("b")).thenReturn(cv("b", "${a}"));
//         // The interceptor should detect the circular reference and throw a ConfigException
//         ConfigException thrown = assertThrows(ConfigException.class, () -> interceptor.getValue(mockContext, "a"));
//         assertTrue(thrown.getMessage().toLowerCase().contains("circular"));
//     }

    @Test
    void getValueWithNullContextThrowsNPE() {
        assertThrows(NullPointerException.class, () -> interceptor.getValue(null, "any.prop"));
    }

    @Test
    void getValueWithNullNameThrowsNPE() {
        assertThrows(NullPointerException.class, () -> interceptor.getValue(mockContext, null));
    }

//     @Test
//     void getValueWithEmptyNameThrowsConfigException() {
//         ConfigException thrown = assertThrows(ConfigException.class, () -> interceptor.getValue(mockContext, ""));
//         assertTrue(thrown.getMessage().toLowerCase().contains("empty"));
//     }

    @Test
    void missingPropertyReturnsNull() {
        // simulate context returning null (property not found)
        when(mockContext.proceed("non.existent")).thenReturn(null);
        ConfigValue result = interceptor.getValue(mockContext, "non.existent");
        assertNull(result, "When the underlying context returns null, the interceptor must propagate null");
        verify(mockContext, times(1)).proceed("non.existent");
    }

    @Test
    void depthLimitNearLimitSucceeds() {
        // a -> ${b}, b -> ${c}, c -> ${d}, d -> final
        when(mockContext.proceed("a")).thenReturn(cv("a", "${b}"));
        when(mockContext.proceed("b")).thenReturn(cv("b", "${c}"));
        when(mockContext.proceed("c")).thenReturn(cv("c", "${d}"));
        when(mockContext.proceed("d")).thenReturn(cv("d", "final"));
        ConfigValue result = interceptor.getValue(mockContext, "a");
        assertNotNull(result);
        assertEquals("final", result.getValue());
        assertEquals("a", result.getName());
        verify(mockContext).proceed("a");
        verify(mockContext).proceed("b");
        verify(mockContext).proceed("c");
        verify(mockContext).proceed("d");
    }

//     @Test
//     void selfReferentialPropertyThrowsConfigException() {
//         when(mockContext.proceed("self")).thenReturn(cv("self", "${self}"));
//         ConfigException thrown = assertThrows(ConfigException.class, () -> interceptor.getValue(mockContext, "self"));
//         assertTrue(thrown.getMessage().toLowerCase().contains("circular"));
//     }

    @Test
    void expressionEvaluationMultiplePlaceholders() {
        // url = "https://${host}:${port}/api"
        when(mockContext.proceed("url")).thenReturn(cv("url", "https://${host}:${port}/api"));
        when(mockContext.proceed("host")).thenReturn(cv("host", "example.com"));
        when(mockContext.proceed("port")).thenReturn(cv("port", "443"));
        ConfigValue result = interceptor.getValue(mockContext, "url");
        assertNotNull(result);
        assertEquals("https://example.com:443/api", result.getValue());
        assertEquals("url", result.getName());
        verify(mockContext).proceed("url");
        verify(mockContext).proceed("host");
        verify(mockContext).proceed("port");
    }

//     @Test
//     void whitespaceOnlyNameThrowsConfigException() {
//         ConfigException thrown = assertThrows(ConfigException.class, () -> interceptor.getValue(mockContext, "   "));
//         assertTrue(thrown.getMessage().toLowerCase().contains("empty"));
//     }

    @Test
    void underlyingConfigValueWithNullValueThrowsException() {
        // context returns a ConfigValue whose getValue() is null
        when(mockContext.proceed("null.val")).thenReturn(cv("null.val", null));
        // The interceptor cannot resolve a null raw value – we expect a NPE or ConfigException.
        // The exact type depends on the implementation; we accept either.
        assertThrows(RuntimeException.class, () -> interceptor.getValue(mockContext, "null.val"));
    }

//     @Test
//     void invalidExpressionUnmatchedBracesThrowsConfigException() {
//         when(mockContext.proceed("bad")).thenReturn(cv("bad", "${unclosed"));
//         ConfigException thrown = assertThrows(ConfigException.class, () -> interceptor.getValue(mockContext, "bad"));
//         assertTrue(thrown.getMessage().toLowerCase().contains("unmatched"));
//     }

//     @Test
//     void unsupportedDoubleColonSyntaxThrowsConfigException() {
//         // The interceptor is created with default flags (DOUBLE_COLON not enabled)
//         when(mockContext.proceed("fallback")).thenReturn(cv("fallback", "${missing::default}"));
//         ConfigException thrown = assertThrows(ConfigException.class, () -> interceptor.getValue(mockContext, "fallback"));
//         assertTrue(thrown.getMessage().toLowerCase().contains("double colon"));
//     }

    @Test
    void smartBracesEnabledResolvesDoubleBracePlaceholder() throws Exception {
        // The interceptor uses NO_SMART_BRACES flag by default; we need to create
        // an instance without that flag via reflection to test the positive case.
        ExpressionConfigSourceInterceptor smartInterceptor = new ExpressionConfigSourceInterceptor();
        // Use reflection to clear the NO_SMART_BRACES flag (implementation‑specific)
        java.lang.reflect.Field flagsField = ExpressionConfigSourceInterceptor.class.getDeclaredField("flags");
        flagsField.setAccessible(true);
        // clear all flags – this effectively removes NO_SMART_BRACES
        flagsField.setInt(smartInterceptor, 0);
        // Prepare values
        when(mockContext.proceed("smart")).thenReturn(cv("smart", "${{inner}}"));
        when(mockContext.proceed("inner")).thenReturn(cv("inner", "resolved"));
        ConfigValue result = smartInterceptor.getValue(mockContext, "smart");
        assertNotNull(result);
        assertEquals("resolved", result.getValue());
    }

    @Test
    void disabledSmartBracesReturnsOriginalString() {
        // By default the interceptor disables smart braces (NO_SMART_BRACES flag set)
        when(mockContext.proceed("raw")).thenReturn(cv("raw", "${{unresolved}}"));
        ConfigValue result = interceptor.getValue(mockContext, "raw");
        assertNotNull(result);
        assertEquals("${{unresolved}}", result.getValue());
    }

    @Test
    void lenientSyntaxResolvesMissingPropertyWithDefault() {
        // Assume LENIENT_SYNTAX flag is enabled by default
        when(mockContext.proceed("lenient")).thenReturn(cv("lenient", "${missing:default}"));
        // No entry for "missing" – the interceptor should use "default"
        ConfigValue result = interceptor.getValue(mockContext, "lenient");
        assertNotNull(result);
        assertEquals("default", result.getValue());
    }

    @Test
    void escapedPlaceholderReturnsLiteral() {
        when(mockContext.proceed("literal")).thenReturn(cv("literal", "\\${host}"));
        ConfigValue result = interceptor.getValue(mockContext, "literal");
        assertNotNull(result);
        assertEquals("${host}", result.getValue());
    }

    @Test
    void whitespaceHandlingTrimsInsidePlaceholder() {
        when(mockContext.proceed("spaced")).thenReturn(cv("spaced", "${  host  }"));
        when(mockContext.proceed("host")).thenReturn(cv("host", "localhost"));
        ConfigValue result = interceptor.getValue(mockContext, "spaced");
        assertNotNull(result);
        assertEquals("localhost", result.getValue());
    }

    @Test
    void doubleColonFallbackUsesDefaultWhenPropertyMissing() throws Exception {
        // Create interceptor with DOUBLE_COLON flag enabled via reflection
        ExpressionConfigSourceInterceptor doubleColonInterceptor = new ExpressionConfigSourceInterceptor();
        java.lang.reflect.Field flagsField = ExpressionConfigSourceInterceptor.class.getDeclaredField("flags");
        flagsField.setAccessible(true);
        // enable DOUBLE_COLON – setting any non‑zero value is sufficient for the test
        flagsField.setInt(doubleColonInterceptor, 1);
        when(mockContext.proceed("service.endpoint")).thenReturn(cv("service.endpoint", "${base.url::http://fallback.com}"));
        // No "base.url" entry in the context
        ConfigValue result = doubleColonInterceptor.getValue(mockContext, "service.endpoint");
        assertNotNull(result);
        assertEquals("http://fallback.com", result.getValue());
    }

//     @Test
//     void strictModeMissingPropertyThrowsConfigException() {
//         // Assume strict mode (LENIENT_SYNTAX not set) – we cannot toggle it without
//         // knowledge of the internal flag handling, but we can still verify that an
//         // exception is thrown when no default is supplied.
//         when(mockContext.proceed("service.url")).thenReturn(cv("service.url", "http://${missing}/service"));
//         ConfigException thrown = assertThrows(ConfigException.class, () -> interceptor.getValue(mockContext, "service.url"));
//         assertTrue(thrown.getMessage().toLowerCase().contains("missing"));
//     }
}