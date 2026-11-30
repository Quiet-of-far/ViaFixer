package com.viaversion.viaversion.api.protocol;

/** Preserves the superclass name used by the original ViaFabric 1.21.6 builds. */
public abstract class AbstractSimpleProtocol extends com.viaversion.viaversion.protocol.AbstractSimpleProtocol {
    @Override
    protected void applySharedRegistrations() {
        // The legacy hostname parser only registers its own handshake handler.
    }
}
