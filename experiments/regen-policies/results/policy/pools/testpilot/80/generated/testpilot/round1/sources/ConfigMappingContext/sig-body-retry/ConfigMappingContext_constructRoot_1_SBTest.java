package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link ConfigMappingContext#constructRoot(Class)}.
 *
 * The test verifies that {@code constructRoot} simply delegates to {@code constructGroup}
 * and returns the exact object produced by that method.
 *
 * This version uses a Mockito spy because {@link ConfigMappingContext} is {@code final}
 * and cannot be subclassed. The spy calls the real {@code constructRoot} implementation
 * while we stub {@code constructGroup} to return a known sentinel value.
 */
public class ConfigMappingContext_constructRoot_1_SBTest {

    /** Simple config‑mapping interface used for the test. */
    interface SimpleConfig {
        String value();
    }

    @Test
    public void testConstructRoot() {
        // a unique sentinel object that we expect to be returned
        String sentinel = "sentinel-value";

        // create a real ConfigMappingContext instance – the constructor arguments are not used
        // by the method under test, so passing {@code null} is safe.
        ConfigMappingContext realContext = new ConfigMappingContext(null, (ConfigMapping.NamingStrategy) null);

        // spy on the real instance so that we can stub {@code constructGroup}
        ConfigMappingContext context = spy(realContext);

        // make {@code constructGroup} return the sentinel irrespective of its internal logic
        doReturn(sentinel).when(context).constructGroup(SimpleConfig.class);

        // invoke the method under test
        SimpleConfig result = context.constructRoot(SimpleConfig.class);

        // verify that the object returned by {@code constructRoot} is exactly the sentinel
        assertSame("constructRoot should return the object produced by constructGroup", sentinel, result);
    }
}
