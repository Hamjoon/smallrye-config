package io.smallrye.config;

import java.util.function.Function;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractMappingConfigSourceInterceptor_getMapping_2_SBTest {

    @Test
    public void testGetMapping() {
        // a simple mapping function that appends a suffix
        Function<String, String> mapping = s -> s + "-mapped";

        // concrete subclass of the abstract interceptor – only getValue is required
        AbstractMappingConfigSourceInterceptor interceptor = new AbstractMappingConfigSourceInterceptor(mapping) {
            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                // not relevant for this test
                return null;
            }
        };

        // retrieve the mapping via the protected getter (accessible because we are in the same package)
        Function<String, String> retrieved = interceptor.getMapping();

        // the same instance should be returned
        assertThat(retrieved, is(sameInstance(mapping)));

        // the function should behave as expected
        String original = "testKey";
        String expected = "testKey-mapped";
        assertThat(retrieved.apply(original), is(equalTo(expected)));
    }
}
