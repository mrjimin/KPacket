package com.github.mrjimin.kpacket.api.nms.listener

import com.github.mrjimin.kpacket.api.event.PacketEvent
import com.github.mrjimin.kpacket.api.event.PacketEventBus
import io.netty.channel.ChannelDuplexHandler
import io.netty.channel.ChannelHandlerContext
import io.netty.channel.ChannelPromise
import org.bukkit.entity.Player

abstract class PacketChannelHandler(
    protected val player: Player
) : ChannelDuplexHandler() {

    override fun channelRead(ctx: ChannelHandlerContext, msg: Any) {
        val event = inbound(msg, player)

        if (event != null) {
            PacketEventBus.dispatch(event)
            if (event.isCancelled()) return
        }

        super.channelRead(ctx, msg)
    }

    override fun write(ctx: ChannelHandlerContext, msg: Any, promise: ChannelPromise) {
        val result = outbound(msg, player) ?: run {
            super.write(ctx, msg, promise)
            return
        }

        val event = when (result) {
            is OutboundHandlerResult.Drop -> result.event
            is OutboundHandlerResult.Forward -> result.event
        }

        PacketEventBus.dispatch(event)

        if (event.isCancelled()) return

        if (result is OutboundHandlerResult.Forward) {
            super.write(ctx, result.packetFactory(), promise)
        }
    }


/*    override fun write(ctx: ChannelHandlerContext, msg: Any, promise: ChannelPromise) {
        val event = outbound(msg, player)

        if (event != null) {
            PacketEventBus.dispatch(event)
            if (event.isCancelled()) return
        }

        super.write(ctx, msg, promise)
    }*/

    protected abstract fun inbound(packet: Any, player: Player): PacketEvent?
    protected abstract fun outbound(packet: Any, player: Player): OutboundHandlerResult?

}