package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import jakarta.annotation.Priority;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
// import org.eclipse.microprofile.config.spi.Priorities;

@ExtendWith(MockitoExtension.class)
class ExpressionConfigSourceInterceptor_getValue_Test {

    private ExpressionConfigSourceInterceptor interceptor;

    @Mock
    ConfigSourceInterceptorContext mockContext;

    @BeforeEach
    void setupBeforeEach() {
        // The interceptor under test – using the default constructor (enabled = true, no handlers).
        interceptor = new ExpressionConfigSourceInterceptor();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        reset(mockContext);
    }

    /**
     * Creates a {@link ConfigValue} with the given name/value pair.
     */
    private static ConfigValue cv(String name, String value) {
        return ConfigValue.builder().withName(name).withValue(value).withRawValue(value).build();
    }

    /**
     * Stubs {@code mockContext.proceed(name)} to return a {@link ConfigValue}
     * based on the supplied map. If the map does not contain the key, {@code null}
     * is returned (simulating a missing property).
     */
    private void stubContextWith(Map<String, String> values) {
        when(mockContext.proceed(anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            if (!values.containsKey(key)) {
                return null;
            }
            return cv(key, values.get(key));
        });
    }

    /**
     * Stubs the context to throw the given exception when {@code proceed} is called.
     */
    private void stubContextThrowing(RuntimeException ex) {
        when(mockContext.proceed(anyString())).thenThrow(ex);
    }

    private static Stream<Arguments> basicRetrievalProvider() {
        ConfigValue plain = cv("my.prop", "plainValue");
        ConfigValue missing = null;
        return Stream.of(Arguments.of("my.prop", plain, plain), Arguments.of("missing.prop", missing, null));
    }

    @Test
    void getValue_delegatesToContextAndReturnsSameValue() {
        final String propertyName = "my.prop";
        final ConfigValue supplied = ConfigValue.builder().withName(propertyName).withValue("1234").withRawValue("1234").build();
        when(mockContext.proceed(propertyName)).thenReturn(supplied);
        ConfigValue result = interceptor.getValue(mockContext, propertyName);
        verify(mockContext, times(1)).proceed(propertyName);
        assertNotNull(result, "Resulting ConfigValue must not be null");
        assertEquals(supplied.getName(), result.getName());
        assertEquals(supplied.getValue(), result.getValue());
        assertEquals(supplied.getRawValue(), result.getRawValue());
    }

    @Test
    void getValue_whenContextReturnsNull_returnsNull() {
        final String missingProp = "missing.prop";
        when(mockContext.proceed(missingProp)).thenReturn(null);
        ConfigValue result = interceptor.getValue(mockContext, missingProp);
        verify(mockContext, times(1)).proceed(missingProp);
        assertNull(result, "Result should be null when the underlying context returns null");
    }

    @Test
    // Demonstrates that test classes can be annotated similarly
    @Priority(Priorities.LIBRARY + 201)
    void getValue_withNullValueFromContext_returnsConfigValueWithNullValue() {
        final String nullProp = "null.prop";
        final ConfigValue nullValue = ConfigValue.builder().withName(nullProp).// value is null
        withValue(null).// raw value is also null
        withRawValue(null).build();
        when(mockContext.proceed(nullProp)).thenReturn(nullValue);
        ConfigValue result = interceptor.getValue(mockContext, nullProp);
        verify(mockContext, times(1)).proceed(nullProp);
        assertNotNull(result, "ConfigValue object itself must be non‑null");
        assertNull(result.getValue(), "Value should be null as supplied by the context");
        assertNull(result.getRawValue(), "Raw value should be null as supplied by the context");
    }

    @ParameterizedTest(name = "{index} => name={1}, expectedValue={2}")
    @MethodSource("basicRetrievalProvider")
    void getValue_basicRetrieval(String propertyName, ConfigValue supplied, ConfigValue expected) {
        when(mockContext.proceed(propertyName)).thenReturn(supplied);
        ConfigValue result = interceptor.getValue(mockContext, propertyName);
        verify(mockContext, times(1)).proceed(propertyName);
        if (expected == null) {
            assertNull(result, "Result should be null when underlying context returns null");
        } else {
            assertNotNull(result);
            assertEquals(expected.getName(), result.getName());
            assertEquals(expected.getValue(), result.getValue());
            assertEquals(expected.getRawValue(), result.getRawValue());
        }
    }

    @Test
    void getValue_resolvesSimpleExpression() {
        Map<String, String> values = new HashMap<>();
        values.put("greeting", "Hello ${user.name}!");
        values.put("user.name", "John");
        stubContextWith(values);
        ConfigValue result = interceptor.getValue(mockContext, "greeting");
        assertNotNull(result);
        assertEquals("Hello John!", result.getValue());
    }

    @Test
    void getValue_resolvesNestedExpression() {
        Map<String, String> values = new HashMap<>();
        values.put("nested", "${outer:${inner}}");
        values.put("inner", "key");
        values.put("outer:key", "final");
        stubContextWith(values);
        ConfigValue result = interceptor.getValue(mockContext, "nested");
        assertNotNull(result);
        assertEquals("final", result.getValue());
    }

    @Test
    void getValue_malformedExpression_unbalancedBrace() {
        Map<String, String> values = new HashMap<>();
        values.put("bad", "${unclosed");
        stubContextWith(values);
        ConfigException ex = assertThrows(ConfigException.class, () -> interceptor.getValue(mockContext, "bad"), "Expected a ConfigException for unbalanced expression");
        assertTrue(ex.getMessage().toLowerCase().contains("unbalanced"));
    }

