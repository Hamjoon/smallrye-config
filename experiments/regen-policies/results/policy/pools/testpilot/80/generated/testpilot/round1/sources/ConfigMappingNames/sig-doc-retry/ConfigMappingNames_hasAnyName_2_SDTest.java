package io.smallrye.config;

import io.smallrye.config.ConfigMappingNames;
import org.junit.Test;
import java.util.Arrays;
import static org.junit.Assert.*;

public class ConfigMappingNames_hasAnyName_2_SDTest {

    @Test
    public void testHasAnyName() {
        // Create an instance of ConfigMappingNames because hasAnyName is not static
        ConfigMappingNames configMappingNames = new ConfigMappingNames();

        String mapping = "MyMapping";
        String rootPath = "my.root";
        String path = "sub";

        // name exactly matches the root path -> should be true
        assertTrue("Root path should be recognised",
                configMappingNames.hasAnyName(mapping, rootPath, path, Arrays.asList(rootPath)));

        // name matches the concatenation of root path and relative path -> should be true
        assertTrue("Combined root+path should be recognised",
                configMappingNames.hasAnyName(mapping, rootPath, path, Arrays.asList(rootPath + "." + path)));

        // names that do not match either the root path nor the combined path -> should be false
        assertFalse("Unrelated names must not be recognised",
                configMappingNames.hasAnyName(mapping, rootPath, path,
                        Arrays.asList("other.name", rootPath + ".other", "completely.unrelated")));
    }
}
