package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDefaultSources_11_STest {

    @Test
    public void testAddDefaultSources() {
        // Build a configuration with the default sources added
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.addDefaultSources();               // the method under test
        SmallRyeConfig config = builder.build();

        // -----------------------------------------------------------------
        // Verify that the System properties source is present.
        // We do this by reading a well‑known system property and checking
        // that the value returned by the config matches the JVM property.
        // -----------------------------------------------------------------
        String javaVersionProp = System.getProperty("java.version");
        assertNotNull("JVM should expose the java.version system property", javaVersionProp);

        String javaVersionFromConfig = config.getValue("java.version", String.class);
        assertEquals("System properties source should provide java.version",
                javaVersionProp, javaVersionFromConfig);

        // -----------------------------------------------------------------
        // Verify that the Environment variables source is present.
        // We pick any environment variable that is defined on the host
        // (e.g., PATH, HOME, USER, etc.) and compare the value obtained
        // from the config with the value from System.getenv().
        // -----------------------------------------------------------------
        Map<String, String> env = System.getenv();
        assertFalse("The test environment must contain at least one environment variable", env.isEmpty());

        // pick the first entry – the exact variable is not important
        Map.Entry<String, String> firstEnv = env.entrySet().iterator().next();
        String envKey = firstEnv.getKey();
        String envValue = firstEnv.getValue();

        String envValueFromConfig = config.getValue(envKey, String.class);
        assertEquals("Environment variables source should provide the value for " + envKey,
                envValue, envValueFromConfig);
    }
}