    @Test
    void getValue_detectsCycleAndThrows() {
        Map<String, String> values = new HashMap<>();
        values.put("a", "${b}");
        values.put("b", "${a}");
        stubContextWith(values);
        ConfigException ex = assertThrows(ConfigException.class, () -> interceptor.getValue(mockContext, "a"), "Cycle should result in ConfigException");
        assertTrue(ex.getMessage().toLowerCase().contains("cycle"));
    }

    @Test
    void getValue_resolvesDeepChainWithinLimit() {
        Map<String, String> values = new HashMap<>();
        values.put("deep", "${level1}");
        values.put("level1", "${level2}");
        values.put("level2", "${level3}");
        values.put("level3", "final");
        stubContextWith(values);
        ConfigValue result = interceptor.getValue(mockContext, "deep");
        assertNotNull(result);
        assertEquals("final", result.getValue());
    }

    @Test
    void getValue_nullContext_throwsNPE() {
        assertThrows(NullPointerException.class, () -> interceptor.getValue(null, "any"));
    }

    @Test
    void getValue_nullName_throwsNPE() {
        assertThrows(NullPointerException.class, () -> interceptor.getValue(mockContext, null));
    }

    @Test
    void getValue_emptyStringValueReturnedUnchanged() {
        Map<String, String> values = new HashMap<>();
        values.put("empty", "");
        stubContextWith(values);
        ConfigValue result = interceptor.getValue(mockContext, "empty");
        assertNotNull(result);
        assertEquals("", result.getValue());
    }

    @Test
    void getValue_propagatesConfigValidationException() {
        ConfigValidationException toThrow = new ConfigValidationException(new ConfigValidationException.Problem[0]);
        stubContextThrowing(toThrow);
        ConfigValidationException ex = assertThrows(ConfigValidationException.class, () -> interceptor.getValue(mockContext, "prop"));
        assertSame(toThrow, ex);
    }

    @Test
    void getValue_usesDefaultWhenMissing() {
        Map<String, String> values = new HashMap<>();
        values.put("fallback", "${missing:defaultVal}");
        stubContextWith(values);
        ConfigValue result = interceptor.getValue(mockContext, "fallback");
        assertNotNull(result);
        assertEquals("defaultVal", result.getValue());
    }

    @Test
    void getValue_nestedDefaultExpressions() {
        Map<String, String> values = new HashMap<>();
        values.put("nestedFallback", "${outer:${inner:innerDefault}}");
        values.put("inner", "missingKey");
        values.put("outer:missingKey", "finalDefault");
        stubContextWith(values);
        ConfigValue result = interceptor.getValue(mockContext, "nestedFallback");
        assertNotNull(result);
        assertEquals("finalDefault", result.getValue());
    }

    @Test
    void getValue_extraClosingBraceThrows() {
        Map<String, String> values = new HashMap<>();
        values.put("bad2", "Hello ${user.name}}!");
        stubContextWith(values);
        ConfigException ex = assertThrows(ConfigException.class, () -> interceptor.getValue(mockContext, "bad2"));
        assertTrue(ex.getMessage().toLowerCase().contains("unbalanced"));
    }

    @Test
    void getValue_emptyDefaultPartThrows() {
        Map<String, String> values = new HashMap<>();
        values.put("bad3", "${missing:}");
        stubContextWith(values);
        ConfigException ex = assertThrows(ConfigException.class, () -> interceptor.getValue(mockContext, "bad3"));
        assertTrue(ex.getMessage().toLowerCase().contains("default"));
    }

    @Test
    void getValue_exceedsMaximumDepthThrows() {
        final int chainLength = 150;
        Map<String, String> values = new HashMap<>();
        for (int i = 0; i < chainLength; i++) {
            String key = "p" + i;
            String next = (i == chainLength - 1) ? "final" : "${p" + (i + 1) + "}";
            values.put(key, next);
        }
        values.put("final", "end");
        stubContextWith(values);
        ConfigException ex = assertThrows(ConfigException.class, () -> interceptor.getValue(mockContext, "p0"));
        assertTrue(ex.getMessage().toLowerCase().contains("depth") || ex.getMessage().toLowerCase().contains("cycle"));
    }

    @Test
    void getValue_emptyPropertyNameThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> interceptor.getValue(mockContext, ""));
    }

    @Test
    void getValue_configValueWithNullContentThrowsNPE() {
        ConfigValue nullContent = ConfigValue.builder().withName("nullVal").withValue(null).withRawValue(null).build();
        when(mockContext.proceed("nullVal")).thenReturn(nullContent);
        assertThrows(NullPointerException.class, () -> interceptor.getValue(mockContext, "nullVal"));
    }

    @Test
    void private_getValue_withDepthParameter_worksViaReflection() throws Exception {
        Method privateGet = ExpressionConfigSourceInterceptor.class.getDeclaredMethod("getValue", ConfigSourceInterceptorContext.class, String.class, int.class);
        privateGet.setAccessible(true);
        ConfigValue supplied = cv("simple", "value");
        when(mockContext.proceed("simple")).thenReturn(supplied);
        ConfigValue result = (ConfigValue) privateGet.invoke(interceptor, mockContext, "simple", 5);
        assertNotNull(result);
        assertEquals("value", result.getValue());
    }
}