package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.junit.Test;
import org.mockito.Mockito;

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
        List<String> transformed = Arrays.asList(it.next(), it.next());

        // Verify that the iterator transformed the names according to the active profile
        // - a plain name gets the active profile suffix
        // - a name that already contains a profile suffix is left unchanged
        assertEquals("my.prop%dev", transformed.get(0));
        assertEquals("my.prop%prod", transformed.get(1));
        // The iterator should now be exhausted
        assertFalse(it.hasNext());
    }
}
