package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests for {@link SmallRyeConfig#getConfigMapping(Class, String)}.
 */
public class SmallRyeConfig_getConfigMapping_36_SBTest {

    // simple config‑mapping interfaces used only for the test
    interface MyConfig {}
    interface OtherConfig {}

    @Test
    public void testGetConfigMapping() throws Exception {
        // --------------------------------------------------------------------
        // Build a SmallRyeConfig instance – we will inject the internal
        // “mappings” structure via reflection.
        // --------------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // --------------------------------------------------------------------
        // Prepare a mock mapping object for MyConfig and put it into the
        // private “mappings” field under the prefix "my.prefix".
        // --------------------------------------------------------------------
        MyConfig mockMapping = Mockito.mock(MyConfig.class);

        // Access the private field “mappings” (Map<Class<?>, Map<String,Object>>)
        Field mappingsField = SmallRyeConfig.class.getDeclaredField("mappings");
        mappingsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, Object>> mappings =
                (Map<Class<?>, Map<String, Object>>) mappingsField.get(config);
        if (mappings == null) {
            mappings = new HashMap<>();
            mappingsField.set(config, mappings);
        }

        // The key used by SmallRyeConfig is the result of the private
        // getConfigMappingClass(Class<?>) method.
        Method keyMethod = SmallRyeConfig.class.getDeclaredMethod("getConfigMappingClass", Class.class);
        keyMethod.setAccessible(true);
        Class<?> keyClass = (Class<?>) keyMethod.invoke(config, MyConfig.class);

        Map<String, Object> inner = new HashMap<>();
        inner.put("my.prefix", mockMapping);
        mappings.put(keyClass, inner);

        // --------------------------------------------------------------------
        // 1. Successful lookup – the returned instance must be the same mock.
        // --------------------------------------------------------------------
        MyConfig result = config.getConfigMapping(MyConfig.class, "my.prefix");
        assertSame("The mapping returned by getConfigMapping must be the one stored in the internal map",
                mockMapping, result);

        // --------------------------------------------------------------------
        // 2. Prefix not present – expect a ConfigException (runtime exception) with a
        //    message that mentions the missing prefix.
        // --------------------------------------------------------------------
        try {
            config.getConfigMapping(MyConfig.class, "unknown.prefix");
            fail("Expected an exception because the prefix does not exist");
        } catch (RuntimeException e) {
            assertThat("Exception message should contain the missing prefix",
                    e.getMessage(), containsString("unknown.prefix"));
        }

        // --------------------------------------------------------------------
        // 3. Mapping class not present – expect a ConfigException whose message
        //    contains the fully‑qualified name of the missing class.
        // --------------------------------------------------------------------
        try {
            config.getConfigMapping(OtherConfig.class, "any");
            fail("Expected an exception because the mapping class is not registered");
        } catch (RuntimeException e) {
            assertThat("Exception message should contain the missing mapping class name",
                    e.getMessage(), containsString(OtherConfig.class.getName()));
        }
    }
}
