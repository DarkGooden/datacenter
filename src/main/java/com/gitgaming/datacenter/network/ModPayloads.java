package com.gitgaming.datacenter.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModPayloads {
    private ModPayloads() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(TerminalContentsPayload.TYPE, TerminalContentsPayload.STREAM_CODEC,
                TerminalContentsPayload::handle);
        registrar.playToClient(TerminalMessagePayload.TYPE, TerminalMessagePayload.STREAM_CODEC,
                TerminalMessagePayload::handle);
        registrar.playToServer(TerminalActionPayload.TYPE, TerminalActionPayload.STREAM_CODEC,
                TerminalActionPayload::handle);
        registrar.playToClient(SanStatePayload.TYPE, SanStatePayload.STREAM_CODEC, SanStatePayload::handle);
        registrar.playToServer(SanActionPayload.TYPE, SanActionPayload.STREAM_CODEC, SanActionPayload::handle);
        registrar.playToServer(OpenServerPayload.TYPE, OpenServerPayload.STREAM_CODEC, OpenServerPayload::handle);
    }
}
