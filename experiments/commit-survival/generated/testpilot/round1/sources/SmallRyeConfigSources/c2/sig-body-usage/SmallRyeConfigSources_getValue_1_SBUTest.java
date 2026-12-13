package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSources;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.util.List;
import java.util.Set;
import java.util.Collections;

/**
 * Tests for {@link SmallRyeConfigSources#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class SmallRyeConfigSources_getValue_1_SBUTest {

    @Test
    public void testGetValue() {
        // ----- arrange ---------------------------------------------------------

        // a simple in‑memory ConfigSource that returns a single property
        ConfigSource sourceA = new ConfigSource() {
            @Override
            public int getOrdinal() {
                return 300;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.singleton("my.prop");
            }

            @Override
            public String getValue(String propertyName) {
                return "value-from-A".equals(propertyName) ? "value-from-A" : null;
            }

            @Override
            public String getName() {
                return "SourceA";
            }
        };

        // a second ConfigSource that also contains the same property (different value)
        ConfigSource sourceB = new ConfigSource() {
            @Override
            public int getOrdinal() {
                return 200;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.singleton("my.prop");
            }

            @Override
            public String getValue(String propertyName) {
                return "value-from-B".equals(propertyName) ? "value-from-B" : null;
            }

            @Override
            public String getName() {
                return "SourceB";
            }
        };

        // wrap the ConfigSource instances into the internal ConfigValueConfigSource wrapper
        SmallRyeConfigSources.ConfigValueConfigSource wrappedA =
                new SmallRyeConfigSources.ConfigValueConfigSource(sourceA);
        SmallRyeConfigSources.ConfigValueConfigSource wrappedB =
                new SmallRyeConfigSources.ConfigValueConfigSource(sourceB);

        // the SmallRyeConfigSources instance respects the order of the list (first = highest priority)
        SmallRyeConfigSources aggregated = new SmallRyeConfigSources(List.of(wrappedA, wrappedB));

        // a mock interceptor context – the method under test does not use it, but the signature requires it
        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);

        // ----- act -------------------------------------------------------------

        ConfigValue found = aggregated.getValue(ctx, "my.prop");
        ConfigValue notFound = aggregated.getValue(ctx, "missing.prop");

        // ----- assert ----------------------------------------------------------

        // the value must come from the first source (SourceA) and the position must be 0
        assertNotNull("ConfigValue should be found for existing property", found);
        assertThat(found.getName(), is("my.prop"));
        assertThat(found.getValue(), is("value-from-A"));
        assertThat(found.getConfigSourceName(), is("SourceA"));
        assertThat(found.getConfigSourceOrdinal(), is(300));
        // the internal position is stored in the ConfigValue; the public API exposes it via getConfigSourcePosition()
        assertThat(found.getConfigSourcePosition(), is(0));

        // a missing property must yield null
        assertNull("ConfigValue must be null for a missing property", notFound);
    }
}
