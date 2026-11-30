package com.sighs.apricityjs;

import org.junit.jupiter.api.Test;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GraalJsProbeTest {
    @Test
    void evaluatesFixedGraalJsProbe() {
        assertEquals(42, GraalJsProbe.runSmokeTest());
    }

    @Test
    void evaluatesFixedProbeFromFinalShadedJar() throws Exception {
        String shadedJar = System.getProperty("apricityjs.shadedJar");
        assertNotNull(shadedJar, "Gradle must provide the final shaded jar path");

        URL jarUrl = Path.of(shadedJar).toUri().toURL();
        try (URLClassLoader isolatedLoader = new URLClassLoader(
                new URL[]{jarUrl}, ClassLoader.getPlatformClassLoader())) {
            Class<?> probeClass = Class.forName(
                    "com.sighs.apricityjs.GraalJsProbe", true, isolatedLoader);
            Object result = probeClass.getMethod("runSmokeTest").invoke(null);
            assertEquals(42, result);
        }
    }
}