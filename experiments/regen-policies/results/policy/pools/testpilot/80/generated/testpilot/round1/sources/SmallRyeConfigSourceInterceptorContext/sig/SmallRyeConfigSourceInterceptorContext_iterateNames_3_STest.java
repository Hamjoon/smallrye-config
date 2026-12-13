package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.*;

public class SmallRyeConfigSourceInterceptorContext_iterateNames_3_STest {

    @Test
    public void testIterateNames() throws Exception {
        // Mock a ConfigSource that provides two property names
        ConfigSource mockSource = Mockito.mock(ConfigSource.class);
        Set<String> mockNames = new LinkedHashSet<>(Arrays.asList("first.prop", "second.prop"));
        Mockito.when(mockSource.getPropertyNames()).thenReturn(mockNames);
        // The value lookup is not used by iterateNames, but we provide a stub anyway
        Mockito.when(mockSource.getValue(Mockito.anyString())).thenReturn(null);

        // No interceptors in this simple scenario
        List<ConfigSourceInterceptor> emptyInterceptors = Collections.emptyList();

        // Use reflection to locate the (ConfigSource, List<ConfigSourceInterceptor>, int) constructor
        Constructor<SmallRyeConfigSourceInterceptorContext> ctor =
                SmallRyeConfigSourceInterceptorContext.class.getDeclaredConstructor(
                        ConfigSource.class,
                        List.class,
                        int.class);
        ctor.setAccessible(true);

        // Instantiate the context (index 0 means start of the interceptor chain)
        SmallRyeConfigSourceInterceptorContext context = ctor.newInstance(mockSource, emptyInterceptors, 0);

        // Obtain the iterator over property names
        Iterator<String> iterator = context.iterateNames();
        assertNotNull("Iterator must not be null", iterator);

        // Collect the names into a list for easier assertion
        List<String> names = new ArrayList<>();
        iterator.forEachRemaining(names::add);

        // Verify that the iterator returned exactly the names supplied by the mock ConfigSource
        assertThat("Iterator should contain all property names from the ConfigSource",
                names, Matchers.containsInAnyOrder("first.prop", "second.prop"));
    }
}
