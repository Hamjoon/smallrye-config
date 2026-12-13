package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.Assert.*;

public class DotEnvConfigSourceProviderTest {

    private String originalUserDir;

    @Before
    public void setUp() {
        // Preserve original user.dir to restore later
        originalUserDir = System.getProperty("user.dir");
    }

    @After
    public void tearDown() {
        // Restore original user.dir
        System.setProperty("user.dir", originalUserDir);
    }

    /**
     * Helper to create a temporary .env file in a temporary directory and point user.dir to it.
     */
    private Path createTempEnvFile(String content) throws IOException {
        Path tempDir = Files.createTempDirectory("dotenv-test");
        // Ensure the provider will look for ".env" inside this directory
        System.setProperty("user.dir", tempDir.toAbsolutePath().toString());
        Path envFile = tempDir.resolve(".env");
        Files.write(envFile, content.getBytes());
        return envFile;
    }

    @Test
    public void testPublicMethodSignatures() {
        // Verify that the expected public methods exist with correct signatures
        Method[] methods = DotEnvConfigSourceProvider.class.getDeclaredMethods();
        boolean hasDefaultCtor = false;
        boolean hasStringCtor = false;
        boolean hasGetConfigSources = false;
        boolean hasDotEnvSourcesClassLoader = false;
        boolean hasDotEnvSourcesLocation = false;

        for (Method m : methods) {
            if (m.getName().equals("<init>") && m.getParameterCount() == 0) {
                hasDefaultCtor = true;
            }
            if (m.getName().equals("<init>") && m.getParameterCount() == 1 &&
                m.getParameterTypes()[0] == String.class) {
                hasStringCtor = true;
            }
            if (m.getName().equals("getConfigSources") && Modifier.isPublic(m.getModifiers())) {
                Class<?>[] p = m.getParameterTypes();
                if (p.length == 1 && p[0] == ClassLoader.class) {
                    hasGetConfigSources = true;
                }
            }
            if (m.getName().equals("dotEnvSources") && Modifier.isStatic(m.getModifiers())) {
                Class<?>[] p = m.getParameterTypes();
                if (p.length == 1 && p[0] == ClassLoader.class) {
                    hasDotEnvSourcesClassLoader = true;
                } else if (p.length == 2 && p[0] == String.class && p[1] == ClassLoader.class) {
                    hasDotEnvSourcesLocation = true;
                }
            }
        }

        assertTrue("Default constructor should exist", hasDefaultCtor);
        assertTrue("String-arg constructor should exist", hasStringCtor);
        assertTrue("public List<ConfigSource> getConfigSources(ClassLoader) should exist", hasGetConfigSources);
        assertTrue("public static List<ConfigSource> dotEnvSources(ClassLoader) should exist", hasDotEnvSourcesClassLoader);
        assertTrue("public static List<ConfigSource> dotEnvSources(String, ClassLoader) should exist", hasDotEnvSourcesLocation);
    }

    @Test
    public void testLoadConfigSourcesFromExistingEnvFile() throws IOException {
        // Create a temporary .env file with a simple key/value pair
        Path envFile = createTempEnvFile("FOO=bar\nBAZ=qux");

        // Use the default constructor which will resolve the .env file in the temporary directory
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();

        List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());
        assertNotNull("Config source list must not be null", sources);
        assertFalse("Config source list should contain at least one source", sources.isEmpty());

        // The first source should be the EnvConfigSource created from our file
        ConfigSource cs = sources.get(0);
        assertEquals("FOO", cs.getValue("FOO"));
        assertEquals("bar", cs.getValue("FOO"));
        assertEquals("BAZ", cs.getValue("BAZ"));
        assertEquals("qux", cs.getValue("BAZ"));

        // Verify ordinal is the one supplied by the provider (295)
        assertEquals(295, cs.getOrdinal());

