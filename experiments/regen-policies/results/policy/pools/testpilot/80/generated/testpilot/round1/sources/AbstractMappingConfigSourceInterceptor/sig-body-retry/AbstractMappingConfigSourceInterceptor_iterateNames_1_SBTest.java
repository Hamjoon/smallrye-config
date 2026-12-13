package io.smallrye.config;

import io.smallrye.config.AbstractMappingConfigSourceInterceptor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.*;

public class AbstractMappingConfigSourceInterceptor_iterateNames_1_SBTest {

    /**
     * Minimal stub of the MicroProfile {@code ConfigSourceInterceptorContext} used only for this test.
     * It declares the {@code iterateNames()} method that the interceptor under test calls.
     */
    interface ConfigSourceInterceptorContext {
        Iterator<String> iterateNames();
    }

    @Test
    public void testIterateNames() {
        // Mock the ConfigSourceInterceptorContext to return a known set of names
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        List<String> originalNames = Arrays.asList("foo", "baz");
        Mockito.when(context.iterateNames()).thenReturn(originalNames.iterator());

        // Create an interceptor with a simple mapping: "foo" -> "bar", everything else -> null
        AbstractMappingConfigSourceInterceptor interceptor = new AbstractMappingConfigSourceInterceptor(name -> {
            if ("foo".equals(name)) {
                return "bar";
            }
            return null;
        }) {
            // No additional behaviour needed for this test
        };

        // Invoke the method under test
        Iterator<String> resultIter = interceptor.iterateNames(context);
        List<String> result = new ArrayList<>();
        resultIter.forEachRemaining(result::add);

        // Verify that the result contains the original names plus the mapped name
        assertThat(result, Matchers.containsInAnyOrder("foo", "baz", "bar"));

        // Ensure the context was consulted exactly once
        Mockito.verify(context, Mockito.times(1)).iterateNames();
    }
}
