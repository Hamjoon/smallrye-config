package io.smallrye.config;

import io.smallrye.config.AbstractMappingConfigSourceInterceptor;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.*;

public class AbstractMappingConfigSourceInterceptor_iterateNames_1_STest {

    // A minimal concrete implementation of the abstract class for testing purposes.
    private static class TestInterceptor extends AbstractMappingConfigSourceInterceptor {
        @Override
        protected Map<String, String> getMapping() {
            // Map a single key to a new name; all other keys are left unchanged.
            return Collections.singletonMap("old.key", "new.key");
        }
    }

    @Test
    public void testIterateNames() {
        // Mock the ConfigSourceInterceptorContext to supply a known set of property names.
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        List<String> originalNames = Arrays.asList("old.key", "other.key");
        Mockito.when(context.iterateNames()).thenReturn(originalNames.iterator());

        // Create the interceptor under test.
        TestInterceptor interceptor = new TestInterceptor();

        // Invoke the method under test.
        Iterator<String> iterator = interceptor.iterateNames(context);

        // Collect the results.
        List<String> result = new ArrayList<>();
        while (iterator.hasNext()) {
            result.add(iterator.next());
        }

        // Verify that the mapping was applied correctly.
        assertThat(result, Matchers.contains("new.key", "other.key"));

        // Ensure the underlying context was consulted exactly once.
        Mockito.verify(context, Mockito.times(1)).iterateNames();
    }
}
