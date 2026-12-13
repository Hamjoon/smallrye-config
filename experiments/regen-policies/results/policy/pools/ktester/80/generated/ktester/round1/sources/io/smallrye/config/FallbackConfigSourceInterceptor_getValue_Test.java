package io.smallrye.config;

import java.util.function.Function;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.*;

@ExtendWith(MockitoExtension.class)
class FallbackConfigSourceInterceptor_getValue_Test {

    @Mock
    ConfigSourceInterceptorContext context;

    // The interceptor under test – created in each test with the appropriate mapping
    FallbackConfigSourceInterceptor interceptor;

//     private final Function<String, String> mapping;

    private static Stream<Arguments> mappingSameNameProvider() {
        ConfigValue nonNull = mock(ConfigValue.class);
        return Stream.of(Arguments.of(nonNull, "Original non‑null value should be returned unchanged"), Arguments.of(null, "Original null value should result in null"));
    }

    /**
     * Returns the appropriate {@link ConfigValue} according to the rules described
     * in the class Javadoc.
     *
     * @param context the interceptor context (must not be {@code null})
     * @param name    the original property name (must not be {@code null})
     * @return the selected {@link ConfigValue} or {@code null}
     */
    ConfigValue getValue(final ConfigSourceInterceptorContext context, final String name) {
        Objects.requireNonNull(context, "ConfigSourceInterceptorContext must not be null");
        Objects.requireNonNull(name, "property name must not be null");
        // Determine the fallback name using the supplied mapping function
        final String fallbackName = mapping.apply(name);
        // If the mapping yields the same name (or null), we must not perform a fallback lookup.
        if (fallbackName == null || fallbackName.equals(name)) {
            return context.proceed(name);
        }
        // Original value (may be null)
        final ConfigValue original = context.proceed(name);
        // Fallback value (may be null)
        ConfigValue fallback = context.proceed(fallbackName);
        if (fallback != null) {
            // The fallback must be presented under the original property name.
            fallback = fallback.withName(name);
        }
        // Resolve according to the presence of the values and their ordinals.
        if (original == null) {
            // may be null
            return fallback;
        }
        if (fallback == null) {
            return original;
        }
        // Both values are present – compare ordinals.
        int originalOrdinal = original.getConfigSourceOrdinal();
        int fallbackOrdinal = fallback.getConfigSourceOrdinal();
        // Higher ordinal wins; if equal, original wins.
        return (fallbackOrdinal > originalOrdinal) ? fallback : original;
    }

    /**
     * When the mapping returns the same name, the interceptor must simply return the value
     * obtained from the original context call and must not invoke the fallback lookup.
     */
    @Test
    void testMappingReturnsSameName() {
        // given
        Function<String, String> identity = Function.identity();
        interceptor = new FallbackConfigSourceInterceptor(identity);
        ConfigValue original = mock(ConfigValue.class);
        when(context.proceed("my.prop")).thenReturn(original);
        // when
        ConfigValue result = interceptor.getValue(context, "my.prop");
        // then
        assertSame(original, result, "Result should be the original ConfigValue when mapping is identity");
        verify(context, times(1)).proceed("my.prop");
        // no second call for fallback
        verify(context, never()).proceed(anyString());
    }

    /**
     * When both original and fallback values are present, the one with the higher
     * config source ordinal should be returned. If the fallback wins, its name must be
     * replaced with the original property name.
     */
    @Test
    void testFallbackHasHigherOrdinal() {
        // given
        Function<String, String> mapping = name -> "fallback." + name;
        interceptor = new FallbackConfigSourceInterceptor(mapping);
        ConfigValue original = mock(ConfigValue.class);
        ConfigValue fallback = mock(ConfigValue.class);
        ConfigValue fallbackRenamed = mock(ConfigValue.class);
        when(context.proceed("my.prop")).thenReturn(original);
        when(context.proceed("fallback.my.prop")).thenReturn(fallback);
        // original ordinal = 100, fallback ordinal = 200 (higher)
        when(original.getConfigSourceOrdinal()).thenReturn(100);
        when(fallback.getConfigSourceOrdinal()).thenReturn(200);
        // fallback.withName(name) should return a value whose name is the original one
        when(fallback.withName("my.prop")).thenReturn(fallbackRenamed);
        // when
        ConfigValue result = interceptor.getValue(context, "my.prop");
        // then
        assertSame(fallbackRenamed, result, "Fallback should win and be renamed to the original name");
        verify(context).proceed("my.prop");
        verify(context).proceed("fallback.my.prop");
    }

