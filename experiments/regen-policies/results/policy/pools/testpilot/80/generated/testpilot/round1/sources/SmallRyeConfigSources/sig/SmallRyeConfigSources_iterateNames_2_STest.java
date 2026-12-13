package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigSources;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Tests for {@link SmallRyeConfigSources#iterateNames(ConfigSourceInterceptorContext)}.
 */
public class SmallRyeConfigSources_iterateNames_2_STest {

    @Test
    public void testIterateNames() {
        // -----------------------------------------------------------------
        // 1. Prepare two mock ConfigSource instances with distinct names
        // -----------------------------------------------------------------
        ConfigSource sourceA = mock(ConfigSource.class);
        ConfigSource sourceB = mock(ConfigSource.class);
        when(sourceA.getName()).thenReturn("sourceA");
        when(sourceB.getName()).thenReturn("sourceB");

        // -----------------------------------------------------------------
        // 2. Build a SmallRyeConfig that contains the two sources
        // -----------------------------------------------------------------
        SmallRyeConfig config = SmallRyeConfig.builder()
                .addConfigSource(sourceA)
                .addConfigSource(sourceB)
                .build();

        // -----------------------------------------------------------------
        // 3. Create the SmallRyeConfigSources wrapper
        // -----------------------------------------------------------------
        SmallRyeConfigSources configSources = new SmallRyeConfigSources(config);

        // -----------------------------------------------------------------
        // 4. Mock a ConfigSourceInterceptorContext (no interceptor logic needed)
        // -----------------------------------------------------------------
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);

        // -----------------------------------------------------------------
        // 5. Invoke the method under test
        // -----------------------------------------------------------------
        Iterator<String> iterator = configSources.iterateNames(ctx);

        // -----------------------------------------------------------------
        // 6. Verify the iterator is not null and contains the expected names
        // -----------------------------------------------------------------
        assertNotNull("Iterator must not be null", iterator);
        List<String> names = new ArrayList<>();
        iterator.forEachRemaining(names::add);

        assertThat("Iterator should return both config source names",
                names, containsInAnyOrder("sourceA", "sourceB"));
    }
}
