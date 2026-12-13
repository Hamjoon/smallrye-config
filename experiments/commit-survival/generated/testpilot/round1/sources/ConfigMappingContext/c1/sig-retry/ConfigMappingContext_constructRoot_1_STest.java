package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.WithDefault;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigMappingContext#constructRoot(Class)}.
 */
public class ConfigMappingContext_constructRoot_1_STest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        @WithDefault("default-greeting")
        String greeting();
    }

    @ConfigMapping(prefix = "bad")
    public interface BadConfig {
        // No default – this property is required and will be missing in the mock Config
        String missing();
    }

    @Test
    public void testConstructRoot() {
        // --------------------------------------------------------------------
        // Successful construction of a valid config mapping
        // --------------------------------------------------------------------
        SmallRyeConfig goodConfig = Mockito.mock(SmallRyeConfig.class);
        // The mapping expects the key "my.greeting"
        Mockito.when(goodConfig.getValue("my.greeting", String.class)).thenReturn("hello");
        // Optional version is also used internally by SmallRye Config
        Mockito.when(goodConfig.getOptionalValue("my.greeting", String.class))
                .thenReturn(Optional.of("hello"));

        ConfigMappingContext goodContext = new ConfigMappingContext(goodConfig, null, null);
        MyConfig myRoot = goodContext.constructRoot(MyConfig.class);
        assertNotNull("Root instance must not be null", myRoot);
        assertEquals("hello", myRoot.greeting());

        // --------------------------------------------------------------------
        // Validation failure when a required property is missing
        // --------------------------------------------------------------------
        SmallRyeConfig badConfig = Mockito.mock(SmallRyeConfig.class);
        // The mapping expects the key "bad.missing". Simulate it being absent.
        Mockito.when(badConfig.getValue("bad.missing", String.class))
                .thenThrow(new NoSuchElementException());
        Mockito.when(badConfig.getOptionalValue("bad.missing", String.class))
                .thenReturn(Optional.empty());

        ConfigMappingContext badContext = new ConfigMappingContext(badConfig, null, null);
        try {
            badContext.constructRoot(BadConfig.class);
            fail("Expected ConfigValidationException because required property is missing");
        } catch (ConfigValidationException e) {
            // The exception message should contain the missing key
            assertThat(e.getMessage(), containsString("bad.missing"));
        }
    }
}
