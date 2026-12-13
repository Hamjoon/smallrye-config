package io.smallrye.config;

import io.smallrye.config.AbstractMappingConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Iterator;
import java.util.List;
import java.util.Arrays;
import java.util.ArrayList;

/**
 * Tests for {@link AbstractMappingConfigSourceInterceptor#iterateNames(ConfigSourceInterceptorContext)}.
 */
public class AbstractMappingConfigSourceInterceptor_iterateNames_1_STest {

    /**
     * Concrete interceptor that maps a few names and returns {@code null}
     * for names that should be filtered out.
     *
     * The {@code getValue} method is not relevant for this test, so it simply
     * returns {@code null}.
     */
    static class TestInterceptor extends AbstractMappingConfigSourceInterceptor {
        @Override
        protected String mapName(String name) {
            switch (name) {
                case "a":
                    return "alpha";
                case "b":
                    return null;          // filtered out
                case "c":
                    return "gamma";
                default:
                    return name;
            }
        }

        @Override
        public String getValue(ConfigSourceInterceptorContext context, String name) {
            // Not used in this test – return a dummy value.
            return null;
        }
    }

    @Test
    public void testIterateNames() {
        // Mock the context to return a known set of names.
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        Iterator<String> sourceNames = Arrays.asList("a", "b", "c").iterator();
        Mockito.when(context.iterateNames()).thenReturn(sourceNames);

        // Execute the method under test.
        TestInterceptor interceptor = new TestInterceptor();
        Iterator<String> resultIter = interceptor.iterateNames(context);

        // Collect the iterator into a list for easy assertion.
        List<String> result = new ArrayList<>();
        resultIter.forEachRemaining(result::add);

        // Verify that the mapping was applied and that the name mapped to null was omitted.
        assertThat(result, Matchers.contains("alpha", "gamma"));
        // Also verify that the underlying context's iterateNames() was called exactly once.
        Mockito.verify(context, Mockito.times(1)).iterateNames();
    }
}