    /**
     * When the original value has a higher ordinal than the fallback, the original
     * value must be returned unchanged.
     */
    @Test
    void testOriginalHasHigherOrdinal() {
        // given
        Function<String, String> mapping = name -> "fallback." + name;
        interceptor = new FallbackConfigSourceInterceptor(mapping);
        ConfigValue original = mock(ConfigValue.class);
        ConfigValue fallback = mock(ConfigValue.class);
        when(context.proceed("my.prop")).thenReturn(original);
        when(context.proceed("fallback.my.prop")).thenReturn(fallback);
        // original ordinal = 300, fallback ordinal = 200 (original higher)
        when(original.getConfigSourceOrdinal()).thenReturn(300);
        when(fallback.getConfigSourceOrdinal()).thenReturn(200);
        // when
        ConfigValue result = interceptor.getValue(context, "my.prop");
        // then
        assertSame(original, result, "Original should win because it has a higher ordinal");
        verify(context).proceed("my.prop");
        verify(context).proceed("fallback.my.prop");
    }

    /**
     * If only the original value is present (fallback is null), the original should be returned.
     */
    @Test
    void testOnlyOriginalPresent() {
        // given
        Function<String, String> mapping = name -> "fallback." + name;
        interceptor = new FallbackConfigSourceInterceptor(mapping);
        ConfigValue original = mock(ConfigValue.class);
        when(context.proceed("feature.toggle")).thenReturn(original);
        when(context.proceed("fallback.feature.toggle")).thenReturn(null);
        // when
        ConfigValue result = interceptor.getValue(context, "feature.toggle");
        // then
        assertSame(original, result, "When fallback is null, original must be returned");
        verify(context).proceed("feature.toggle");
        verify(context).proceed("fallback.feature.toggle");
    }

    /**
     * If only the fallback value is present (original is null), the fallback must be
     * returned with its name replaced by the original property name.
     */
    @Test
    void testOnlyFallbackPresent() {
        // given
        Function<String, String> mapping = name -> "fallback." + name;
        interceptor = new FallbackConfigSourceInterceptor(mapping);
        ConfigValue fallback = mock(ConfigValue.class);
        ConfigValue fallbackRenamed = mock(ConfigValue.class);
        when(context.proceed("log.level")).thenReturn(null);
        when(context.proceed("fallback.log.level")).thenReturn(fallback);
        when(fallback.withName("log.level")).thenReturn(fallbackRenamed);
        // when
        ConfigValue result = interceptor.getValue(context, "log.level");
        // then
        assertSame(fallbackRenamed, result, "Fallback (renamed) must be returned when original is null");
        verify(context).proceed("log.level");
        verify(context).proceed("fallback.log.level");
    }

    /**
     * When both original and fallback are null, the method should return null.
     */
    @Test
    void testBothNull() {
        // given
        Function<String, String> mapping = name -> "fallback." + name;
        interceptor = new FallbackConfigSourceInterceptor(mapping);
        when(context.proceed("missing.property")).thenReturn(null);
        when(context.proceed("fallback.missing.property")).thenReturn(null);
        // when
        ConfigValue result = interceptor.getValue(context, "missing.property");
        // then
        assertNull(result, "Result should be null when both original and fallback are null");
        verify(context).proceed("missing.property");
        verify(context).proceed("fallback.missing.property");
    }

