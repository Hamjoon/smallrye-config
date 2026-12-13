package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Function;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class FallbackConfigSourceInterceptor_getValue_Test {

    @Mock
    ConfigSourceInterceptorContext // mocked context used in all tests
    context;

    @BeforeEach
    void setupBeforeEach() {
        // Mockito @Mock fields are initialised automatically by the extension
        // Reset any previous interactions just in case
        Mockito.reset(context);
    }

    /**
     * Helper to create a simple {@link ConfigValue} instance.
     */
    private static ConfigValue cv(String name, String value, int ordinal) {
        return ConfigValue.builder().withName(name).withValue(value).withConfigSourceName("source-" + ordinal).withConfigSourceOrdinal(ordinal).build();
    }

    private static Stream<Arguments> higherOrdinalScenarios() {
        return Stream.of(// original higher
        Arguments.of("service.port", "svc.port", cv("service.port", "8080", 300), cv("svc.port", "80", 200), // expect original
        true), // fallback higher
        Arguments.of("db.timeout", "database.timeout", cv("db.timeout", "30s", 100), cv("database.timeout", "60s", 250), // expect fallback (renamed)
        false));
    }

    @Test
    @DisplayName("When mapping returns the same name, the original value is returned")
    void testSameNameMapping() {
        // given
        String key = "sameKey";
        ConfigValue original = cv(key, "value1", 200);
        // identity mapping
        Function<String, String> mapping = k -> k;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);
        when(context.proceed(key)).thenReturn(original);
        // when
        ConfigValue result = interceptor.getValue(context, key);
        // then
        assertSame(original, result, "Result should be the original ConfigValue when mapping does not change the key");
        verify(context, times(1)).proceed(key);
        verifyNoMoreInteractions(context);
    }

    @Test
    @DisplayName("Both values present, original has higher ordinal – original is returned")
    void testBothPresentOriginalHigherOrdinal() {
        // given
        String key = "key";
        String fallbackKey = "fallbackKey";
        // higher ordinal
        ConfigValue original = cv(key, "orig", 300);
        ConfigValue fallback = cv(fallbackKey, "fallback", 100);
        Function<String, String> mapping = k -> fallbackKey;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);
        when(context.proceed(key)).thenReturn(original);
        when(context.proceed(fallbackKey)).thenReturn(fallback);
        // when
        ConfigValue result = interceptor.getValue(context, key);
        // then
        assertSame(original, result, "Original ConfigValue should win because of higher source ordinal");
        verify(context).proceed(key);
        verify(context).proceed(fallbackKey);
        verifyNoMoreInteractions(context);
    }

    @Test
    @DisplayName("Both values present, fallback has higher ordinal – fallback (renamed) is returned")
    void testBothPresentFallbackHigherOrdinal() {
        // given
        String key = "key";
        String fallbackKey = "fallbackKey";
        // lower ordinal
        ConfigValue original = cv(key, "orig", 100);
        ConfigValue fallback = cv(fallbackKey, "fallback", 300);
        Function<String, String> mapping = k -> fallbackKey;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);
        when(context.proceed(key)).thenReturn(original);
        when(context.proceed(fallbackKey)).thenReturn(fallback);
        // when
        ConfigValue result = interceptor.getValue(context, key);
        // then
        assertNotNull(result, "Result must not be null");
        assertEquals(key, result.getName(), "Result name must be the original key");
        assertEquals(fallback.getValue(), result.getValue(), "Result value must come from the fallback source");
        assertEquals(fallback.getConfigSourceName(), result.getConfigSourceName(), "Result source name must be that of the fallback");
        assertEquals(fallback.getConfigSourceOrdinal(), result.getConfigSourceOrdinal(), "Result source ordinal must be that of the fallback");
        verify(context).proceed(key);
        verify(context).proceed(fallbackKey);
        verifyNoMoreInteractions(context);
    }

    @Test
    @DisplayName("Only original value present – original is returned")
    void testOnlyOriginalPresent() {
        // given
        String key = "cache.size";
        String fallbackKey = "c.size";
        ConfigValue original = cv(key, "1024", 150);
        Function<String, String> mapping = k -> fallbackKey;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);
        when(context.proceed(key)).thenReturn(original);
        when(context.proceed(fallbackKey)).thenReturn(null);
        // when
        ConfigValue result = interceptor.getValue(context, key);
        // then
        assertSame(original, result, "When fallback is null, the original ConfigValue must be returned");
        verify(context).proceed(key);
        verify(context).proceed(fallbackKey);
        verifyNoMoreInteractions(context);
    }

    @Test
    @DisplayName("Only fallback value present – fallback (renamed) is returned")
    void testOnlyFallbackPresent() {
        // given
        String key = "key";
        String fallbackKey = "fallbackKey";
        ConfigValue fallback = cv(fallbackKey, "fallback", 200);
        Function<String, String> mapping = k -> fallbackKey;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);
        when(context.proceed(key)).thenReturn(null);
        when(context.proceed(fallbackKey)).thenReturn(fallback);
        // when
        ConfigValue result = interceptor.getValue(context, key);
        // then
        assertNotNull(result);
        assertEquals(key, result.getName(), "Result name must be the original key");
        assertEquals(fallback.getValue(), result.getValue(), "Result value must be taken from fallback");
        assertEquals(fallback.getConfigSourceName(), result.getConfigSourceName(), "Result source name must be that of the fallback");
        assertEquals(fallback.getConfigSourceOrdinal(), result.getConfigSourceOrdinal(), "Result source ordinal must be that of the fallback");
        verify(context).proceed(key);
        verify(context).proceed(fallbackKey);
        verifyNoMoreInteractions(context);
    }

    @Test
    @DisplayName("Both original and fallback are null – result is null")
    void testBothNull() {
        // given
        String key = "key";
        String fallbackKey = "fallbackKey";
        Function<String, String> mapping = k -> fallbackKey;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);
        when(context.proceed(key)).thenReturn(null);
        when(context.proceed(fallbackKey)).thenReturn(null);
        // when
        ConfigValue result = interceptor.getValue(context, key);
        // then
        assertNull(result, "When both values are null the method must return null");
        verify(context).proceed(key);
        verify(context).proceed(fallbackKey);
        verifyNoMoreInteractions(context);
    }

    @Test
    @DisplayName("Identity mapping – original ConfigValue is returned")
    void testIdentityMappingReturnsOriginal() {
        // given
        String key = "app.timeout";
        ConfigValue original = cv(key, "30s", 200);
        // identity mapping
        Function<String, String> mapping = Function.identity();
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);
        when(context.proceed(key)).thenReturn(original);
        // when
        ConfigValue result = interceptor.getValue(context, key);
        // then
        assertSame(original, result, "When mapping returns the same key, the original ConfigValue must be returned");
        verify(context, times(1)).proceed(key);
        verifyNoMoreInteractions(context);
    }

    @Test
    @DisplayName("Higher ordinal wins – original has higher ordinal")
    void testHigherOrdinalOriginalWins() {
        // given
        String key = "service.port";
        String fallbackKey = "svc.port";
        // higher ordinal
        ConfigValue original = cv(key, "8080", 300);
        ConfigValue fallback = cv(fallbackKey, "80", 200);
        Function<String, String> mapping = k -> fallbackKey;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);
        when(context.proceed(key)).thenReturn(original);
        when(context.proceed(fallbackKey)).thenReturn(fallback);
        // when
        ConfigValue result = interceptor.getValue(context, key);
        // then
        assertSame(original, result, "Original should win because its source ordinal is higher");
        verify(context).proceed(key);
        verify(context).proceed(fallbackKey);
        verifyNoMoreInteractions(context);
    }

    @Test
    @DisplayName("Higher ordinal wins – fallback has higher ordinal (renamed)")
    void testHigherOrdinalFallbackWins() {
        // given
        String key = "db.timeout";
        String fallbackKey = "database.timeout";
        // lower ordinal
        ConfigValue original = cv(key, "30s", 100);
        ConfigValue fallback = cv(fallbackKey, "60s", 250);
        Function<String, String> mapping = k -> fallbackKey;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);
        when(context.proceed(key)).thenReturn(original);
        when(context.proceed(fallbackKey)).thenReturn(fallback);
        // when
        ConfigValue result = interceptor.getValue(context, key);
        // then
        assertNotNull(result);
        assertEquals(key, result.getName(), "Result must be renamed to the original key");
        assertEquals(fallback.getValue(), result.getValue(), "Value must come from the higher‑ordinal fallback");
        assertEquals(fallback.getConfigSourceName(), result.getConfigSourceName());
        assertEquals(fallback.getConfigSourceOrdinal(), result.getConfigSourceOrdinal());
        verify(context).proceed(key);
        verify(context).proceed(fallbackKey);
        verifyNoMoreInteractions(context);
    }

    @Test
    @DisplayName("Both original and fallback missing – result is null")
    void testBothMissing() {
        // given
        String key = "non.existent";
        String fallbackKey = "also.missing";
        Function<String, String> mapping = k -> fallbackKey;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);
        when(context.proceed(key)).thenReturn(null);
        when(context.proceed(fallbackKey)).thenReturn(null);
        // when
        ConfigValue result = interceptor.getValue(context, key);
        // then
        assertNull(result, "When both lookups return null the interceptor must return null");
        verify(context).proceed(key);
        verify(context).proceed(fallbackKey);
        verifyNoMoreInteractions(context);
    }

    @Test
    @DisplayName("Mapping returns empty string – fallback with empty key is used")
    void testMappingReturnsEmptyString() {
        // given
        String key = "app.host";
        String emptyKey = "";
        ConfigValue original = cv(key, "localhost", 100);
        // higher ordinal
        ConfigValue fallback = cv(emptyKey, "127.0.0.1", 150);
        // returns empty string
        Function<String, String> mapping = k -> "";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);
        when(context.proceed(key)).thenReturn(original);
        when(context.proceed(emptyKey)).thenReturn(fallback);
        // when
        ConfigValue result = interceptor.getValue(context, key);
        // then
        assertNotNull(result);
        assertEquals(key, result.getName(), "Result must be renamed back to the original key");
        assertEquals(fallback.getValue(), result.getValue());
        assertEquals(fallback.getConfigSourceName(), result.getConfigSourceName());
        assertEquals(fallback.getConfigSourceOrdinal(), result.getConfigSourceOrdinal());
        verify(context).proceed(key);
        verify(context).proceed(emptyKey);
        verifyNoMoreInteractions(context);
    }

    @Test
    @DisplayName("Equal ordinals – original is preferred")
    void testEqualOrdinalsPreferOriginal() {
        // given
        String key = "log.level";
        String fallbackKey = "logging.level";
        ConfigValue original = cv(key, "INFO", 200);
        // same ordinal
        ConfigValue fallback = cv(fallbackKey, "DEBUG", 200);
        Function<String, String> mapping = k -> fallbackKey;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);
        when(context.proceed(key)).thenReturn(original);
        when(context.proceed(fallbackKey)).thenReturn(fallback);
        // when
        ConfigValue result = interceptor.getValue(context, key);
        // then
        assertSame(original, result, "When ordinals are equal the original ConfigValue must be chosen");
        verify(context).proceed(key);
        verify(context).proceed(fallbackKey);
        verifyNoMoreInteractions(context);
    }

    @Test
    @DisplayName("Null context – NullPointerException is thrown")
    void testNullContextThrowsNPE() {
        // given
        String key = "any.key";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(Function.identity());
        // when / then
        assertThrows(NullPointerException.class, () -> interceptor.getValue(null, key), "Passing a null ConfigSourceInterceptorContext must result in NPE");
    }

    @ParameterizedTest(name = "[{index}] original={0}, fallback={1}, expectOriginal={5}")
    @MethodSource("higherOrdinalScenarios")
    @DisplayName("Parameterized higher‑ordinal scenarios")
    void testHigherOrdinalParameterized(String key, String fallbackKey, ConfigValue original, ConfigValue fallback, boolean expectOriginal) {
        Function<String, String> mapping = k -> fallbackKey;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);
        when(context.proceed(key)).thenReturn(original);
        when(context.proceed(fallbackKey)).thenReturn(fallback);
        ConfigValue result = interceptor.getValue(context, key);
        if (expectOriginal) {
            assertSame(original, result, "Original should win when it has the higher ordinal");
        } else {
            assertNotNull(result);
            assertEquals(key, result.getName(), "Result must be renamed to the original key");
            assertEquals(fallback.getValue(), result.getValue());
            assertEquals(fallback.getConfigSourceName(), result.getConfigSourceName());
            assertEquals(fallback.getConfigSourceOrdinal(), result.getConfigSourceOrdinal());
        }
        verify(context).proceed(key);
        verify(context).proceed(fallbackKey);
        verifyNoMoreInteractions(context);
    }
}