package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import org.eclipse.microprofile.config.Config;          // added import
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Set;
import java.util.HashSet;
import java.util.Collections;

/**
 * Tests for {@link ConfigValueMapView#size()}.
 */
public class ConfigValueMapView_size_1_STest {

    @Test
    public void testSize() {
        // Mock a Config that reports two property names
        Config configWithValues = Mockito.mock(Config.class);
        Set<String> names = new HashSet<>();
        names.add("first");
        names.add("second");
        Mockito.when(configWithValues.getPropertyNames()).thenReturn(names);

        ConfigValueMapView viewWithValues = new ConfigValueMapView(configWithValues);
        assertThat("Size should reflect the number of property names reported by Config", viewWithValues.size(),
                Matchers.is(2));

        // Mock a Config that reports no property names
        Config emptyConfig = Mockito.mock(Config.class);
        Mockito.when(emptyConfig.getPropertyNames()).thenReturn(Collections.emptySet());

        ConfigValueMapView emptyView = new ConfigValueMapView(emptyConfig);
        assertThat("Size should be zero when Config reports no property names", emptyView.size(),
                Matchers.is(0));
    }
}
