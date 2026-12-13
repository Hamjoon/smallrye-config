package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSources;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigValueConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.*;

public class SmallRyeConfigSources_iterateNames_2_SBTest {

    @Test
    public void testIterateNames() {
        // Mock the interceptor context to return two property names
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        Iterator<String> ctxIter = Arrays.asList("a", "b").iterator();
        Mockito.when(context.iterateNames()).thenReturn(ctxIter);

        // Mock first config source returning two property names
        ConfigValueConfigSource cs1 = Mockito.mock(ConfigValueConfigSource.class);
        Mockito.when(cs1.getPropertyNames()).thenReturn(new LinkedHashSet<>(Arrays.asList("c", "d")));

        // Mock second config source returning a single property name
        ConfigValueConfigSource cs2 = Mockito.mock(ConfigValueConfigSource.class);
        Mockito.when(cs2.getPropertyNames()).thenReturn(Collections.singleton("e"));

        // Mock third config source returning an empty set (should be ignored)
        ConfigValueConfigSource cs3 = Mockito.mock(ConfigValueConfigSource.class);
        Mockito.when(cs3.getPropertyNames()).thenReturn(Collections.emptySet());

        // Build the SmallRyeConfigSources instance.
        // The constructor (SmallRyeConfig config, List<ConfigValueConfigSource> configSources) is public in the library.
        SmallRyeConfigSources sources = new SmallRyeConfigSources(null,
                Arrays.asList(cs1, cs2, cs3));

        // Obtain the iterator from the method under test
        Iterator<String> iterator = sources.iterateNames(context);

        // Collect all values produced by the iterator
        List<String> result = new ArrayList<>();
        while (iterator.hasNext()) {
            result.add(iterator.next());
        }

        // Verify the order and content of the iterator
        assertThat(result, Matchers.contains("a", "b", "c", "d", "e"));
        // Ensure that the empty config source contributed nothing
        assertEquals(5, result.size());

        // Verify interactions
        Mockito.verify(context, Mockito.times(1)).iterateNames();
        Mockito.verify(cs1, Mockito.times(1)).getPropertyNames();
        Mockito.verify(cs2, Mockito.times(1)).getPropertyNames();
        Mockito.verify(cs3, Mockito.times(1)).getPropertyNames();
    }
}
