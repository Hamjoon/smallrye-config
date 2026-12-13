package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingContext#constructRoot(Class)}.
 * The method is expected to delegate to {@code constructGroup} and return its result.
 *
 * The original test failed with a {@code NullPointerException} because
 * {@link ConfigMappingContext#getStringBuilder()} returned {@code null} when the
 * {@code ConfigMappingContext} instance was created as a mock with
 * {@code CALLS_REAL_METHODS}.  The real implementation of {@code constructRoot}
 * uses the {@code StringBuilder} internally, so we need to provide a non‑null
 * instance.  The fix simply stubs {@code getStringBuilder()} to return a fresh
 * {@code StringBuilder} before invoking the method under test.
 */
public class ConfigMappingContext_constructRoot_1_SBTest {

    // A simple configuration mapping interface used for the test.
    public interface MyConfig {
        String name();
    }

    @Test
    public void testConstructRoot() {
        // Create a partial mock of ConfigMappingContext that calls real methods
        // unless they are explicitly stubbed.
        ConfigMappingContext context = Mockito.mock(ConfigMappingContext.class, Mockito.CALLS_REAL_METHODS);

        // Stub the internal StringBuilder used by constructRoot to avoid NPE.
        Mockito.doReturn(new StringBuilder()).when(context).getStringBuilder();

        // Prepare a mock instance that will be returned by the delegated method.
        MyConfig expected = Mockito.mock(MyConfig.class);

        // Stub the delegated method constructGroup to return the mock instance.
        Mockito.when(context.constructGroup(MyConfig.class)).thenReturn(expected);

        // Invoke the method under test.
        MyConfig actual = context.constructRoot(MyConfig.class);

        // Verify that the result is exactly the stubbed value.
        assertSame("constructRoot should return the value from constructGroup", expected, actual);

        // Verify that constructGroup was called exactly once with the correct argument.
        Mockito.verify(context, Mockito.times(1)).constructGroup(MyConfig.class);
    }
}
