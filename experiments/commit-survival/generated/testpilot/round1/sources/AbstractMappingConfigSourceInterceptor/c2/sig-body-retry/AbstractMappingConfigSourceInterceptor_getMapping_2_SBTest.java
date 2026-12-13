package io.smallrye.config;

import io.smallrye.config.AbstractMappingConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.function.Function;

/**
 * Tests for {@link AbstractMappingConfigSourceInterceptor#getMapping()}.
 */
public class AbstractMappingConfigSourceInterceptor_getMapping_2_SBTest {

    /**
     * Simple concrete subclass that exposes the protected {@code getMapping()} method.
     */
    private static class TestInterceptor extends AbstractMappingConfigSourceInterceptor {
        TestInterceptor(Function<String, String> mapping) {
            super(mapping);
        }

        // Expose the protected method for testing
        public Function<String, String> publicGetMapping() {
            return super.getMapping();
        }

        // Minimal implementation required by the abstract superclass.
        @Override
        public String getValue(ConfigSourceInterceptorContext context, String name) {
            // For the purpose of this test we simply delegate to the next interceptor.
            // In a real scenario this would apply the mapping, but the test only cares about getMapping().
            return context.proceed(name);
        }
    }

    @Test
    public void testGetMapping() {
        // Arrange: create a mapping function that prefixes the input
        Function<String, String> mappingFunction = s -> "mapped:" + s;

        // Act: instantiate the interceptor and retrieve the mapping via the public wrapper
        TestInterceptor interceptor = new TestInterceptor(mappingFunction);
        Function<String, String> retrievedMapping = interceptor.publicGetMapping();

        // Assert: the retrieved function should be the same instance we supplied
        assertSame("The retrieved mapping should be the same instance passed to the constructor",
                mappingFunction, retrievedMapping);

        // Additionally verify that the function behaves as expected
        String input = "testValue";
        String expected = "mapped:testValue";
        assertThat("The mapping function should transform the input correctly",
                retrievedMapping.apply(input), Matchers.is(expected));
    }
}
