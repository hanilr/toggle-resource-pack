package com.toggleresourcepack.platform;

/** Holder for the active {@link Platform}, set once by the loader entry point. */
public final class Platforms {
    private static volatile Platform current;

    private Platforms() {}

    public static void set(Platform platform) {
        current = platform;
    }

    public static Platform get() {
        Platform platform = current;
        if (platform == null) {
            throw new IllegalStateException("Platform has not been initialized by the loader entry point");
        }
        return platform;
    }
}
