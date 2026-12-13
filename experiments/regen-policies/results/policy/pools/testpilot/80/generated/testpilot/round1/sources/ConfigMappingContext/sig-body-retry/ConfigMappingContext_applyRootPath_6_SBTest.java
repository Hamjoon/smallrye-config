package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigMappingContext_applyRootPath_6_SBTest {

    @Test
    public void testApplyRootPath() throws Exception {
        // Create a fresh context instance using the simplest public constructor.
        // We pass a null SmallRyeConfig (the method under test does not use it)
        // and an empty map for the required second argument.
        ConfigMappingContext context = new ConfigMappingContext(
                /* config */ null,
                /* classToPrefixMap */ Collections.emptyMap()
        );

        // First scenario: a normal non‑null root path
        String rootPath = "my.root.path";
        String returned = context.applyRootPath(rootPath);
        assertEquals("applyRootPath should return the supplied value", rootPath, returned);

        // Verify the internal field was updated via reflection
        Field field = ConfigMappingContext.class.getDeclaredField("rootPath");
        field.setAccessible(true);
        Object internalValue = field.get(context);
        assertEquals("Internal rootPath field should be set to the supplied value", rootPath, internalValue);

        // Second scenario: null root path – the method should accept it and store null
        String nullPath = null;
        String returnedNull = context.applyRootPath(nullPath);
        assertNull("applyRootPath should return null when supplied null", returnedNull);

        Object internalNull = field.get(context);
        assertNull("Internal rootPath field should be null after applying null", internalNull);
    }
}
