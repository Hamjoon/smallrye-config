package io.smallrye.config;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractMappingConfigSourceInterceptor_getMapping_2_STest {

    // A minimal concrete subclass that exposes the protected getMapping() method
    static class TestInterceptor extends AbstractMappingConfigSourceInterceptor {
        TestInterceptor(Function<String, String> mapping) {
            super(mapping);
        }

        // expose the protected method for testing
        Function<String, String> exposeGetMapping() {
            return super.getMapping();
        }

        // Abstract methods from ConfigSourceInterceptor – dummy implementations are sufficient
        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null;
        }

        @Override
        public int getOrdinal() {
            return 0;
        }
    }

    @Test
    public void testGetMapping() {
        // Prepare a simple mapping: "foo" -> "bar"
        Map<String, String> map = new HashMap<>();
        map.put("foo", "bar");

        // Build a Function that uses the map, falling back to the original key when absent
        Function<String, String> mappingFunction = key -> map.getOrDefault(key, key);

        // Instantiate the concrete interceptor with the mapping function
        TestInterceptor interceptor = new TestInterceptor(mappingFunction);

        // Retrieve the mapping function via the exposed method
        Function<String, String> resultMapping = interceptor.exposeGetMapping();

        // Verify that known keys are remapped correctly
        assertEquals("bar", resultMapping.apply("foo"));

        // Verify that unknown keys are returned unchanged
        assertEquals("unknown", resultMapping.apply("unknown"));
    }
}
