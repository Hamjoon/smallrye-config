package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvConfigSource_hasPropertyName_4_SBTest {

    @Test
    public void testHasPropertyName() {
        // Create the source that reads from the real environment
        EnvConfigSource source = new EnvConfigSource();

        // A typical environment variable that is present on virtually all OSes
        assertTrue("Expected known env var 'PATH' to be present",
                source.hasPropertyName("PATH"));

        // An unlikely variable name – should not be present
        assertFalse("Expected unknown env var to be absent",
                source.hasPropertyName("THIS_ENV_VAR_DOES_NOT_EXIST_12345"));
    }
}
