package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SmallRyeConfigBuilder_addDiscoveredSecretKeysHandlers_5_SBTest {

    @Test
    public void testAddDiscoveredSecretKeysHandlers() throws Exception {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Verify the internal flag is false before the method call
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredSecretKeysHandlers");
        flagField.setAccessible(true);
        assertFalse("Flag should be false before calling addDiscoveredSecretKeysHandlers()", 
                    (boolean) flagField.get(builder));

        // Invoke the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredSecretKeysHandlers();

        // The method should return the same builder instance (fluent API)
        assertSame("Method should return the same builder instance", builder, returned);

        // Verify the internal flag is now true
        assertTrue("Flag should be true after calling addDiscoveredSecretKeysHandlers()", 
                   (boolean) flagField.get(builder));
    }
}
