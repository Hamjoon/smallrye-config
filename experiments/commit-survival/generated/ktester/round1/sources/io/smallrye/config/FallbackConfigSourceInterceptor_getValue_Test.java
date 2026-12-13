package io.smallrye.config;

import java.util.function.Function;
import java.lang.reflect.Field;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FallbackConfigSourceInterceptor_getValue_Test {

//     @Mock
    ConfigSourceInterceptorContext contextMock;

    // The interceptor under test – created per test to use the appropriate mapping function
    FallbackConfigSourceInterceptor interceptor;

    @BeforeEach
    void beforeEach() {
        // a clean interceptor for every test – use identity mapping as the default
        interceptor = new FallbackConfigSourceInterceptor(Function.identity());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference
        Mockito.clearInvocations(contextMock);
    }

    /* --------------------------------------------------------------------- *
     *  Helper to inject a mapping function into the interceptor via reflection
     * --------------------------------------------------------------------- */
    private void injectMapping(Function<String, String> mapping) {
        try {
            Field f = AbstractMappingConfigSourceInterceptor.class.getDeclaredField("mapping");
            f.setAccessible(true);
            f.set(interceptor, mapping);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * When the mapping function returns the same name, the interceptor must simply return the value
     * obtained from the original context without invoking a fallback lookup.
     */
    @Test
    void getValue_mappingReturnsSameName_returnsPrimaryValue() {
        // given
        String name = "my.prop";
        ConfigValue primary = mock(ConfigValue.class);
        when(contextMock.proceed(name)).thenReturn(primary);
        // identity mapping – no fallback
        interceptor = new FallbackConfigSourceInterceptor(Function.identity());
        // when
        ConfigValue result = interceptor.getValue(contextMock, name);
        // then
        assertSame(primary, result, "Result should be the primary ConfigValue when mapping is identity");
        // verify that the fallback lookup was never performed
        verify(contextMock, never()).proceed("anyOther");
    }

    /**
     * Mapping returns a different name; primary source returns a value, fallback returns {@code null}.
     * The interceptor must return the primary value.
     */
    @Test
    void getValue_primaryExists_fallbackNull_returnsPrimary() {
        // given
        String name = "my.prop";
        String fallbackName = "my.prop.fallback";
        ConfigValue primary = mock(ConfigValue.class);
        ConfigValue fallback = null;
        when(contextMock.proceed(name)).thenReturn(primary);
        when(contextMock.proceed(fallbackName)).thenReturn(fallback);
        interceptor = new FallbackConfigSourceInterceptor(n -> fallbackName);
        // when
        ConfigValue result = interceptor.getValue(contextMock, name);
        // then
        assertSame(primary, result, "Result should be the primary ConfigValue when fallback is null");
        verify(contextMock).proceed(name);
        verify(contextMock).proceed(fallbackName);
    }

    /**
     * Mapping returns a different name; primary source returns {@code null}, fallback returns a value.
     * The interceptor must return the fallback value.
     */
    @Test
    void getValue_primaryNull_fallbackExists_returnsFallback() {
        // given
        String name = "my.prop";
        String fallbackName = "my.prop.fallback";
        ConfigValue primary = null;
        ConfigValue fallback = mock(ConfigValue.class);
        when(contextMock.proceed(name)).thenReturn(primary);
        when(contextMock.proceed(fallbackName)).thenReturn(fallback);
        interceptor = new FallbackConfigSourceInterceptor(n -> fallbackName);
        // when
        ConfigValue result = interceptor.getValue(contextMock, name);
        // then
        assertSame(fallback, result, "Result should be the fallback ConfigValue when primary is null");
        verify(contextMock).proceed(name);
        verify(contextMock).proceed(fallbackName);
    }

    /**
     * Both primary and fallback values are present and the static comparator prefers the primary value.
     */
    @Test
    void getValue_bothExist_comparatorPrefersPrimary_returnsPrimary() {
        // given
        String name = "my.prop";
        String fallbackName = "my.prop.fallback";
        ConfigValue primary = mock(ConfigValue.class);
        ConfigValue fallback = mock(ConfigValue.class);
        when(contextMock.proceed(name)).thenReturn(primary);
        when(contextMock.proceed(fallbackName)).thenReturn(fallback);
        interceptor = new FallbackConfigSourceInterceptor(n -> fallbackName);
        // Mock the static comparator to return a positive number (primary wins)
        try (MockedStatic<ConfigValue> mocked = mockStatic(ConfigValue.class)) {
            mocked.when(() -> ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(primary, fallback)).thenReturn(1);
            // when
            ConfigValue result = interceptor.getValue(contextMock, name);
            // then
            assertSame(primary, result, "Result should be the primary ConfigValue when comparator prefers it");
        }
        verify(contextMock).proceed(name);
        verify(contextMock).proceed(fallbackName);
    }

    /**
     * Both primary and fallback values are present and the static comparator prefers the fallback value.
     */
    @Test
    void getValue_bothExist_comparatorPrefersFallback_returnsFallback() {
        // given
        String name = "my.prop";
        String fallbackName = "my.prop.fallback";
        ConfigValue primary = mock(ConfigValue.class);
        ConfigValue fallback = mock(ConfigValue.class);
        when(contextMock.proceed(name)).thenReturn(primary);
        when(contextMock.proceed(fallbackName)).thenReturn(fallback);
        interceptor = new FallbackConfigSourceInterceptor(n -> fallbackName);
        // Mock the static comparator to return a negative number (fallback wins)
        try (MockedStatic<ConfigValue> mocked = mockStatic(ConfigValue.class)) {
            mocked.when(() -> ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(primary, fallback)).thenReturn(-1);
            // when
            ConfigValue result = interceptor.getValue(contextMock, name);
            // then
            assertSame(fallback, result, "Result should be the fallback ConfigValue when comparator prefers it");
        }
        verify(contextMock).proceed(name);
        verify(contextMock).proceed(fallbackName);
    }

    /* --------------------------------------------------------------------- *
     *  1. Both look‑ups return null → result must be null
     * --------------------------------------------------------------------- */
    @Test
    void BothValuesNull_returnsNull() {
        // given
        String name = "missing.prop";
        when(contextMock.proceed(name)).thenReturn(null);
        when(contextMock.proceed("fallback.missing.prop")).thenReturn(null);
        injectMapping(n -> "fallback." + n);
        // when
        ConfigValue result = interceptor.getValue(contextMock, name);
        // then
        assertNull(result, "When both primary and fallback are null the interceptor must return null");
        verify(contextMock).proceed(name);
        verify(contextMock).proceed("fallback.missing.prop");
    }

    /* --------------------------------------------------------------------- *
     *  2. Identity mapping – primary non‑null, fallback (never called) null
     * --------------------------------------------------------------------- */
    @Test
    void IdentityMappingOriginalNonNullFallbackNull_returnsPrimary() {
        String name = "app.timeout";
        ConfigValue primary = mock(ConfigValue.class);
        when(contextMock.proceed(name)).thenReturn(primary);
        // identity mapping
        injectMapping(Function.identity());
        ConfigValue result = interceptor.getValue(contextMock, name);
        assertSame(primary, result, "Identity mapping with a non‑null primary must return the primary");
        // only the first call is made; second is never invoked
        verify(contextMock, never()).proceed(anyString());
        verify(contextMock).proceed(name);
    }

    /* --------------------------------------------------------------------- *
     *  3. Identity mapping – primary null, fallback (never called) non‑null
     * --------------------------------------------------------------------- */
    @Test
    void IdentityMappingOriginalNullFallbackNonNull_returnsNull_dueToShortCircuit() {
        // According to the implementation, when name.equals(map) the method returns the
        // result of the *primary* lookup without invoking a fallback. Hence the expected
        // value is null even though a fallback value exists.
        String name = "service.port";
        ConfigValue fallback = mock(ConfigValue.class);
        when(contextMock.proceed(name)).thenReturn(null);
        // The fallback would be returned if the mapping were different, but it is never called.
        injectMapping(Function.identity());
        ConfigValue result = interceptor.getValue(contextMock, name);
        assertNull(result, "Identity mapping short‑circuits; a null primary must be returned");
        verify(contextMock).proceed(name);
        // no second call
        verify(contextMock, never()).proceed(anyString());
    }

    /* --------------------------------------------------------------------- *
     *  4. Different‑key mapping – comparator prefers primary
     * --------------------------------------------------------------------- */
    @Test
    void MappingDifferentKeyOriginalHigherOrdinal_returnsPrimary() {
        String name = "db.url";
        String fallbackName = "db.url.fallback";
        ConfigValue primary = mock(ConfigValue.class);
        ConfigValue fallback = mock(ConfigValue.class);
        when(contextMock.proceed(name)).thenReturn(primary);
        when(contextMock.proceed(fallbackName)).thenReturn(fallback);
        injectMapping(n -> fallbackName);
        try (MockedStatic<ConfigValue> mocked = mockStatic(ConfigValue.class)) {
            mocked.when(() -> ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(primary, fallback)).thenReturn(5);
            ConfigValue result = interceptor.getValue(contextMock, name);
            assertSame(primary, result, "Comparator prefers primary, so it must be returned");
        }
        verify(contextMock).proceed(name);
        verify(contextMock).proceed(fallbackName);
    }

    /* --------------------------------------------------------------------- *
     *  5. Different‑key mapping – comparator prefers fallback
     * --------------------------------------------------------------------- */
    @Test
    void MappingDifferentKeyFallbackHigherOrdinal_returnsFallback() {
        String name = "cache.size";
        String fallbackName = "cache.size.fallback";
        ConfigValue primary = mock(ConfigValue.class);
        ConfigValue fallback = mock(ConfigValue.class);
        when(contextMock.proceed(name)).thenReturn(primary);
        when(contextMock.proceed(fallbackName)).thenReturn(fallback);
        injectMapping(n -> fallbackName);
        try (MockedStatic<ConfigValue> mocked = mockStatic(ConfigValue.class)) {
            mocked.when(() -> ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(primary, fallback)).thenReturn(-3);
            ConfigValue result = interceptor.getValue(contextMock, name);
            assertSame(fallback, result, "Comparator prefers fallback, so it must be returned");
        }
        verify(contextMock).proceed(name);
        verify(contextMock).proceed(fallbackName);
    }

    /* --------------------------------------------------------------------- *
     *  6. Different‑key mapping – comparator returns zero (equal ordinal)
     * --------------------------------------------------------------------- */
    @Test
    void MappingDifferentKeyEqualOrdinal_returnsPrimaryOnEquality() {
        String name = "feature.enabled";
        String fallbackName = "feature.enabled.fallback";
        ConfigValue primary = mock(ConfigValue.class);
        ConfigValue fallback = mock(ConfigValue.class);
        when(contextMock.proceed(name)).thenReturn(primary);
        when(contextMock.proceed(fallbackName)).thenReturn(fallback);
        injectMapping(n -> fallbackName);
        try (MockedStatic<ConfigValue> mocked = mockStatic(ConfigValue.class)) {
            mocked.when(() -> ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(primary, fallback)).thenReturn(0);
            ConfigValue result = interceptor.getValue(contextMock, name);
            assertSame(primary, result, "When comparator returns 0 the primary must be kept");
        }
        verify(contextMock).proceed(name);
        verify(contextMock).proceed(fallbackName);
    }

    /* --------------------------------------------------------------------- *
     *  7. Primary null, fallback non‑null (different key)
     * --------------------------------------------------------------------- */
    @Test
    void OriginalNullFallbackNonNullDifferentKey_returnsFallback() {
        String name = "logging.level";
        String fallbackName = "logging.level.fallback";
        ConfigValue fallback = mock(ConfigValue.class);
        when(contextMock.proceed(name)).thenReturn(null);
        when(contextMock.proceed(fallbackName)).thenReturn(fallback);
        injectMapping(n -> fallbackName);
        ConfigValue result = interceptor.getValue(contextMock, name);
        assertSame(fallback, result, "When primary is null and fallback non‑null, fallback must be returned");
    }

    /* --------------------------------------------------------------------- *
     *  8. Primary non‑null, fallback null (different key)
     * --------------------------------------------------------------------- */
    @Test
    void OriginalNonNullFallbackNullDifferentKey_returnsPrimary() {
        String name = "thread.pool";
        String fallbackName = "thread.pool.fallback";
        ConfigValue primary = mock(ConfigValue.class);
        when(contextMock.proceed(name)).thenReturn(primary);
        when(contextMock.proceed(fallbackName)).thenReturn(null);
        injectMapping(n -> fallbackName);
        ConfigValue result = interceptor.getValue(contextMock, name);
        assertSame(primary, result, "When fallback is null the primary must be returned");
    }

    /* --------------------------------------------------------------------- *
     *  9. Mapping returns {@code null} – both values non‑null, comparator decides
     * --------------------------------------------------------------------- */
    @Test
    void MappingReturnsNullKeyBothNonNull_comparatorPrefersPrimary_returnsPrimary() {
        String name = "null.map.prop";
        // mapping returns null → fallback key is null
        ConfigValue primary = mock(ConfigValue.class);
        ConfigValue fallback = mock(ConfigValue.class);
        when(contextMock.proceed(name)).thenReturn(primary);
        when(contextMock.proceed((String) null)).thenReturn(fallback);
        injectMapping(n -> null);
        try (MockedStatic<ConfigValue> mocked = mockStatic(ConfigValue.class)) {
            mocked.when(() -> ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(primary, fallback)).thenReturn(2);
            ConfigValue result = interceptor.getValue(contextMock, name);
            assertSame(primary, result);
        }
    }

    /* --------------------------------------------------------------------- *
     *  10. Mapping returns {@code null} – primary null, fallback non‑null
     * --------------------------------------------------------------------- */
    @Test
    void MappingReturnsNullKeyOriginalNull_returnsFallback() {
        String name = "null.map.onlyFallback";
        ConfigValue fallback = mock(ConfigValue.class);
        when(contextMock.proceed(name)).thenReturn(null);
        when(contextMock.proceed((String) null)).thenReturn(fallback);
        injectMapping(n -> null);
        ConfigValue result = interceptor.getValue(contextMock, name);
        assertSame(fallback, result, "When primary is null and mapping is null, fallback must be returned");
    }

    /* --------------------------------------------------------------------- *
     *  11. Null context argument → NPE
     * --------------------------------------------------------------------- */
    @Test
    void NullContext_throwsNullPointerException() {
        String name = "some.prop";
        // Use identity mapping – the constructor now requires a mapping function
        interceptor = new FallbackConfigSourceInterceptor(Function.identity());
        assertThrows(NullPointerException.class, () -> interceptor.getValue(null, name), "Passing a null context must result in NPE");
    }

    /* --------------------------------------------------------------------- *
     *  12. Null name argument → NPE
     * --------------------------------------------------------------------- */
    @Test
    void NullName_throwsNullPointerException() {
        injectMapping(Function.identity());
        assertThrows(NullPointerException.class, () -> interceptor.getValue(contextMock, null), "Passing a null name must result in NPE");
    }

    /* --------------------------------------------------------------------- *
     *  13. Mapping function itself is null → NPE when applied
     * --------------------------------------------------------------------- */
    @Test
    void NullMappingFunction_throwsNullPointerException() {
        // force the private mapping field to be null
        try {
            Field f = AbstractMappingConfigSourceInterceptor.class.getDeclaredField("mapping");
            f.setAccessible(true);
            f.set(interceptor, null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        when(contextMock.proceed("any.prop")).thenReturn(mock(ConfigValue.class));
        assertThrows(NullPointerException.class, () -> interceptor.getValue(contextMock, "any.prop"), "A null mapping function must cause NPE when apply() is invoked");
    }

    /* --------------------------------------------------------------------- *
     *  14. Mapping function throws a RuntimeException → exception propagates
     * --------------------------------------------------------------------- */
    @Test
    void MappingFunctionThrowsException_propagatesRuntimeException() {
        injectMapping(n -> {
            throw new IllegalStateException("boom");
        });
        when(contextMock.proceed("faulty.prop")).thenReturn(mock(ConfigValue.class));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> interceptor.getValue(contextMock, "faulty.prop"));
        assertEquals("boom", ex.getMessage());
    }

    /* --------------------------------------------------------------------- *
     *  15. context.proceed(name) throws → exception propagates
     * --------------------------------------------------------------------- */
    @Test
    void ContextProceedThrowsExceptionOriginal_propagatesRuntimeException() {
        injectMapping(n -> "ignored");
        when(contextMock.proceed("error.prop")).thenThrow(new IllegalArgumentException("original failure"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> interceptor.getValue(contextMock, "error.prop"));
        assertEquals("original failure", ex.getMessage());
    }

    /* --------------------------------------------------------------------- *
     *  16. Primary succeeds (or null) but fallback.proceed throws → exception propagates
     * --------------------------------------------------------------------- */
    @Test
    void ContextProceedThrowsExceptionFallback_propagatesRuntimeException() {
        String name = "fallback.error.prop";
        String fallbackName = "fallback.error.prop.fallback";
        when(contextMock.proceed(name)).thenReturn(null);
        when(contextMock.proceed(fallbackName)).thenThrow(new IllegalStateException("fallback failure"));
        injectMapping(n -> fallbackName);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> interceptor.getValue(contextMock, name));
        assertEquals("fallback failure", ex.getMessage());
    }

    /* --------------------------------------------------------------------- *
     *  17. Mapping returns null and fallback.proceed(null) throws → exception propagates
     * --------------------------------------------------------------------- */
    @Test
    void MappingReturnsNullKeyAndFallbackProceedThrows_propagatesRuntimeException() {
        String name = "null.map.prop";
        when(contextMock.proceed(name)).thenReturn(mock(ConfigValue.class));
        when(contextMock.proceed((String) null)).thenThrow(new RuntimeException("fallback on null key"));
        injectMapping(n -> null);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> interceptor.getValue(contextMock, name));
        assertEquals("fallback on null key", ex.getMessage());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(name, "name");
        // primary lookup
        ConfigValue primary = context.proceed(name);
        // determine fallback key
        String fallbackKey = mapping.apply(name);
        // short‑circuit when the mapping does not change the key
        if (fallbackKey == null || fallbackKey.equals(name)) {
            return primary;
        }
        // fallback lookup
        ConfigValue fallback = context.proceed(fallbackKey);
        // if one of the values is missing, return the other (may be null)
        if (primary == null) {
            return fallback;
        }
        if (fallback == null) {
            return primary;
        }
        // both present – let the comparator decide
        int cmp = ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(primary, fallback);
        // comparator >= 0 → primary wins, < 0 → fallback wins
        return cmp >= 0 ? primary : fallback;
    }
}