package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilder_addSystemSources_12_SBTest {

    @Test
    public void testAddSystemSources() {
        final String key = "smallrye.test.prop";
        final String expected = "smallrye-test-value";

        // Preserve any existing value and then set our test property
        final String original = System.getProperty(key);
        System.setProperty(key, expected);

        try {
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

            // Verify fluent return
            SmallRyeConfigBuilder returned = builder.addSystemSources();
            assertSame("addSystemSources should return the same builder instance", builder, returned);

            // Build the config and verify the system property is visible
            SmallRyeConfig config = builder.build();
            String actual = config.getValue(key, String.class);
            assertThat("System property should be available through the config after addSystemSources()",
                    actual, is(expected));
        } finally {
            // Restore original system property state
            if (original != null) {
                System.setProperty(key, original);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
