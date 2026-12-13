package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSources;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValueConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSource;   // <-- fixed import

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;

/**
 * Tests for {@link SmallRyeConfigSources#iterateNames(ConfigSourceInterceptorContext)}.
 */
public class SmallRyeConfigSources_iterateNames_2_SBTest {

    @Test
    public void testIterateNames() {
        // ----- arrange -------------------------------------------------------
        // Mock three ConfigValueConfigSource instances.
        ConfigValueConfigSource source1 = Mockito.mock(ConfigValueConfigSource.class);
        ConfigValueConfigSource source2 = Mockito.mock(ConfigValueConfigSource.class);
        ConfigValueConfigSource source3 = Mockito.mock(ConfigValueConfigSource.class);

        // source1 returns {"a","b"}
        Set<String> names1 = new HashSet<>(Arrays.asList("a", "b"));
        Mockito.when(source1.getPropertyNames()).thenReturn(names1);

        // source2 returns {"b","c"}
        Set<String> names2 = new HashSet<>(Arrays.asList("b", "c"));
        Mockito.when(source2.getPropertyNames()).thenReturn(names2);

        // source3 returns null (should be ignored)
        Mockito.when(source3.getPropertyNames()).thenReturn(null);

        // Mock SmallRyeConfig to supply the above sources.
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);
        List<ConfigSource> configSources = Arrays.asList(source1, source2, source3);
        Mockito.when(config.getConfigSources()).thenReturn(configSources);

        // Create the SmallRyeConfigSources instance under test.
        SmallRyeConfigSources underTest = new SmallRyeConfigSources(config);

        // Mock a ConfigSourceInterceptorContext (not used by the method).
        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);

        // ----- act -----------------------------------------------------------
        Iterator<String> iterator = underTest.iterateNames(ctx);
        List<String> actualNames = new ArrayList<>();
        iterator.forEachRemaining(actualNames::add);

        // ----- assert ---------------------------------------------------------
        // The iterator should contain the union of all non‑null property names.
        assertThat(actualNames, Matchers.containsInAnyOrder("a", "b", "c"));
        assertEquals("Exactly three distinct names expected", 3, actualNames.size());
    }
}
