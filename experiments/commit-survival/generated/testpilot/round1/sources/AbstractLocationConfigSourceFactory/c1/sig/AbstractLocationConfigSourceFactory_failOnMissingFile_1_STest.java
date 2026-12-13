package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceFactory;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.MapConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;

/**
 * Tests the {@code failOnMissingFile()} method of {@link AbstractLocationConfigSourceFactory}.
 */
public class AbstractLocationConfigSourceFactory_failOnMissingFile_1_STest {

    /**
     * Concrete subclass that simply exposes the protected {@code failOnMissingFile()} method.
     * The abstract {@code getConfigSources} method is implemented with a dummy return value
     * because it is not needed for this test.
     */
    static class TestFactory extends AbstractLocationConfigSourceFactory {
        TestFactory(SmallRyeConfig cfg) {
            // The superclass stores the configuration in a protected field named {@code config}.
            // Direct field access works because this test class resides in the same package.
            this.config = cfg;
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ClassLoader classLoader) {
            // Not required for the current test.
            return Collections.emptyList();
        }
    }

    @Test
    public void testFailOnMissingFile() {
        // 1. Default configuration – the property is not set, so the method should return false.
        SmallRyeConfig defaultConfig = new SmallRyeConfigBuilder().build();
        TestFactory defaultFactory = new TestFactory(defaultConfig);
        assertFalse("failOnMissingFile() should be false when the property is absent",
                defaultFactory.failOnMissingFile());

        // 2. Configuration where the property is explicitly set to true.
        SmallRyeConfig trueConfig = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource(
                        Collections.singletonMap("smallrye.config.fail-on-missing-location", "true"),
                        "test-source"))
                .build();
        TestFactory trueFactory = new TestFactory(trueConfig);
        assertTrue("failOnMissingFile() should be true when the property is set to true",
                trueFactory.failOnMissingFile());

        // 3. Configuration where the property is explicitly set to false.
        SmallRyeConfig falseConfig = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource(
                        Collections.singletonMap("smallrye.config.fail-on-missing-location", "false"),
                        "test-source"))
                .build();
        TestFactory falseFactory = new TestFactory(falseConfig);
        assertFalse("failOnMissingFile() should be false when the property is set to false",
                falseFactory.failOnMissingFile());
    }
}
