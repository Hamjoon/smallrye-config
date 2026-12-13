package io.smallrye.config;

import io.smallrye.config.AbstractMappingConfigSourceInterceptor;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.function.Function;

import static org.junit.Assert.*;

public class AbstractMappingConfigSourceInterceptor_getMapping_2_STest {

    @Test
    public void testGetMapping() throws Exception {
        // Create a minimal concrete subclass of the abstract interceptor.
        AbstractMappingConfigSourceInterceptor interceptor = new AbstractMappingConfigSourceInterceptor() {
            @Override
            public int getPriority() {
                return 0;
            }

            @Override
            public String getValue(ConfigSourceInterceptorContext context, String name) {
                // Not needed for this test – simply return null.
                return null;
            }
        };

        // Access the protected getMapping() method via reflection.
        Method getMappingMethod = AbstractMappingConfigSourceInterceptor.class
                .getDeclaredMethod("getMapping");
        getMappingMethod.setAccessible(true);

        @SuppressWarnings("unchecked")
        Function<String, String> mappingFunction = (Function<String, String>) getMappingMethod.invoke(interceptor);

        // The mapping function must be non‑null.
        assertNotNull("Mapping function should not be null", mappingFunction);

        // With no explicit mappings the function should act as an identity function.
        String key = "some.config.key";
        assertEquals("Mapping function should return the original key when no mapping exists",
                key, mappingFunction.apply(key));
    }
}
