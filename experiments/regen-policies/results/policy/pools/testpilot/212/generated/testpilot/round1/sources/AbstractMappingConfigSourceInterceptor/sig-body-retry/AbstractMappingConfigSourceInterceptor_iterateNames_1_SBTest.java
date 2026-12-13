package io.smallrye.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.function.Function;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests the {@code iterateNames} implementation of {@link AbstractMappingConfigSourceInterceptor}.
 */
public class AbstractMappingConfigSourceInterceptor_iterateNames_1_SBTest {

    /**
     * Verifies that the iterator returned by {@code iterateNames} yields the original name
     * followed by the mapped name (when the mapping changes the value) and that it correctly
     * reports {@code hasNext()}.
     */
    @Test
    public void testIterateNames() {
        // --- arrange ---------------------------------------------------------
        // Mapping: "a" → "x", everything else unchanged
        Function<String, String> mapping = name -> "a".equals(name) ? "x" : name;

        // Concrete interceptor that supplies the mapping function and implements the
        // abstract {@code getValue} method required by {@link AbstractMappingConfigSourceInterceptor}.
        AbstractMappingConfigSourceInterceptor interceptor = new AbstractMappingConfigSourceInterceptor(mapping) {
            @Override
            public String getValue(ConfigSourceInterceptorContext context, String name) {
                // For the purpose of this test we simply delegate to the underlying context.
                // The actual value is irrelevant – we only need a non‑null return to keep the
                // interceptor functional.
                return context.getValue(name);
            }
        };

        // Mock the ConfigSourceInterceptorContext to return a known iterator
        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        Iterator<String> baseIterator = Arrays.asList("a", "b").iterator();
        Mockito.when(ctx.iterateNames()).thenReturn(baseIterator);
        // Also stub getValue so the delegated call in getValue() does not return null.
        Mockito.when(ctx.getValue(Mockito.anyString())).thenReturn("dummy");

        // --- act -------------------------------------------------------------
        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> result = new ArrayList<>();
        while (it.hasNext()) {
            result.add(it.next());
        }

        // --- assert ----------------------------------------------------------
        // Expected order: original "a", then its mapped name "x", then "b"
        assertThat(result, contains("a", "x", "b"));
        // After consumption, hasNext must be false
        assertFalse(it.hasNext());
    }
}
