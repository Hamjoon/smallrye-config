package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import java.lang.reflect.Field;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilder_addDefaultInterceptors_17_STest {

    /**
     * Retrieves the internal list of {@link ConfigSourceInterceptorFactory} instances from the
     * {@link SmallRyeConfigBuilder}. The builder does not expose a public accessor, so we use
     * reflection to obtain the field value. The test class lives in the same package, which
     * allows us to access the package‑private field.
     */
    @SuppressWarnings("unchecked")
    private static List<ConfigSourceInterceptorFactory> getFactories(SmallRyeConfigBuilder builder) {
        try {
            Field f = SmallRyeConfigBuilder.class.getDeclaredField("configSourceInterceptorFactories");
            f.setAccessible(true);
            return (List<ConfigSourceInterceptorFactory>) f.get(builder);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new AssertionError("Unable to access configSourceInterceptorFactories field", e);
        }
    }

    @Test
    public void testAddDefaultInterceptors() {
        // Create a fresh builder and invoke the method under test
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.addDefaultInterceptors();

        // Retrieve the list of interceptor factories that the builder now holds
        List<ConfigSourceInterceptorFactory> factories = getFactories(builder);

        // Basic sanity checks
        assertNotNull("Interceptor factories list should not be null", factories);
        assertFalse("Interceptor factories list should not be empty after adding defaults", factories.isEmpty());

        // Verify that a Profile‑related interceptor factory is present.
        // The concrete class may be an inner class (ProfileConfigSourceInterceptor.Factory)
        // or a top‑level class (e.g., ProfileConfigSourceInterceptorFactory). We therefore
        // check the simple name of the factory class.
        boolean hasProfileFactory = factories.stream()
                .anyMatch(f -> f.getClass().getSimpleName().toLowerCase().contains("profile"));

        assertTrue("Default interceptors should include a ProfileConfigSourceInterceptor factory", hasProfileFactory);

        // Ensure that no duplicate factories are added on a second call
        int sizeAfterFirstCall = factories.size();
        builder.addDefaultInterceptors(); // invoke again
        List<ConfigSourceInterceptorFactory> factoriesAfterSecondCall = getFactories(builder);
        assertThat("Calling addDefaultInterceptors() twice should not increase the number of factories",
                factoriesAfterSecondCall.size(), is(sizeAfterFirstCall));
    }
}
