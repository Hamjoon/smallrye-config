package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigSources;
import io.smallrye.config.ConfigValueConfigSource;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceWithPriority;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/**
 * Tests the {@code iterateNames} implementation of {@link SmallRyeConfigSources}.
 */
public class SmallRyeConfigSources_iterateNames_2_SBTest {

    @Test
    public void testIterateNames() {
        // Mock two config sources that return distinct property names and one that returns null
        ConfigValueConfigSource source1 = Mockito.mock(ConfigValueConfigSource.class);
        ConfigValueConfigSource source2 = Mockito.mock(ConfigValueConfigSource.class);
        ConfigValueConfigSource source3 = Mockito.mock(ConfigValueConfigSource.class); // returns null

        Mockito.when(source1.getPropertyNames()).thenReturn(new HashSet<>(Arrays.asList("propA", "common")));
        Mockito.when(source2.getPropertyNames()).thenReturn(new HashSet<>(Arrays.asList("propB", "common")));
        Mockito.when(source3.getPropertyNames()).thenReturn(null);

        // Mock the interceptor context to contribute its own names
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        Iterator<String> contextIter = Arrays.asList("propC", "common").iterator();
        Mockito.when(context.iterateNames()).thenReturn(contextIter);

        // Build the SmallRyeConfigSources instance
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);

        // Wrap the mocked ConfigValueConfigSource instances in ConfigSourceWithPriority
        List<ConfigSourceWithPriority> sourcesWithPriority = Arrays.asList(
                new ConfigSourceWithPriority(source1, 0),
                new ConfigSourceWithPriority(source2, 0),
                new ConfigSourceWithPriority(source3, 0)
        );

        SmallRyeConfigSources sources = new SmallRyeConfigSources(config, sourcesWithPriority);

        // Invoke the method under test
        Iterator<String> resultIter = sources.iterateNames(context);
        Set<String> result = new HashSet<>();
        resultIter.forEachRemaining(result::add);

        // Verify that all distinct names from the sources and the context are present
        assertThat(result, Matchers.containsInAnyOrder("propA", "propB", "propC", "common"));
    }
}
