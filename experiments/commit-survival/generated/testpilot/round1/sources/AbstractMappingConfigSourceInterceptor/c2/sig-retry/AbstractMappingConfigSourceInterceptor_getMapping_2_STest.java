package io.smallrye.config;

import io.smallrye.config.AbstractMappingConfigSourceInterceptor;
import io.smallrye.config.ConfigSource;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Tests the protected {@code getMapping()} method of {@link AbstractMappingConfigSourceInterceptor}.
 */
public class AbstractMappingConfigSourceInterceptor_getMapping_2_STest {

    /**
     * Concrete subclass that exposes the protected {@code getMapping()} method for testing.
     */
    private static class TestInterceptor extends AbstractMappingConfigSourceInterceptor {
        TestInterceptor(ConfigSource configSource, Map<String, String> mapping) {
            super(configSource, mapping);
        }

        // Abstract methods from the interceptor hierarchy – not needed for this test.
        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null;
        }

        @Override
        public Map<String, ConfigValue> getValues(ConfigSourceInterceptorContext context) {
            return Collections.emptyMap();
        }

        // Expose the protected method.
        Function<String, String> exposeGetMapping() {
            return super.getMapping();
        }
    }

    @Test
    public void testGetMapping() {
        // Prepare a simple mapping.
        Map<String, String> mapping = new HashMap<>();
        mapping.put("foo", "bar");
        mapping.put("hello", "world");

        // Mock a ConfigSource – its behaviour is irrelevant for this test.
        ConfigSource mockSource = Mockito.mock(ConfigSource.class);

        // Instantiate the concrete test interceptor.
        TestInterceptor interceptor = new TestInterceptor(mockSource, mapping);

        // Retrieve the mapping function via the exposed method.
        Function<String, String> fn = interceptor.exposeGetMapping();

        // Verify that known keys are mapped correctly.
        assertEquals("bar", fn.apply("foo"));
        assertEquals("world", fn.apply("hello"));

        // Verify that an unknown key yields {@code null}.
        assertNull(fn.apply("unknown"));
    }
}
