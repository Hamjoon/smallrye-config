package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSources;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SmallRyeConfigSources_negative_3_STest {

    @Test
    public void testNegative() {
        // Call the method under test
        boolean result = SmallRyeConfigSources.negative();

        // In a normal environment there are no config sources with a negative ordinal,
        // therefore the method should return false.
        assertFalse("negative() should return false when no negative ordinals are present", result);
    }
}
