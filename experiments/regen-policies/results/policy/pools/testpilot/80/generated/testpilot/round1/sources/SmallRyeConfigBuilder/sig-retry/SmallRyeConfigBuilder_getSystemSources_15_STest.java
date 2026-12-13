package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilder_getSystemSources_15_STest {

    /**
     * Subclass that makes the protected {@code getSystemSources()} method visible for testing.
     */
    private static class TestableBuilder extends SmallRyeConfigBuilder {
        List<ConfigSource> getSystemSourcesPublic() {
            return super.getSystemSources();
        }
    }

    @Test
    public void testGetSystemSources() {
        // Arrange – put a known system property so we can verify the SystemProperties source works
        final String testKey = "smallrye.config.builder.test.prop";
        final String testValue = "testValue";
        String previous = System.getProperty(testKey);
        System.setProperty(testKey, testValue);

        try {
            // Act
            TestableBuilder builder = new TestableBuilder();
            List<ConfigSource> systemSources = builder.getSystemSourcesPublic();

            // Assert – we expect at least the two default system sources
            assertNotNull("System sources list must not be null", systemSources);
            assertThat("System sources should contain at least two entries", systemSources,
                    hasSize(greaterThanOrEqualTo(2)));

            // Find the SystemPropertiesConfigSource (use class name rather than display name)
            Optional<ConfigSource> sysPropsSourceOpt = systemSources.stream()
                    .filter(cs -> cs.getClass().getSimpleName().equals("SystemPropertiesConfigSource"))
                    .findFirst();

            assertTrue("SystemPropertiesConfigSource should be present", sysPropsSourceOpt.isPresent());

            ConfigSource sysPropsSource = sysPropsSourceOpt.get();
            assertEquals("The test system property must be visible through the source",
                    testValue, sysPropsSource.getValue(testKey));

            // Find the EnvironmentVariablesConfigSource (it may be empty but must be present)
            Optional<ConfigSource> envVarsSourceOpt = systemSources.stream()
                    .filter(cs -> cs.getClass().getSimpleName().equals("EnvironmentVariablesConfigSource"))
                    .findFirst();

            assertTrue("EnvironmentVariablesConfigSource should be present", envVarsSourceOpt.isPresent());

        } finally {
            // Clean up the test property
            if (previous == null) {
                System.clearProperty(testKey);
            } else {
                System.setProperty(testKey, previous);
            }
        }
    }
}
