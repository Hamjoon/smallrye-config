package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSources;
import io.smallrye.config.ConfigValueConfigSource;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceWithPriority;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.*;

/**
 * Tests for {@link SmallRyeConfigSources#iterateNames(ConfigSourceInterceptorContext)}.
 */
public class SmallRyeConfigSources_iterateNames_2_SBTest {

    @Test
    public void testIterateNames() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock three config sources: two with property names, one returning null.
        ConfigValueConfigSource cs1 = Mockito.mock(ConfigValueConfigSource.class);
        ConfigValueConfigSource cs2 = Mockito.mock(ConfigValueConfigSource.class);
        ConfigValueConfigSource cs3 = Mockito.mock(ConfigValueConfigSource.class);

        Mockito.when(cs1.getPropertyNames()).thenReturn(new HashSet<>(Arrays.asList("a", "b")));
        Mockito.when(cs2.getPropertyNames()).thenReturn(new HashSet<>(Arrays.asList("b", "c")));
        Mockito.when(cs3.getPropertyNames()).thenReturn(null); // should be ignored

        // Wrap the mocked ConfigSources in ConfigSourceWithPriority objects.
        // The priority value is irrelevant for this test, so we use 0.
        ConfigSourceWithPriority wp1 = new ConfigSourceWithPriority(cs1, 0);
        ConfigSourceWithPriority wp2 = new ConfigSourceWithPriority(cs2, 0);
        ConfigSourceWithPriority wp3 = new ConfigSourceWithPriority(cs3, 0);

        // Create the SmallRyeConfigSources instance with the wrapped list.
        SmallRyeConfigSources sources = new SmallRyeConfigSources(Arrays.asList(wp1, wp2, wp3));

        // Mock the interceptor context (its behaviour is not used by the method under test).
        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);

        // ----- act -----------------------------------------------------------
        Iterator<String> iterator = sources.iterateNames(ctx);
        List<String> actualNames = new ArrayList<>();
        iterator.forEachRemaining(actualNames::add);

        // ----- assert --------------------------------------------------------
        // The iterator should contain the union of all non‑null property names.
        assertThat(actualNames, Matchers.containsInAnyOrder("a", "b", "c"));

        // Verify that each config source was queried exactly once.
        Mockito.verify(cs1, Mockito.times(1)).getPropertyNames();
        Mockito.verify(cs2, Mockito.times(1)).getPropertyNames();
        Mockito.verify(cs3, Mockito.times(1)).getPropertyNames();
    }
}
