package io.smallrye.config;

import java.util.function.Function;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractMappingConfigSourceInterceptor_getMapping_2_STest {

    // Concrete subclass that simply forwards the protected getMapping() method
    private static class TestInterceptor extends AbstractMappingConfigSourceInterceptor {
        public TestInterceptor(Function<String, String> mapping) {
            super(mapping);
        }

        // Expose the protected method for testing
        public Function<String, String> exposeGetMapping() {
            return super.getMapping();
        }

        // Minimal implementation of the abstract method required by the superclass.
        // The test does not depend on its behaviour, so we simply return null.
        @Override
        public String getValue(ConfigSourceInterceptorContext context, String key) {
            return null;
        }
    }

    @Test
    public void testGetMapping() {
        // Create a simple mapping function
        Function<String, String> mapping = key -> "myKey".equals(key) ? "myValue" : null;

        // Instantiate the concrete interceptor with the mapping
        TestInterceptor interceptor = new TestInterceptor(mapping);

        // Retrieve the mapping via the protected method
        Function<String, String> retrieved = interceptor.exposeGetMapping();

        // Verify that the same instance is returned
        assertSame("The retrieved mapping should be the same instance supplied to the constructor", mapping, retrieved);

        // Verify the mapping behaviour
        assertEquals("myValue", retrieved.apply("myKey"));
        assertNull(retrieved.apply("otherKey"));
    }
}
