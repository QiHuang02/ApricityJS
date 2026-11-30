package com.sighs.apricityjs;

import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.HostAccess;

/**
 * Development-only smoke probe for verifying the shaded GraalJS runtime.
 * This is not a user-facing script execution API.
 */
public final class GraalJsProbe {
    private static final String PROBE_SCRIPT = "ajs.log('probe'); 40 + 2";

    private GraalJsProbe() {
    }

    /**
     * Executes a fixed, side-effect-limited script for AutoJS verification.
     * Only the exported {@code ajs.log(String)} method is available to guest JS.
     *
     * @return the result of the fixed arithmetic assertion (42)
     */
    public static int runSmokeTest() {
        try (Context context = Context.newBuilder("js")
                .allowHostAccess(HostAccess.EXPLICIT)
                .allowHostClassLookup(className -> false)
                .build()) {
            context.getBindings("js").putMember("ajs", new ProbeApi());
            int result = context.eval("js", PROBE_SCRIPT).asInt();
            if (result != 42) {
                throw new IllegalStateException("Unexpected GraalJS smoke-test result: " + result);
            }
            return result;
        }
    }

    public static final class ProbeApi {
        @HostAccess.Export
        public void log(String message) {
            System.out.println("[ApricityJS GraalJS probe] " + message);
        }
    }
}