        // Verify that the name contains the URL of the .env file
        URL url = envFile.toUri().toURL();
        assertTrue("ConfigSource name should contain the source URL",
                cs.getName().contains(url.toString()));
    }

    @Test
    public void testLoadConfigSourcesWithCustomLocation() throws IOException {
        // Create a temporary file with custom name and content
        Path customFile = Files.createTempFile("custom", ".env");
        Files.write(customFile, "MY_KEY=my_value".getBytes());

        String location = customFile.toUri().toString();
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(location);

        List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());
        assertNotNull(sources);
        assertEquals(1, sources.size());

        ConfigSource cs = sources.get(0);
        assertEquals("my_value", cs.getValue("MY_KEY"));
        assertEquals(295, cs.getOrdinal());
        assertTrue(cs.getName().contains(location));
    }

    @Test
    public void testGetConfigSourcesWhenLocationIsNull() {
        // Simulate a situation where getDotEnvFile returns null (e.g., .env is a directory)
        // We achieve this by creating a directory named ".env" in a temporary user.dir

        Path tempDir = null;
        try {
            tempDir = Files.createTempDirectory("dotenv-dir-test");
            System.setProperty("user.dir", tempDir.toAbsolutePath().toString());
            Path envDir = tempDir.resolve(".env");
            Files.createDirectory(envDir); // now .env is a directory, getDotEnvFile will return null

            DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
            List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());

            // Expect an empty list – no config source should be loaded
            assertNotNull(sources);
            assertTrue("When location is null, config sources list should be empty", sources.isEmpty());
        } catch (IOException e) {
            fail("Unexpected IOException while setting up test: " + e.getMessage());
        } finally {
            // Cleanup the temporary directory
            if (tempDir != null) {
                try {
                    Files.walk(tempDir)
                            .sorted((a, b) -> b.compareTo(a)) // delete children first
                            .forEach(p -> {
                                try {
                                    Files.deleteIfExists(p);
                                } catch (IOException ignored) {
                                }
                            });
                } catch (IOException ignored) {
                }
            }
        }
    }

    @Test
    public void testStaticHelperMethodsDelegateCorrectly() throws IOException {
        // Create a temporary .env file
        Path envFile = createTempEnvFile("STATIC_KEY=static_val");

        // Test dotEnvSources(ClassLoader)
        List<ConfigSource> list1 = DotEnvConfigSourceProvider.dotEnvSources(getClass().getClassLoader());
        assertNotNull(list1);
        assertFalse(list1.isEmpty());
        ConfigSource cs1 = list1.get(0);
        assertEquals("static_val", cs1.getValue("STATIC_KEY"));

        // Test dotEnvSources(String, ClassLoader) with an explicit location
        Path anotherFile = Files.createTempFile("another", ".env");
        Files.write(anotherFile, "ANOTHER_KEY=another_val".getBytes());
        String location = anotherFile.toUri().toString();

        List<ConfigSource> list2 = DotEnvConfigSourceProvider.dotEnvSources(location, getClass().getClassLoader());
        assertNotNull(list2);
        assertEquals(1, list2.size());
        ConfigSource cs2 = list2.get(0);
        assertEquals("another_val", cs2.getValue("ANOTHER_KEY"));
        assertTrue(cs2.getName().contains(location));
    }

    @Test
    public void testPrivateGetDotEnvFileViaReflection() throws Exception {
        // Create a temporary file named ".env"
        Path envFile = Files.createTempFile(".env", "tmp");
        Files.write(envFile, "KEY=val".getBytes());

        // Temporarily set user.dir to the parent directory of the file
        System.setProperty("user.dir", envFile.getParent().toAbsolutePath().toString());

        // Access private static method getDotEnvFile
        Method method = DotEnvConfigSourceProvider.class.getDeclaredMethod("getDotEnvFile", String.class);
        method.setAccessible(true);
        String result = (String) method.invoke(null, ".env");
        assertNotNull("Result should be a non‑null URI string when file exists", result);
        assertTrue("Result should contain the file name", result.endsWith(".env"));

        // Create a directory named ".env" and ensure method returns null
        Path envDir = envFile.getParent().resolve(".env_dir");
        Files.createDirectory(envDir);
        // Invoke with the directory name; expecting null because Files.isDirectory returns true
        String nullResult = (String) method.invoke(null, envDir.getFileName().toString());
        assertNull("When the path points to a directory, method should return null", nullResult);
    }

    @Test
    public void testLoadConfigSourceThrowsIOExceptionHandledGracefully() {
        // Provide a location that points to a non‑existent file to trigger IOException inside loadConfigSource
        String bogusLocation = URI.create("file:///nonexistent/path/to/.env").toString();
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(bogusLocation);

        // The provider should not propagate the IOException; it should return an empty list
        List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());
        assertNotNull(sources);
        assertTrue("When the file cannot be read, config sources list should be empty", sources.isEmpty());
    }
}
