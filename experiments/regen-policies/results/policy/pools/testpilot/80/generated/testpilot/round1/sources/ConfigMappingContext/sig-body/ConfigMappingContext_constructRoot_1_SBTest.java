package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link ConfigMappingContext#constructRoot(Class)}.
 *
 * The test verifies that {@code constructRoot} simply delegates to {@code constructGroup}
 * and returns the exact object produced by that method.
 */
public class ConfigMappingContext_constructRoot_1_SBTest {

    // A simple config mapping interface used for the test.
    interface SimpleConfig {
        String value();
    }

    /**
     * A {@link ConfigMappingContext} subclass that overrides {@code constructGroup}
     * to return a pre‑determined sentinel object. This allows us to verify that
     * {@code constructRoot} returns exactly the same object.
     */
    static class TestContext extends ConfigMappingContext {
        private final Object sentinel;

        TestContext(Object sentinel) {
            // The real {@code ConfigMappingContext} constructor expects a {@code Config}
            // and a {@code ConfigMapping.NamingStrategy}. For the purpose of this unit
            // test we can safely pass {@code null} because the overridden {@code constructGroup}
            // does not use them.
            super(null, (ConfigMapping.NamingStrategy) null);
            this.sentinel = sentinel;
        }

        @SuppressWarnings("unchecked")
        @Override
        protected <T> T constructGroup(Class<T> interfaceType) {
            // Return the sentinel irrespective of the requested type.
            return (T) sentinel;
        }
    }

    @Test
    public void testConstructRoot() {
        // Arrange: create a unique sentinel object and a TestContext that will return it.
        String sentinel = "sentinel-value";
        TestContext context = new TestContext(sentinel);

        // Act: invoke the method under test.
        SimpleConfig result = context.constructRoot(SimpleConfig.class);

        // Assert: the returned object must be the sentinel we supplied.
        assertSame("constructRoot should return the object produced by constructGroup",
                sentinel, result);
    }
}
