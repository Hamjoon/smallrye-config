package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.function.Function;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

@ExtendWith(MockitoExtension.class)
class RelocateConfigSourceInterceptor_getValue_Test {

    //     @Mock
    ConfigSourceInterceptorContext ctx;

    /**
     * Helper to create a simple interceptor with the supplied mapping function.
     */
    private RelocateConfigSourceInterceptor interceptor(Function<String, String> mapping) {
        return new RelocateConfigSourceInterceptor(mapping);
    }

    @Test
    void whenMappingDoesNotChangeName_shouldReturnResultOfSingleProceed() {
        // given
        String name = "app.timeout";
        RelocateConfigSourceInterceptor interceptor = interceptor(s -> s);
        ConfigValue expected = mock(ConfigValue.class);
        when(ctx.proceed(name)).thenReturn(expected);
        // when
        ConfigValue result = interceptor.getValue(ctx, name);
        // then
        assertSame(expected, result, "Result must be the value returned by the single context.proceed call");
        verify(ctx, times(1)).proceed(name);
        verifyNoMoreInteractions(ctx);
    }

    @Test
    void whenOnlyRelocatedValueExists_shouldReturnIt() {
        // given
        String name = "app.db.host";
        String mapped = "db.host";
        RelocateConfigSourceInterceptor interceptor = interceptor(s -> mapped);
        ConfigValue relocated = mock(ConfigValue.class);
        when(ctx.proceed(mapped)).thenReturn(relocated);
        when(ctx.proceed(name)).thenReturn(null);
        // when
        ConfigValue result = interceptor.getValue(ctx, name);
        // then
        assertSame(relocated, result);
        verify(ctx).proceed(mapped);
        verify(ctx).proceed(name);
        verifyNoMoreInteractions(ctx);
    }

    @Test
    void whenOnlyOriginalValueExists_shouldReturnOriginalWithMappedName() {
        // given
        String name = "original.prop";
        String mapped = "relocated.prop";
        RelocateConfigSourceInterceptor interceptor = interceptor(s -> mapped);
        ConfigValue original = mock(ConfigValue.class);
        ConfigValue originalWithMappedName = mock(ConfigValue.class);
        when(ctx.proceed(mapped)).thenReturn(null);
        when(ctx.proceed(name)).thenReturn(original);
        when(original.withName(mapped)).thenReturn(originalWithMappedName);
        // when
        ConfigValue result = interceptor.getValue(ctx, name);
        // then
        assertSame(originalWithMappedName, result);
        verify(ctx).proceed(mapped);
        verify(ctx).proceed(name);
        verify(original).withName(mapped);
    }

    @Test
    void whenBothValuesExist_andRelocatedHasHigherOrdinal_shouldReturnRelocated() {
        // given
        String name = "app.service.timeout";
        String mapped = "service.timeout";
        RelocateConfigSourceInterceptor interceptor = interceptor(s -> mapped);
        ConfigValue relocated = mock(ConfigValue.class);
        ConfigValue original = mock(ConfigValue.class);
        when(relocated.getSourceOrdinal()).thenReturn(200);
        when(original.getSourceOrdinal()).thenReturn(100);
        when(ctx.proceed(mapped)).thenReturn(relocated);
        when(ctx.proceed(name)).thenReturn(original);
        // when
        ConfigValue result = interceptor.getValue(ctx, name);
        // then
        assertSame(relocated, result);
        verify(ctx).proceed(mapped);
        verify(ctx).proceed(name);
        verifyNoMoreInteractions(ctx);
    }

    @Test
    void whenBothValuesExist_andOriginalHasHigherOrdinal_shouldReturnOriginalWithMappedName() {
        // given
        String name = "original.prop";
        String mapped = "relocated.prop";
        RelocateConfigSourceInterceptor interceptor = interceptor(s -> mapped);
        ConfigValue relocated = mock(ConfigValue.class);
        ConfigValue original = mock(ConfigValue.class);
        ConfigValue originalWithMapped = mock(ConfigValue.class);
        when(relocated.getSourceOrdinal()).thenReturn(100);
        when(original.getSourceOrdinal()).thenReturn(200);
        when(original.withName(mapped)).thenReturn(originalWithMapped);
        when(ctx.proceed(mapped)).thenReturn(relocated);
        when(ctx.proceed(name)).thenReturn(original);
        // when
        ConfigValue result = interceptor.getValue(ctx, name);
        // then
        assertSame(originalWithMapped, result);
        verify(ctx).proceed(mapped);
        verify(ctx).proceed(name);
        verify(original).withName(mapped);
    }

    @Test
    void whenBothValuesMissing_shouldReturnNull() {
        // given
        String name = "non.existent.property";
        String mapped = "nonexistent";
        RelocateConfigSourceInterceptor interceptor = interceptor(s -> mapped);
        when(ctx.proceed(mapped)).thenReturn(null);
        when(ctx.proceed(name)).thenReturn(null);
        // when
        ConfigValue result = interceptor.getValue(ctx, name);
        // then
        assertNull(result, "When both look‑ups are null the interceptor must return null");
        verify(ctx).proceed(mapped);
        verify(ctx).proceed(name);
        verifyNoMoreInteractions(ctx);
    }

    @Test
    void whenBothValuesExist_andOrdinalsTie_relocatedWinsByComparatorRule() {
        // given
        String name = "app.feature.enabled";
        String mapped = "feature.enabled";
        RelocateConfigSourceInterceptor interceptor = interceptor(s -> mapped);
        ConfigValue relocated = mock(ConfigValue.class);
        ConfigValue original = mock(ConfigValue.class);
        when(relocated.getSourceOrdinal()).thenReturn(150);
        when(original.getSourceOrdinal()).thenReturn(150);
        when(ctx.proceed(mapped)).thenReturn(relocated);
        when(ctx.proceed(name)).thenReturn(original);
        // when
        ConfigValue result = interceptor.getValue(ctx, name);
        // then
        assertSame(relocated, result, "With equal ordinals the comparator returns 0; the implementation keeps the relocated value (>= 0).");
        verify(ctx).proceed(mapped);
        verify(ctx).proceed(name);
        verifyNoMoreInteractions(ctx);
    }
}
