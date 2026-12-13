package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.interceptors.ProfileConfigSourceInterceptor;
import java.lang.reflect.Field;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDefaultInterceptors_14_SUTest {

    @Test
    public void testAddDefaultInterceptors() throws Exception {
        // Arrange: create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Act: invoke the method under test
        builder.addDefaultInterceptors();

        // Assert: the builder's internal interceptor list must contain the default factory
        Field interceptorsField = SmallRyeConfigBuilder.class.getDeclaredField("interceptors");
        interceptorsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> interceptors = (List<Object>) interceptorsField.get(builder);

        assertNotNull("Interceptor list should not be null", interceptors);
        assertTrue("Default interceptor list should contain ProfileConfigSourceInterceptor.FACTORY",
                interceptors.contains(ProfileConfigSourceInterceptor.FACTORY));
    }
}
