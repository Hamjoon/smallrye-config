package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_releaseConfig_6_STest {

    @Test
    public void testReleaseConfig() {
        // Create a resolver instance
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // 1. When a SmallRyeConfig is supplied, the resolver must not throw
        //    and must not invoke any method on the config (the current implementation
        //    is a no‑op). Verify that there are no interactions.
        SmallRyeConfig smallRyeConfig = Mockito.mock(SmallRyeConfig.class);
        resolver.releaseConfig(smallRyeConfig);
        Mockito.verifyNoInteractions(smallRyeConfig);

        // 2. When a generic Config (not a SmallRyeConfig) is supplied, nothing should happen
        //    and no exception should be thrown. Also verify that there are no interactions.
        Config genericConfig = Mockito.mock(Config.class);
        try {
            resolver.releaseConfig(genericConfig);
        } catch (Exception e) {
            fail("releaseConfig should not throw an exception for non‑SmallRyeConfig instances");
        }
        Mockito.verifyNoInteractions(genericConfig);
    }
}
