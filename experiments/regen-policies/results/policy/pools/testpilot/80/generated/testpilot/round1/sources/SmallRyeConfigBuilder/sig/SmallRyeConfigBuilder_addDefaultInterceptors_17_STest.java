package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilder_addDefaultInterceptors_17_STest {

    @Test
    public void testAddDefaultInterceptors() {
        // Create a fresh builder and invoke the method under test
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.addDefaultInterceptors();

        // Retrieve the list of interceptor factories that the builder now holds
        List<ConfigSourceInterceptorFactory> factories = builder.getConfigSourceInterceptorFactories();

        // Basic sanity checks
        assertNotNull("Interceptor factories list should not be null", factories);
        assertFalse("Interceptor factories list should not be empty after adding defaults", factories.isEmpty());

        // Verify that the default ProfileConfigSourceInterceptor.Factory is present
        boolean hasProfileFactory = factories.stream()
                .anyMatch(f -> f.getClass().equals(ProfileConfigSourceInterceptor.Factory.class));

        assertTrue("Default interceptors should include ProfileConfigSourceInterceptor.Factory", hasProfileFactory);

        // Optionally, ensure that no duplicate factories are added on a second call
        int sizeAfterFirstCall = factories.size();
        builder.addDefaultInterceptors(); // invoke again
        List<ConfigSourceInterceptorFactory> factoriesAfterSecondCall = builder.getConfigSourceInterceptorFactories();
        assertThat("Calling addDefaultInterceptors() twice should not increase the number of factories",
                factoriesAfterSecondCall.size(), is(sizeAfterFirstCall));
    }
}
