package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getExtendedExpressionHandler_13_STest {

    @Test
    public void testGetExtendedExpressionHandler() {
        // ConfigValue with an explicit extended expression handler
        ConfigValue withHandler = ConfigValue.builder()
                .withName("my.prop")
                .withValue("someValue")
                .withRawValue("someValue")
                .withSourceName("mySource")
                .withSourceOrdinal(100)
                .withProfile("dev")
                .withExpression("${my.prop}")
                .withExtendedExpressionHandler("com.example.MyHandler")
                .build();

        assertEquals("com.example.MyHandler", withHandler.getExtendedExpressionHandler());

        // ConfigValue without an extended expression handler (should be null)
        ConfigValue withoutHandler = ConfigValue.builder()
                .withName("other.prop")
                .withValue("otherValue")
                .withRawValue("otherValue")
                .withSourceName("otherSource")
                .withSourceOrdinal(200)
                .build();

        assertNull(withoutHandler.getExtendedExpressionHandler());
    }
}
