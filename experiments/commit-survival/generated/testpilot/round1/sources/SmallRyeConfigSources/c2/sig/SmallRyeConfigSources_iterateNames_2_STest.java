package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigSources;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;

/**
 * Tests for {@link SmallRyeConfigSources#iterateNames(ConfigSourceInterceptorContext)}.
 */
public class SmallRyeConfigSources_iterateNames_2_STest {

    @Test
    public void testIterateNames() {
        // -----------------------------------------------------------------
        // 1. Create two simple ConfigSource implementations with known names.
        // -----------------------------------------------------------------
        ConfigSource sourceA = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }

            @Override
            public String getValue(String propertyName) {
                return null;
            }

            @Override
            public String getName() {
                return "sourceA";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        ConfigSource sourceB = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }

            @Override
            public String getValue(String propertyName) {
                return null;
            }

            @Override
            public String getName() {
                return "sourceB";
            }

            @Override
            public int getOrdinal() {
                return 200;
            }
        };

        // ---------------------------------------------------------------
        // 2. Build a SmallRyeConfig that contains the two sources above.
        // ---------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(sourceA)
                .addConfigSource(sourceB)
                .build();

        // ---------------------------------------------------------------
        // 3. Obtain the SmallRyeConfigSources instance from the config.
        // ---------------------------------------------------------------
        SmallRyeConfigSources configSources = config.getConfigSources();

        // ---------------------------------------------------------------
        // 4. Create a (dummy) ConfigSourceInterceptorContext – the method
        //    under test does not invoke any behaviour on it, so a mock
        //    is sufficient.
        // ---------------------------------------------------------------
        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);

        // ---------------------------------------------------------------
        // 5. Call iterateNames and collect the results.
        // ---------------------------------------------------------------
        Iterator<String> iterator = configSources.iterateNames(ctx);
        List<String> names = new ArrayList<>();
        iterator.forEachRemaining(names::add);

        // ---------------------------------------------------------------
        // 6. Verify that the iterator yields the expected names in the
        //    order defined by the sources' ordinals (higher ordinal first).
        // ---------------------------------------------------------------
        // sourceB has ordinal 200, sourceA has ordinal 100 → B should appear first.
        assertThat(names, contains("sourceB", "sourceA"));
    }
}
