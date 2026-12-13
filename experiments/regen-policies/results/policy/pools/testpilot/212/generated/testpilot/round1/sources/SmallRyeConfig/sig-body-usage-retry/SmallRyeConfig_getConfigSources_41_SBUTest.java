package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.PropertiesConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigSources_41_SBUTest {

    /**
     * Verifies that {@link SmallRyeConfig#getConfigSources(Class)} returns only the
     * config sources that are assignable to the supplied type.
     *
     * <p>The test builds a {@link SmallRyeConfig} with two distinct config sources:
     * <ul>
     *   <li>a {@link PropertiesConfigSource} (the concrete class provided by SmallRye)</li>
     *   <li>a custom {@link MyConfigSource} implementation</li>
     * </ul>
     * It then queries the configuration for each concrete type and finally for the
     * common {@link ConfigSource} interface, asserting the expected number and type
     * of returned sources.</p>
     */
    @Test
    public void testGetConfigSources() {
        // --------------------------------------------------------------------
        // 1. Build a SmallRyeConfig containing two different ConfigSource types
        // --------------------------------------------------------------------
        PropertiesConfigSource propsSource = new PropertiesConfigSource(
                Map.of("prop.key", "value"),          // properties
                "props-source",                      // name
                100);                                 // ordinal

        MyConfigSource mySource = new MyConfigSource();

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(propsSource, mySource)
                .build();

        // --------------------------------------------------------------------
        // 2. Query for PropertiesConfigSource – expect exactly one instance
        // --------------------------------------------------------------------
        Iterable<ConfigSource> propsResult = config.getConfigSources(PropertiesConfigSource.class);
        assertThat("Should return exactly one PropertiesConfigSource", propsResult, iterableWithSize(1));
        ConfigSource onlyProps = propsResult.iterator().next();
        assertTrue("Returned source must be a PropertiesConfigSource", onlyProps instanceof PropertiesConfigSource);

        // --------------------------------------------------------------------
        // 3. Query for MyConfigSource – expect exactly one instance
        // --------------------------------------------------------------------
        Iterable<ConfigSource> myResult = config.getConfigSources(MyConfigSource.class);
        assertThat("Should return exactly one MyConfigSource", myResult, iterableWithSize(1));
        ConfigSource onlyMy = myResult.iterator().next();
        assertTrue("Returned source must be a MyConfigSource", onlyMy instanceof MyConfigSource);

        // --------------------------------------------------------------------
        // 4. Query for the common ConfigSource interface – expect both sources
        // --------------------------------------------------------------------
        Iterable<ConfigSource> allResult = config.getConfigSources(ConfigSource.class);
        assertThat("Should return both config sources when querying by the interface",
                allResult, containsInAnyOrder(propsSource, mySource));
    }

    // ------------------------------------------------------------------------
    // Simple custom ConfigSource used only for the test
    // ------------------------------------------------------------------------
    static class MyConfigSource implements ConfigSource {

        @Override
        public String getName() {
            return "my-config-source";
        }

        @Override
        public int getOrdinal() {
            return 200;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String key) {
            return null;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }
}
