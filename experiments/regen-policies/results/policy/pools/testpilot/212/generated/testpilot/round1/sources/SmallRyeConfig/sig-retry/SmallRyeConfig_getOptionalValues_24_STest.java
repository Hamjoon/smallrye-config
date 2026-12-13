package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class SmallRyeConfig_getOptionalValues_24_STest {

    @Test
    public void testGetOptionalValues() {
        // Build a SmallRyeConfig with a comma‑separated list property
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()               // include default sources (system props, env, etc.)
                .addDefaultInterceptors()          // include default interceptors (e.g., profile handling)
                .withSources(new ConfigSource() {
                    @Override
                    public Map<String, String> getProperties() {
                        return Collections.singletonMap("my.list", "alpha,beta,gamma");
                    }

                    @Override
                    public String getValue(String propertyName) {
                        return "my.list".equals(propertyName) ? "alpha,beta,gamma" : null;
                    }

                    @Override
                    public String getName() {
                        return "test-source";
                    }

                    @Override
                    public int getOrdinal() {
                        return 100;
                    }
                })
                .build();

        // 1. Property present – should return an Optional containing the parsed list
        Optional<List<String>> present = config.getOptionalValues("my.list", String.class);
        assertTrue("Optional should be present for existing property", present.isPresent());
        List<String> values = present.get();
        assertThat(values, contains("alpha", "beta", "gamma"));
        assertEquals("List size should match number of CSV elements", 3, values.size());

        // 2. Property absent – should return Optional.empty()
        Optional<List<String>> absent = config.getOptionalValues("non.existent", String.class);
        assertFalse("Optional should be empty for missing property", absent.isPresent());
    }
}
