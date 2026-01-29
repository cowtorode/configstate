package io.github.cowtorode;

import com.velocitypowered.api.proxy.messages.ChannelIdentifier;
import com.velocitypowered.api.proxy.messages.ChannelMessageSink;
import com.velocitypowered.api.proxy.messages.PluginMessageEncoder;
import org.slf4j.Logger;

public class ChannelWriterDebug implements ChannelWriter {
	private final Logger logger;
	private final ChannelIdentifier channel;

	public ChannelWriterDebug(Logger logger, ChannelIdentifier channel) {
		this.logger = logger;
		this.channel = channel;
	}

	@Override
	public void write(ChannelMessageSink destination, PluginMessageEncoder encoder) {
		destination.sendPluginMessage(channel, encoder);
		logger.info("Wrote plugin message (destination={})", destination);
	}
}
