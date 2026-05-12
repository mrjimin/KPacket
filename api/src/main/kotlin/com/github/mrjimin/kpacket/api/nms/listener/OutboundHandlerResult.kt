package com.github.mrjimin.kpacket.api.nms.listener

import com.github.mrjimin.kpacket.api.event.PacketEvent

sealed class OutboundHandlerResult {
    class Forward(val event: PacketEvent, val packetFactory: () -> Any) : OutboundHandlerResult()
    class Drop(val event: PacketEvent) : OutboundHandlerResult()
}