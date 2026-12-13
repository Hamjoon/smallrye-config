package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValueImpl; // concrete implementation
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getExtendedExpressionHandler_13_SBTest {

    @Test
    public void testGetExtendedExpressionHandler() {
        // case 1: a non‑null handler is supplied
        ConfigValue cvWithHandler = new ConfigValueImpl(
                "my.prop",                 // name
                "myValue",                 // value
                "mySource",                // source name
                100,                       // source ordinal
                null,                      // ConfigSource (not needed for this test)
                null,                      // profile
                null,                      // expression
                "myExtendedHandler"        // extendedExpressionHandler
        );
        assertEquals("myExtendedHandler", cvWithHandler.getExtendedExpressionHandler());

        // case 2: the handler is null – the method should simply return null
        ConfigValue cvWithoutHandler = new ConfigValueImpl(
                "other.prop",
                "otherValue",
                "otherSource",
                200,
                null,
                null,
                null,
                null                       // extendedExpressionHandler = null
        );
        assertNull(cvWithoutHandler.getExtendedExpressionHandler());
    }
}
