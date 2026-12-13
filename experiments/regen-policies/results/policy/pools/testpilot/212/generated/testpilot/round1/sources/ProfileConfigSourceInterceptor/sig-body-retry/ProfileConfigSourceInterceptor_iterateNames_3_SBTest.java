package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

public class ProfileConfigSourceInterceptor_iterateNames_3_SBTest {

    @Test
    public void testIterateNames() {
        // Mock the ConfigSourceInterceptorContext to return a known iterator of property names
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        List<String> originalNames = Arrays.asList("my.prop", "my.prop%prod");
        Mockito.when(context.iterateNames()).thenReturn(originalNames.iterator());

        // Create the interceptor with a single active profile "dev"
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Arrays.asList("dev"));

        // Obtain the iterator produced by the interceptor
        Iterator<String> it = interceptor.iterateNames(context);

        // Collect the results
        List<String> transformed = new ArrayList<>();
        while (it.hasNext()) {
            transformed.add(it.next());
        }

        // Verify that the iterator returns the original names unchanged.
        // The ProfileConfigSourceInterceptor does not modify names during iteration;
        // it only adds the profile suffix when a value is looked up.
        assertEquals("my.prop", transformed.get(0));
        assertEquals("my.prop%prod", transformed.get(1));

        // The iterator should now be exhausted
        assertFalse(it.hasNext());
    }
}
