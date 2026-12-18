package com.toggleresourcepack;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Shared constants. Loader entry points live in the loader-specific classes next to this one. */
public final class ToggleResourcePackMod {
    public static final String MOD_ID = "toggle-resource-pack";
    public static final int SLOT_COUNT = 9;
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private ToggleResourcePackMod() {}
}
