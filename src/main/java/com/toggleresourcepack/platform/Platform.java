package com.toggleresourcepack.platform;

import java.nio.file.Path;

/**
 * Loader-specific services needed by shared code. Each mod loader entry point
 * supplies an implementation through {@link Platforms#set(Platform)}.
 */
public interface Platform {
    /** Directory where the loader keeps mod configuration files. */
    Path configDir();
}
