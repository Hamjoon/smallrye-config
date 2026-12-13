package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceFactory;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.sources.MapConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceFactory_failOnMissingFile_1_STest {

    /**
     * Concrete subclass that simply forwards the protected {@code failOnMissingFile()}
     * method so it can be exercised from the test.
     */
    private static final class TestFactory extends AbstractLocationConfigSourceFactory {
        TestFactory(SmallRyeConfig config) {
            super(config);
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ClassLoader classLoader) {
            // No config sources are needed for this test.
            return Collections.emptyList();
        }

        boolean invokeFailOnMissingFile() {
            return super.failOnMissingFile();
        }
    }

    @Test
    public void testFailOnMissingFile() {
        // 1. Default behaviour – property not set. According to the implementation the default is true.
        SmallRyeConfig defaultConfig = new SmallRyeConfigBuilder().build();
        TestFactory defaultFactory = new TestFactory(defaultConfig);
        assertTrue("When the property is absent, failOnMissingFile() should default to true",
                defaultFactory.invokeFailOnMissingFile());

        // 2. Explicitly set the property to false.
        Map<String, String> falseMap = new HashMap<>();
        falseMap.put("config.file.fail-on-missing", "false");
        SmallRyeConfig falseConfig = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource("test-false", falseMap))
                .build();
        TestFactory falseFactory = new TestFactory(falseConfig);
        assertFalse("When the property is set to false, failOnMissingFile() should return false",
                falseFactory.invokeFailOnMissingFile());

        // 3. Explicitly set the property to true.
        Map<String, String> trueMap = new HashMap<>();
        trueMap.put("config.file.fail-on-missing", "true");
        SmallRyeConfig trueConfig = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource("test-true", trueMap))
                .build();
        TestFactory trueFactory = new TestFactory(trueConfig);
        assertTrue("When the property is set to true, failOnMissingFile() should return true",
                trueFactory.invokeFailOnMissingFile());
    }
}
