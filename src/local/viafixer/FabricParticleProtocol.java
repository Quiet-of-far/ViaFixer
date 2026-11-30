/*
 * This file is part of ViaFabric - https://github.com/ViaVersion/ViaFabric
 * Copyright (C) 2018-2026 ViaVersion and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package local.viafixer;

import com.viaversion.viaversion.api.connection.ProtocolInfo;
import com.viaversion.viaversion.api.protocol.packet.State;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.protocol.AbstractSimpleProtocol;
import com.viaversion.viaversion.protocols.v1_21_5to1_21_6.packet.ServerboundConfigurationPackets1_21_6;
import com.viaversion.viaversion.util.Key;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class FabricParticleProtocol extends AbstractSimpleProtocol {
    public static final FabricParticleProtocol INSTANCE = createProtocol();

    private static FabricParticleProtocol createProtocol() {
        final FabricParticleProtocol protocol = new FabricParticleProtocol();
        protocol.initialize();
        return protocol;
    }

    private static final String EXTENDED_PARTICLE_CHANNEL = "fabric:extended_block_state_particle_effect_sync";

    private FabricParticleProtocol() {
    }

    @Override
    protected void registerPackets() {
        // Prevent Fabric from sending extended particle packets over a translated connection.
        // See https://github.com/ViaVersion/ViaFabric/issues/428
        registerServerbound(State.CONFIGURATION, ServerboundConfigurationPackets1_21_6.CUSTOM_PAYLOAD, wrapper -> {
            final ProtocolInfo info = wrapper.user().getProtocolInfo();
            final ProtocolVersion clientVersion = info.protocolVersion();
            // This handler runs before translation, so older configuration packet IDs do not apply.
            if (!ProtocolVersion.v1_21_6.equals(info.serverProtocolVersion())
                || clientVersion.olderThan(ProtocolVersion.v1_21_5) || clientVersion.equals(ProtocolVersion.v1_21_6)) {
                return;
            }

            final String channel = Key.namespaced(wrapper.passthrough(Types.STRING));
            if (!channel.equals("minecraft:register") && !channel.equals("minecraft:unregister")) {
                return;
            }

            final byte[] data = wrapper.passthrough(Types.SERVERBOUND_CUSTOM_PAYLOAD_DATA);
            final List<String> channels = new ArrayList<>(Arrays.asList(new String(data, StandardCharsets.UTF_8).split("\0")));
            if (channels.removeIf(EXTENDED_PARTICLE_CHANNEL::equals)) {
                if (channels.isEmpty()) {
                    wrapper.cancel();
                } else {
                    wrapper.set(Types.SERVERBOUND_CUSTOM_PAYLOAD_DATA, 0, String.join("\0", channels).getBytes(StandardCharsets.UTF_8));
                }
            }
        });
    }

    @Override
    protected void applySharedRegistrations() {
        // The ViaVersion pipeline already tracks connection state.
    }
}
