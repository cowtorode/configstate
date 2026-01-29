package io.github.cowtorode;

import com.velocitypowered.api.proxy.messages.ChannelMessageSink;
import com.velocitypowered.api.proxy.messages.PluginMessageEncoder;

public interface ChannelWriter {
	void write(ChannelMessageSink destination, PluginMessageEncoder encoder);
}
