package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link SmallRyeConfigBuilder#addDefaultInterceptors()}.
 */
public class SmallRyeConfigBuilder_addDefaultInterceptors_14_STest {

    @Test
    public void testAddDefaultInterceptors() throws Exception {
        // Create a fresh builder – it should not have any interceptor factories yet.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the private list that holds the interceptor factories.
        Field factoriesField = SmallRyeConfigBuilder.class.getDeclaredField("configSourceInterceptorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ConfigSourceInterceptorFactory> before = (List<ConfigSourceInterceptorFactory>) factoriesField.get(builder);

        // Remember the size before invoking the method (mostly for diagnostic purposes).
        int sizeBefore = before.size();

        // Invoke the method under test.
        builder.addDefaultInterceptors();

        // Retrieve the list again after the call.
        @SuppressWarnings("unchecked")
        List<ConfigSourceInterceptorFactory> after = (List<ConfigSourceInterceptorFactory>) factoriesField.get(builder);
        int sizeAfter = after.size();

        // The list must have grown (at least one default interceptor added).
        assertTrue("Interceptor factories list should grow after addDefaultInterceptors()", sizeAfter > sizeBefore);

        // Verify that the ProfileConfigSourceInterceptor.Factory is present.
        // We avoid a direct reference to the inner class (which may be package‑private) by
        // checking the enclosing class of each factory instance.
        boolean hasProfileFactory = after.stream()
                .anyMatch(f -> f.getClass().getEnclosingClass() == ProfileConfigSourceInterceptor.class);
        assertTrue("ProfileConfigSourceInterceptor.Factory must be present after addDefaultInterceptors()", hasProfileFactory);
    }
}
