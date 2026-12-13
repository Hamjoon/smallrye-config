package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSources;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigValueConfigSource;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.*;
import java.lang.reflect.Field;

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

        // Create the SmallRyeConfigSources instance and inject the mocked list.
        SmallRyeConfigSources sources = new SmallRyeConfigSources();
        Field field = SmallRyeConfigSources.class.getDeclaredField("configSources");
        field.setAccessible(true);
        field.set(sources, Arrays.asList(cs1, cs2, cs3));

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
