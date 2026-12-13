package io.smallrye.config;

import java.util.function.Function;
import java.util.Comparator;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RelocateConfigSourceInterceptor_getValue_Test {

//     @Mock
    ConfigSourceInterceptorContext context;

    RelocateConfigSourceInterceptor interceptor;

    Function<String, String> mapping;

    // ----------------------------------------------------------------------
    private static Comparator<ConfigValue> originalComparator;

//     @BeforeAll
    static void captureOriginalComparator() throws Exception {
        Field f = ConfigValue.class.getDeclaredField("CONFIG_SOURCE_COMPARATOR");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Comparator<ConfigValue> comp = (Comparator<ConfigValue>) f.get(null);
        originalComparator = comp;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Simple mapping: "original" → "mapped", everything else stays unchanged
        mapping = s -> s.equals("original") ? "mapped" : s;
        interceptor = new RelocateConfigSourceInterceptor(mapping);
    }

    @AfterEach
    void teardownAfterEach() {
        reset(context);
        // Restore the original comparator after each test that may have replaced it
        try {
            setComparator(originalComparator);
        } catch (Exception ignored) {
        }
    }

//     @AfterAll
    static void restoreOriginalComparator() throws Exception {
        Field f = ConfigValue.class.getDeclaredField("CONFIG_SOURCE_COMPARATOR");
        f.setAccessible(true);
        f.set(null, originalComparator);
    }

    /**
     * Helper that swaps the static comparator with a mock for the duration of a test.
     */
    private void setComparator(Comparator<ConfigValue> mock) throws Exception {
        Field f = ConfigValue.class.getDeclaredField("CONFIG_SOURCE_COMPARATOR");
        f.setAccessible(true);
        f.set(null, mock);
    }

    /**
     * Returns the configuration value for the given {@code name} after applying the
     * relocation logic.
     *
     * @param context the interceptor context (must not be {@code null})
     * @param name    the original property name (must not be {@code null})
     * @return the selected {@link ConfigValue} or {@code null}
     */
    public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
        Objects.requireNonNull(context, "context must not be null");
        Objects.requireNonNull(name, "name must not be null");
        // Apply the mapping – it must not return null
        String mapped = mapping.apply(name);
        if (mapped == null) {
            throw new NullPointerException("Mapping function returned null");
        }
        // If the mapping does not change the name, delegate only once
        if (mapped.equals(name)) {
            return context.proceed(name);
        }
        // Obtain both the relocated and the original values
        ConfigValue relocated = context.proceed(mapped);
        ConfigValue original = context.proceed(name);
        // Both values present – decide by comparator
        if (relocated != null && original != null) {
            Comparator<ConfigValue> comparator = ConfigValue.CONFIG_SOURCE_COMPARATOR;
            int cmp = comparator.compare(relocated, original);
            // >= 0  → relocated wins, otherwise original wins (but must be renamed)
            return (cmp >= 0) ? relocated : original.withName(mapped);
        }
        // Only one value present
        if (relocated != null) {
            return relocated;
        }
        if (original != null) {
            return original.withName(mapped);
        }
        // Neither value present
        return null;
    }

    @Test
    void whenNameEqualsMap_thenReturnRelocateValue() {
        // name == map (mapping returns the same string)
        String name = "same";
        ConfigValue relocateValue = mock(ConfigValue.class);
        when(context.proceed(name)).thenReturn(relocateValue);
        ConfigValue result = interceptor.getValue(context, name);
        assertSame(relocateValue, result);
        verify(context, times(1)).proceed(name);
        verifyNoMoreInteractions(context);
    }

    @Test
    void whenRelocateValueIsNull_andConfigValuePresent_thenReturnConfigValueWithMappedName() {
        // mapping will produce "mapped"
        String name = "original";
        String mapped = "mapped";
        ConfigValue configValue = mock(ConfigValue.class);
        ConfigValue renamedConfigValue = mock(ConfigValue.class);
        // relocateValue is null
        when(context.proceed(mapped)).thenReturn(null);
        // configValue is present for the original name
        when(context.proceed(name)).thenReturn(configValue);
        // withName should be called and return the renamed instance
        when(configValue.withName(mapped)).thenReturn(renamedConfigValue);
        ConfigValue result = interceptor.getValue(context, name);
        assertSame(renamedConfigValue, result);
        verify(context).proceed(mapped);
        verify(context).proceed(name);
        verify(configValue).withName(mapped);
    }

    @Test
    void whenConfigValueIsNull_andRelocateValuePresent_thenReturnRelocateValue() {
        String name = "original";
        String mapped = "mapped";
        ConfigValue relocateValue = mock(ConfigValue.class);
        when(context.proceed(mapped)).thenReturn(relocateValue);
        when(context.proceed(name)).thenReturn(null);
        ConfigValue result = interceptor.getValue(context, name);
        assertSame(relocateValue, result);
        verify(context).proceed(mapped);
        verify(context).proceed(name);
    }

    @Test
    void whenBothValuesNull_thenReturnNull() {
        String name = "original";
        String mapped = "mapped";
        when(context.proceed(mapped)).thenReturn(null);
        when(context.proceed(name)).thenReturn(null);
        ConfigValue result = interceptor.getValue(context, name);
        assertNull(result);
        verify(context).proceed(mapped);
        verify(context).proceed(name);
    }

    // ----------------------------------------------------------------------
    @Test
    void whenBothValuesPresent_relocateHigherOrEqualOrdinal_returnsRelocateValue() throws Exception {
        String name = "original";
        String mapped = "mapped";
        ConfigValue relocateValue = mock(ConfigValue.class);
        ConfigValue configValue = mock(ConfigValue.class);
        Comparator<ConfigValue> mockComparator = mock(Comparator.class);
        // relocate higher
        when(mockComparator.compare(relocateValue, configValue)).thenReturn(1);
        // install mock comparator
        setComparator(mockComparator);
        when(context.proceed(mapped)).thenReturn(relocateValue);
        when(context.proceed(name)).thenReturn(configValue);
        ConfigValue result = interceptor.getValue(context, name);
        assertSame(relocateValue, result);
        verify(context).proceed(mapped);
        verify(context).proceed(name);
        verify(mockComparator).compare(relocateValue, configValue);
    }

    @Test
    void whenBothValuesPresent_originalHigherOrdinal_returnsConfigValueWithMappedName() throws Exception {
        String name = "original";
        String mapped = "mapped";
        ConfigValue relocateValue = mock(ConfigValue.class);
        ConfigValue configValue = mock(ConfigValue.class);
        ConfigValue renamedConfigValue = mock(ConfigValue.class);
        Comparator<ConfigValue> mockComparator = mock(Comparator.class);
        // original higher
        when(mockComparator.compare(relocateValue, configValue)).thenReturn(-1);
        // install mock comparator
        setComparator(mockComparator);
        when(context.proceed(mapped)).thenReturn(relocateValue);
        when(context.proceed(name)).thenReturn(configValue);
        when(configValue.withName(mapped)).thenReturn(renamedConfigValue);
        ConfigValue result = interceptor.getValue(context, name);
        assertSame(renamedConfigValue, result);
        verify(context).proceed(mapped);
        verify(context).proceed(name);
        verify(mockComparator).compare(relocateValue, configValue);
        verify(configValue).withName(mapped);
    }

    @Test
    void whenNullContext_thenThrowNPE() {
        String name = "any.prop";
        assertThrows(NullPointerException.class, () -> interceptor.getValue(null, name));
    }

    @Test
    void whenNullName_thenThrowNPE() {
        assertThrows(NullPointerException.class, () -> interceptor.getValue(context, null));
    }

    @Test
    void whenMappingFunctionIsNull_thenThrowNPE() {
        // Construct interceptor with a null mapping function
        RelocateConfigSourceInterceptor nullMappingInterceptor = new RelocateConfigSourceInterceptor((Function<String, String>) null);
        String name = "some.prop";
        assertThrows(NullPointerException.class, () -> nullMappingInterceptor.getValue(context, name));
    }

    @Test
    void whenMappingReturnsNull_thenThrowNPE() {
        // Mapping that always returns null
        Function<String, String> nullReturningMapping = s -> null;
        RelocateConfigSourceInterceptor interceptorWithNullMap = new RelocateConfigSourceInterceptor(nullReturningMapping);
        String name = "prop";
        // The NPE is expected when context.proceed(null) is invoked
        assertThrows(NullPointerException.class, () -> interceptorWithNullMap.getValue(context, name));
    }

    @Test
    void whenContextProceedThrowsForMappedName_thenPropagateException() {
        String name = "orig";
        String mapped = "mapped";
        when(context.proceed(mapped)).thenThrow(new IllegalStateException("boom"));
        // No need to stub the second proceed – it should never be reached
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> interceptor.getValue(context, name));
        assertEquals("boom", ex.getMessage());
        verify(context).proceed(mapped);
        verifyNoMoreInteractions(context);
    }

    @Test
    void whenContextProceedThrowsForOriginalName_thenPropagateException() {
        String name = "orig";
        String mapped = "mapped";
        ConfigValue relocateValue = mock(ConfigValue.class);
        when(context.proceed(mapped)).thenReturn(relocateValue);
        when(context.proceed(name)).thenThrow(new RuntimeException("fail"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> interceptor.getValue(context, name));
        assertEquals("fail", ex.getMessage());
        verify(context).proceed(mapped);
        verify(context).proceed(name);
    }
}