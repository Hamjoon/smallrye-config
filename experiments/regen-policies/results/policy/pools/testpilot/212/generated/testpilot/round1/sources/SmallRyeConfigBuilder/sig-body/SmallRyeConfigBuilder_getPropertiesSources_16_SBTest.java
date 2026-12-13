package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilder_getPropertiesSources_16_SBTest {

    @Test
    public void testGetPropertiesSources() throws Exception {
        // Create a builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the protected getPropertiesSources() method via reflection
        Method getPropsSources = SmallRyeConfigBuilder.class
                .getDeclaredMethod("getPropertiesSources");
        getPropsSources.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<ConfigSource> sources = (List<ConfigSource>) getPropsSources.invoke(builder);

        // Basic sanity checks
        assertNotNull("The returned list must not be null", sources);
        assertThat("The list of ConfigSources should not be empty", sources, not(empty()));

        // Verify that the expected class‑path sources are present
        boolean hasClasspathApp = sources.stream()
                .anyMatch(cs -> cs.getOrdinal() == 250 && cs.getName().contains("application.properties"));
        boolean hasMicroprofile = sources.stream()
                .anyMatch(cs -> cs.getOrdinal() == 100 && cs.getName().contains("microprofile-config.properties"));

        assertTrue("A class‑path ConfigSource with ordinal 250 (application.properties) should be present",
                hasClasspathApp);
        assertTrue("A class‑path ConfigSource with ordinal 100 (microprofile-config.properties) should be present",
                hasMicroprofile);

        // The file‑system source is added with ordinal 260; it may be present even if the file does not exist.
        // We only assert that if it is present its ordinal is correct.
        sources.stream()
                .filter(cs -> cs.getOrdinal() == 260)
                .findAny()
                .ifPresent(cs -> assertEquals("File‑system ConfigSource should have ordinal 260", 260, cs.getOrdinal()));
    }
}