    /* --------------------------------------------------------------
     *  2. Both values present – original has higher or equal ordinal
     * -------------------------------------------------------------- */
    @Test
    void testBothValuesPresentOriginalHigherOrEqual() {
        // given
        Function<String, String> mapping = name -> "fallback." + name;
        interceptor = new FallbackConfigSourceInterceptor(mapping);
        ConfigValue original = mock(ConfigValue.class);
        ConfigValue fallback = mock(ConfigValue.class);
        when(context.proceed("db.url")).thenReturn(original);
        when(context.proceed("fallback.db.url")).thenReturn(fallback);
        // original ordinal >= fallback ordinal
        when(original.getConfigSourceOrdinal()).thenReturn(300);
        when(fallback.getConfigSourceOrdinal()).thenReturn(200);
        // when
        ConfigValue result = interceptor.getValue(context, "db.url");
        // then
        assertSame(original, result, "Original should win because its ordinal is higher or equal");
        verify(context).proceed("db.url");
        verify(context).proceed("fallback.db.url");
    }

    /* --------------------------------------------------------------
     *  3. Both values present – fallback has higher ordinal
     * -------------------------------------------------------------- */
    @Test
    void testBothValuesPresentFallbackHigher() {
        // given
        Function<String, String> mapping = name -> "fallback." + name;
        interceptor = new FallbackConfigSourceInterceptor(mapping);
        ConfigValue original = mock(ConfigValue.class);
        ConfigValue fallback = mock(ConfigValue.class);
        ConfigValue fallbackRenamed = mock(ConfigValue.class);
        when(context.proceed("service.endpoint")).thenReturn(original);
        when(context.proceed("fallback.service.endpoint")).thenReturn(fallback);
        // fallback ordinal > original ordinal
        when(original.getConfigSourceOrdinal()).thenReturn(100);
        when(fallback.getConfigSourceOrdinal()).thenReturn(200);
        // fallback.withName(name) returns a renamed instance
        when(fallback.withName("service.endpoint")).thenReturn(fallbackRenamed);
        // when
        ConfigValue result = interceptor.getValue(context, "service.endpoint");
        // then
        assertSame(fallbackRenamed, result, "Fallback should win and be renamed to the original name");
        verify(context).proceed("service.endpoint");
        verify(context).proceed("fallback.service.endpoint");
    }

    /* --------------------------------------------------------------
     *  7. Mapping returns null – original higher ordinal
     * -------------------------------------------------------------- */
    @Test
    void testMappingReturnsNull_OriginalHigherOrdinal() {
        // given
        // mapping returns null
        Function<String, String> mapping = name -> null;
        interceptor = new FallbackConfigSourceInterceptor(mapping);
        ConfigValue original = mock(ConfigValue.class);
        ConfigValue fallback = mock(ConfigValue.class);
        when(context.proceed("service.port")).thenReturn(original);
        when(context.proceed(null)).thenReturn(fallback);
        // original ordinal > fallback ordinal
        when(original.getConfigSourceOrdinal()).thenReturn(500);
        when(fallback.getConfigSourceOrdinal()).thenReturn(100);
        // when
        ConfigValue result = interceptor.getValue(context, "service.port");
        // then
        assertSame(original, result, "Original should win when its ordinal is higher even if mapping is null");
        verify(context).proceed("service.port");
        verify(context).proceed(null);
    }

    /* --------------------------------------------------------------
     *  8. Mapping returns null – only fallback present
     * -------------------------------------------------------------- */
    @Test
    void testMappingReturnsNull_OnlyFallbackPresent() {
        // given
        Function<String, String> mapping = name -> null;
        interceptor = new FallbackConfigSourceInterceptor(mapping);
        ConfigValue fallback = mock(ConfigValue.class);
        ConfigValue fallbackRenamed = mock(ConfigValue.class);
        when(context.proceed("service.port")).thenReturn(null);
        when(context.proceed(null)).thenReturn(fallback);
        when(fallback.withName("service.port")).thenReturn(fallbackRenamed);
        // when
        ConfigValue result = interceptor.getValue(context, "service.port");
        // then
        assertSame(fallbackRenamed, result, "Fallback (renamed) must be returned when original is null and mapping is null");
        verify(context).proceed("service.port");
        verify(context).proceed(null);
    }

