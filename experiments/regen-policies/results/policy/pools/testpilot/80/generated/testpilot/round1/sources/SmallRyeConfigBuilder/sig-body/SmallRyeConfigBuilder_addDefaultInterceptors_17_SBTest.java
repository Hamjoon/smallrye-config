package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDefaultInterceptors_17_SBTest {

    @Test
    public void testAddDefaultInterceptors() throws Exception {
        // Create a fresh builder – the internal flag should be false by default
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDefaultInterceptors");
        flagField.setAccessible(true);
        assertFalse("addDefaultInterceptors flag must be false before the call",
                (Boolean) flagField.get(builder));

        // Invoke the method under test
        SmallRyeConfigBuilder returned = builder.addDefaultInterceptors();

        // The method must be fluent – it should return the same builder instance
        assertSame("addDefaultInterceptors should return the same builder instance", builder, returned);

        // After the call the internal flag must be true
        assertTrue("addDefaultInterceptors flag must be true after the call",
                (Boolean) flagField.get(builder));
    }
}
