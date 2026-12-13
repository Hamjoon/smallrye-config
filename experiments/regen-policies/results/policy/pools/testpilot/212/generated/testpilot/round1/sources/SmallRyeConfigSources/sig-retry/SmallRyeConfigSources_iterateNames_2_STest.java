package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigSources;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link SmallRyeConfigSources#iterateNames(org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext)}.
 */
public class SmallRyeConfigSources_iterateNames_2_STest {

    @Test
    public void testIterateNames() throws Exception {
        // ----- arrange -------------------------------------------------------
        // two mock ConfigSource instances with distinct names
        ConfigSource cs1 = Mockito.mock(ConfigSource.class);
        ConfigSource cs2 = Mockito.mock(ConfigSource.class);
        Mockito.when(cs1.getName()).thenReturn("source-high");
        Mockito.when(cs2.getName()).thenReturn("source-low");

        // wrap them in ConfigSourceWithPriority (higher priority first)
        SmallRyeConfig.ConfigSourceWithPriority wp1 =
                new SmallRyeConfig.ConfigSourceWithPriority(cs1, 200);
        SmallRyeConfig.ConfigSourceWithPriority wp2 =
                new SmallRyeConfig.ConfigSourceWithPriority(cs2, 100);

        // mock the SmallRyeConfig to return the above wrapped sources
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);
        Mockito.when(config.getConfigSources()).thenReturn(List.of(wp1, wp2));

        // create the object under test
        SmallRyeConfigSources sources = new SmallRyeConfigSources(config);

        // ----- act -----------------------------------------------------------
        // Use reflection to avoid needing the ConfigSourceInterceptorContext class at compile time
        Method iterateNamesMethod = null;
        for (Method m : SmallRyeConfigSources.class.getDeclaredMethods()) {
            if (m.getName().equals("iterateNames") && m.getParameterCount() == 1) {
                iterateNamesMethod = m;
                break;
            }
        }
        assertNotNull("iterateNames method not found via reflection", iterateNamesMethod);
        @SuppressWarnings("unchecked")
        Iterator<String> iterator = (Iterator<String>) iterateNamesMethod.invoke(sources, (Object) null);

        // collect iterator contents
        List<String> names = new ArrayList<>();
        while (iterator.hasNext()) {
            names.add(iterator.next());
        }

        // ----- assert ---------------------------------------------------------
        // iterator must not be null
        assertNotNull("Iterator should not be null", iterator);
        // we expect exactly the two names, ordered by priority (high → low)
        assertThat(names, contains("source-high", "source-low"));
        // size check
        assertEquals("Exactly two config source names expected", 2, names.size());
    }
}
