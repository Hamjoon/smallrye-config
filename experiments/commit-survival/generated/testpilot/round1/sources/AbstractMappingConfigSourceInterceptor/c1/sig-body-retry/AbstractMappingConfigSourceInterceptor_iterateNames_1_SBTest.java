package io.smallrye.config;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.function.Function;

import org.junit.Test;
import static org.junit.Assert.*;

import org.mockito.Mockito;

/**
 * Tests the {@code iterateNames} implementation of {@link AbstractMappingConfigSourceInterceptor}.
 */
public class AbstractMappingConfigSourceInterceptor_iterateNames_1_SBTest {

    /**
     * Simple concrete interceptor that forwards the mapping function to the abstract superclass.
     * The {@code getValue} method is not needed for this test, so it returns {@code null}.
     */
    private static final class TestInterceptor extends AbstractMappingConfigSourceInterceptor {
        TestInterceptor(Function<String, String> mapping) {
            super(mapping);
        }

        @Override
        public String getValue(ConfigSourceInterceptorContext context, String name) {
            // Not exercised by this test
            return null;
        }
    }

    @Test
    public void testIterateNames() {
        // Mock the context to return a known iterator of names
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        Mockito.when(context.iterateNames()).thenReturn(Arrays.asList("a", "b", "c").iterator());

        // Mapping: "a" -> "alpha", "b" -> null, "c" -> "gamma"
        Function<String, String> mapping = name -> {
            switch (name) {
                case "a":
                    return "alpha";
                case "b":
                    return null;
                case "c":
                    return "gamma";
                default:
                    return null;
            }
        };

        // Create the interceptor under test
        AbstractMappingConfigSourceInterceptor interceptor = new TestInterceptor(mapping);

        // Invoke the method under test
        Iterator<String> resultIterator = interceptor.iterateNames(context);

        // Collect the results into a set (order is not guaranteed because the implementation uses a HashSet)
        Set<String> result = new HashSet<>();
        resultIterator.forEachRemaining(result::add);

        // Expected set contains original names plus any non‑null mapped names
        Set<String> expected = new HashSet<>(Arrays.asList("a", "alpha", "b", "c", "gamma"));

        assertEquals("The iterator should contain the original and mapped names", expected, result);

        // Verify that the context was consulted exactly once
        Mockito.verify(context, Mockito.times(1)).iterateNames();
    }
}
