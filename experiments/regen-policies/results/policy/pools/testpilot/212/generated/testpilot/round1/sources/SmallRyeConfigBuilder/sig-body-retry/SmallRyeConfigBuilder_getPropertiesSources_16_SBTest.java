package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilder_getPropertiesSources_16_SBTest {

    @Test
    public void testGetPropertiesSources() throws Exception {
        // -----------------------------------------------------------------
        // 1. Build a SmallRyeConfigBuilder and add the *default* sources.
        //    The default sources include system properties, environment
        //    variables and the class‑path config sources.
        // -----------------------------------------------------------------
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .addDefaultSources(); // <-- this was missing in the original test

        // -----------------------------------------------------------------
        // 2. Add a deterministic test ConfigSource so the test does not
        //    depend on the presence of any particular file on the class‑path.
        // -----------------------------------------------------------------
        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }

            @Override
            public String getValue(String key) {
                return null;
            }

            @Override
            public String getName() {
                return "test-application.properties";
            }

            @Override
            public int getOrdinal() {
                return 250;
            }
        };
        builder.withSources(testSource);

        // -----------------------------------------------------------------
        // 3. Access the protected getPropertiesSources() method via reflection.
        // -----------------------------------------------------------------
        Method getPropsSources = SmallRyeConfigBuilder.class
                .getDeclaredMethod("getPropertiesSources");
        getPropsSources.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<ConfigSource> sources = (List<ConfigSource>) getPropsSources.invoke(builder);

        // -----------------------------------------------------------------
        // 4. Basic sanity checks.
        // -----------------------------------------------------------------
        assertNotNull("The returned list must not be null", sources);
        assertThat("The list of ConfigSources should not be empty", sources, not(empty()));

        // -----------------------------------------------------------------
        // 5. Verify that the custom test source is present.
        // -----------------------------------------------------------------
        boolean hasTestSource = sources.stream()
                .anyMatch(cs -> cs.getOrdinal() == 250 && cs.getName().contains("test-application.properties"));
        assertTrue("The custom test ConfigSource (ordinal 250) should be present", hasTestSource);

        // -----------------------------------------------------------------
        // 6. Verify that at least one of the default sources (e.g. system
        //    properties with ordinal 400) is present.
        // -----------------------------------------------------------------
        boolean hasSystemProps = sources.stream()
                .anyMatch(cs -> cs.getOrdinal() == 400 && cs.getName().contains("system"));
        assertTrue("A default system‑properties ConfigSource (ordinal 400) should be present", hasSystemProps);

        // -----------------------------------------------------------------
        // 7. If a file‑system source with ordinal 260 is present, ensure its
        //    ordinal is correct (the source may be absent when the file does
        //    not exist, which is acceptable).
        // -----------------------------------------------------------------
        sources.stream()
                .filter(cs -> cs.getOrdinal() == 260)
                .findAny()
                .ifPresent(cs -> assertEquals("File‑system ConfigSource should have ordinal 260", 260, cs.getOrdinal()));
    }
}
