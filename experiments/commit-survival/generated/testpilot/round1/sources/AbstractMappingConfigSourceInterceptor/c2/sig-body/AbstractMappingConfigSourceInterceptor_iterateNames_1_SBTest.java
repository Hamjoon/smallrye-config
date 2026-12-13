package io.smallrye.config;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.function.Function;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import org.mockito.Mockito;

/**
 * Tests the {@code iterateNames} implementation of {@link AbstractMappingConfigSourceInterceptor}.
 */
public class AbstractMappingConfigSourceInterceptor_iterateNames_1_SBTest {

    /**
     * Verifies that the iterator returned by {@code iterateNames} contains both the original
     * property names supplied by the {@link ConfigSourceInterceptorContext} and any
     * additional names produced by the mapping function.
     */
    @Test
    public void testIterateNames() {
        // ----- arrange ---------------------------------------------------------
        // Mock the interceptor context to return a known set of names.
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        Iterator<String> originalNames = Arrays.asList("foo", "bar", "baz").iterator();
        Mockito.when(context.iterateNames()).thenReturn(originalNames);

        // Mapping: only "foo" is mapped to "FOO"; everything else maps to null.
        Function<String, String> mapping = name -> "foo".equals(name) ? "FOO" : null;

        // Concrete interceptor that delegates to the abstract implementation.
        AbstractMappingConfigSourceInterceptor interceptor = new AbstractMappingConfigSourceInterceptor(mapping) {
            // The abstract class also requires a getValue implementation – it is irrelevant for this test.
            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
                return null;
            }
        };

        // ----- act -------------------------------------------------------------
        Iterator<String> resultIter = interceptor.iterateNames(context);
        Set<String> result = new HashSet<>();
        while (resultIter.hasNext()) {
            result.add(resultIter.next());
        }

        // ----- assert ----------------------------------------------------------
        // Expect the original names plus the mapped name "FOO".
        assertThat(result, containsInAnyOrder("foo", "FOO", "bar", "baz"));
    }
}
