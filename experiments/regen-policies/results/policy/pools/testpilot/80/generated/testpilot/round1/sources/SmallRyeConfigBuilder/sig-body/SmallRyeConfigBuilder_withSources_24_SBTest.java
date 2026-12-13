package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigSourceFactory;
import io.smallrye.config.ConfigSourceContext;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link SmallRyeConfigBuilder#withSources(ConfigSourceFactory...)}.
 */
public class SmallRyeConfigBuilder_withSources_24_SBTest {

    @Test
    public void testWithSources() {
        // ---- first mock factory -------------------------------------------------
        ConfigSourceFactory factory1 = Mockito.mock(ConfigSourceFactory.class);
        ConfigSource source1 = new ConfigSource() {
            @Override public Map<String, String> getProperties() {
                return Collections.singletonMap("first.key", "firstValue");
            }
            @Override public String getValue(String propertyName) {
                return "first.key".equals(propertyName) ? "firstValue" : null;
            }
            @Override public String getName() { return "source1"; }
            @Override public int getOrdinal() { return 100; }
            @Override public Set<String> getPropertyNames() {
                return Collections.singleton("first.key");
            }
        };
        Mockito.when(factory1.getConfigSources(Mockito.any(ConfigSourceContext.class)))
               .thenReturn(Collections.singletonList(source1));

        // ---- second mock factory ------------------------------------------------
        ConfigSourceFactory factory2 = Mockito.mock(ConfigSourceFactory.class);
        ConfigSource source2 = new ConfigSource() {
            @Override public Map<String, String> getProperties() {
                return Collections.singletonMap("second.key", "secondValue");
            }
            @Override public String getValue(String propertyName) {
                return "second.key".equals(propertyName) ? "secondValue" : null;
            }
            @Override public String getName() { return "source2"; }
            @Override public int getOrdinal() { return 200; }
            @Override public Set<String> getPropertyNames() {
                return Collections.singleton("second.key");
            }
        };
        Mockito.when(factory2.getConfigSources(Mockito.any(ConfigSourceContext.class)))
               .thenReturn(Collections.singletonList(source2));

        // ---- build the configuration using the two factories --------------------
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(factory1, factory2); // method under test

        SmallRyeConfig config = builder.build();

        // ---- assertions ---------------------------------------------------------
        // values from both sources must be visible
        assertThat(config.getValue("first.key", String.class), is("firstValue"));
        assertThat(config.getValue("second.key", String.class), is("secondValue"));

        // the builder should be fluent (returns itself) – verify by chaining another call
        SmallRyeConfigBuilder returned = builder.withSources(factory1);
        assertSame(builder, returned);
    }
}
