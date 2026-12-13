package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.FileWriter;
import java.net.URL;
import java.util.Collections;
import java.util.Enumeration;

/**
 * Tests that {@link SmallRyeConfigBuilder#forClassLoader(ClassLoader)} correctly uses the supplied
 * {@link ClassLoader} when loading configuration resources.
 */
public class SmallRyeConfigBuilder_forClassLoader_16_STest {

    @Test
    public void testForClassLoader() throws Exception {
        // 1. Create a temporary properties file that mimics a MicroProfile config source.
        File tempPropFile = File.createTempFile("microprofile-config", ".properties");
        tempPropFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempPropFile)) {
            writer.write("test.prop=hello-from-custom-cl\n");
        }

        // 2. Build a custom ClassLoader that returns the URL of the temporary file when the
        //    expected resource name is requested.
        final URL propUrl = tempPropFile.toURI().toURL();
        ClassLoader customCl = new ClassLoader(this.getClass().getClassLoader()) {
            @Override
            public Enumeration<URL> getResources(String name) {
                if ("META-INF/microprofile-config.properties".equals(name)) {
                    return Collections.enumeration(Collections.singletonList(propUrl));
                }
                // delegate to parent for any other resource
                try {
                    return super.getResources(name);
                } catch (Exception e) {
                    return Collections.emptyEnumeration();
                }
            }
        };

        // 3. Build the configuration using the custom ClassLoader.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .forClassLoader(customCl)   // the method under test
                .addDefaultSources()       // ensure the builder looks for the default config source
                .build();

        // 4. Verify that the property defined in the temporary file is visible.
        String value = config.getValue("test.prop", String.class);
        assertEquals("hello-from-custom-cl", value);
    }
}
