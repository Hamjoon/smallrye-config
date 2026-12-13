package io.smallrye.config;

import io.smallrye.config.AbstractMappingConfigSourceInterceptor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Function;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.spi.ConfigValue;

/**
 * Tests the protected {@code getMapping()} method of {@link AbstractMappingConfigSourceInterceptor}.
 */
public class AbstractMappingConfigSourceInterceptor_getMapping_2_SBTest {

    /**
     * Concrete subclass used only for testing the protected {@code getMapping()} method.
     */
    private static class TestInterceptor extends AbstractMappingConfigSourceInterceptor {
        TestInterceptor(Function<String, String> mapping) {
            super(mapping);
        }

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            // Not needed for this test
            return null;
        }

        @Override
        public Iterable<String> getPropertyNames(ConfigSourceInterceptorContext context) {
            // Not needed for this test
            return null;
        }
    }

    @Test
    public void testGetMapping() {
        // Arrange: create a distinct mapping function
        Function<String, String> mapping = s -> "mapped-" + s;

        // Act: instantiate the interceptor and retrieve the mapping via the protected getter
        TestInterceptor interceptor = new TestInterceptor(mapping);
        Function<String, String> retrieved = interceptor.getMapping();

        // Assert: the retrieved function is the same instance that was supplied
        assertSame("The mapping function returned by getMapping() should be the same instance passed to the constructor",
                mapping, retrieved);

        // Additionally verify that the function behaves as expected
        assertEquals("mapped-test", retrieved.apply("test"));
    }
}
