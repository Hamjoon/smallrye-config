package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMapping;
import org.eclipse.microprofile.config.inject.ConfigProperties;
import org.junit.Test;

import static org.junit.Assert.*;

import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

/**
 * Tests for {@link SmallRyeConfig#getConfigMapping(Class)}.
 */
public class SmallRyeConfig_getConfigMapping_31_SBTest {

    @ConfigMapping(prefix = "my.prefix")
    public interface DummyInterface {
        // no methods needed for the test
    }

    @ConfigProperties(prefix = "class.prefix")
    public static class DummyClass {
        // no fields needed for the test
    }

    // No annotation – the default prefix should be the empty string
    public static class NoAnnotationClass {
    }

    @Test
    public void testGetConfigMapping() {
        // Build a minimal config and spy on it so we can intercept the overloaded method
        SmallRyeConfig config = Mockito.spy(new SmallRyeConfigBuilder().addDefaultSources().build());

        // Dummy objects that will be returned from the overloaded method
        Object dummyInterfaceMapping = new Object();
        Object dummyClassMapping = new Object();
        Object dummyNoAnnoMapping = new Object();

        // Stub the overloaded getConfigMapping(Class<T>, String) to return the appropriate dummy
        Answer<Object> answer = invocation -> {
            Class<?> type = invocation.getArgument(0);
            String prefix = invocation.getArgument(1);
            if (type == DummyInterface.class) {
                assertEquals("my.prefix", prefix);
                return dummyInterfaceMapping;
            } else if (type == DummyClass.class) {
                assertEquals("class.prefix", prefix);
                return dummyClassMapping;
            } else if (type == NoAnnotationClass.class) {
                assertEquals("", prefix);
                return dummyNoAnnoMapping;
            }
            fail("Unexpected type: " + type);
            return null; // unreachable
        };
        Mockito.doAnswer(answer).when(config).getConfigMapping(Mockito.any(Class.class), Mockito.anyString());

        // ---- Interface with @ConfigMapping ----
        Object resultInterface = config.getConfigMapping(DummyInterface.class);
        assertSame("The returned object for DummyInterface should be the stubbed one", dummyInterfaceMapping, resultInterface);

        // ---- Class with @ConfigProperties ----
        Object resultClass = config.getConfigMapping(DummyClass.class);
        assertSame("The returned object for DummyClass should be the stubbed one", dummyClassMapping, resultClass);

        // ---- Class without any annotation ----
        Object resultNoAnno = config.getConfigMapping(NoAnnotationClass.class);
        assertSame("The returned object for NoAnnotationClass should be the stubbed one", dummyNoAnnoMapping, resultNoAnno);
    }
}