    /* --------------------------------------------------------------
     *  9. Mapping returns null – both null
     * -------------------------------------------------------------- */
    @Test
    void testMappingReturnsNull_BothNull() {
        // given
        Function<String, String> mapping = name -> null;
        interceptor = new FallbackConfigSourceInterceptor(mapping);
        when(context.proceed("service.port")).thenReturn(null);
        when(context.proceed(null)).thenReturn(null);
        // when
        ConfigValue result = interceptor.getValue(context, "service.port");
        // then
        assertNull(result, "Result should be null when both original and fallback are null and mapping is null");
        verify(context).proceed("service.port");
        verify(context).proceed(null);
    }

    /* --------------------------------------------------------------
     * 10. Mapping returns empty string – original present, fallback absent
     * -------------------------------------------------------------- */
    @Test
    void testMappingReturnsEmptyString_OriginalOnly() {
        // given
        Function<String, String> mapping = name -> "";
        interceptor = new FallbackConfigSourceInterceptor(mapping);
        ConfigValue original = mock(ConfigValue.class);
        when(context.proceed("cache.size")).thenReturn(original);
        when(context.proceed("")).thenReturn(null);
        // when
        ConfigValue result = interceptor.getValue(context, "cache.size");
        // then
        assertSame(original, result, "Original should be returned when fallback (empty string) is null");
        verify(context).proceed("cache.size");
        verify(context).proceed("");
    }

    /* --------------------------------------------------------------
     * 11. Mapping returns empty string – only fallback present
     * -------------------------------------------------------------- */
    @Test
    void testMappingReturnsEmptyString_OnlyFallbackPresent() {
        // given
        Function<String, String> mapping = name -> "";
        interceptor = new FallbackConfigSourceInterceptor(mapping);
        ConfigValue fallback = mock(ConfigValue.class);
        ConfigValue fallbackRenamed = mock(ConfigValue.class);
        when(context.proceed("cache.size")).thenReturn(null);
        when(context.proceed("")).thenReturn(fallback);
        when(fallback.withName("cache.size")).thenReturn(fallbackRenamed);
        // when
        ConfigValue result = interceptor.getValue(context, "cache.size");
        // then
        assertSame(fallbackRenamed, result, "Fallback (renamed) must be returned when original is null and mapping is empty string");
        verify(context).proceed("cache.size");
        verify(context).proceed("");
    }

    /* --------------------------------------------------------------
     * 12. Mapping returns empty string – both present, fallback higher ordinal
     * -------------------------------------------------------------- */
    @Test
    void testMappingReturnsEmptyString_BothPresent_FallbackHigher() {
        // given
        Function<String, String> mapping = name -> "";
        interceptor = new FallbackConfigSourceInterceptor(mapping);
        ConfigValue original = mock(ConfigValue.class);
        ConfigValue fallback = mock(ConfigValue.class);
        ConfigValue fallbackRenamed = mock(ConfigValue.class);
        when(context.proceed("cache.size")).thenReturn(original);
        when(context.proceed("")).thenReturn(fallback);
        // fallback ordinal > original ordinal
        when(original.getConfigSourceOrdinal()).thenReturn(100);
        when(fallback.getConfigSourceOrdinal()).thenReturn(300);
        when(fallback.withName("cache.size")).thenReturn(fallbackRenamed);
        // when
        ConfigValue result = interceptor.getValue(context, "cache.size");
        // then
        assertSame(fallbackRenamed, result, "Fallback should win and be renamed when its ordinal is higher");
        verify(context).proceed("cache.size");
        verify(context).proceed("");
    }

    /* --------------------------------------------------------------
     * 13. Null context argument – expect NPE
     * -------------------------------------------------------------- */
    @Test
    void testNullContextArgument() {
        // given
        Function<String, String> mapping = Function.identity();
        interceptor = new FallbackConfigSourceInterceptor(mapping);
        // when / then
        assertThrows(NullPointerException.class, () -> interceptor.getValue(null, "any.property"), "Passing a null ConfigSourceInterceptorContext should throw NullPointerException");
    }
}