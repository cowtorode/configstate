package io.github.cowtorode;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.messages.ChannelIdentifier;
import com.velocitypowered.api.proxy.messages.MinecraftChannelIdentifier;
import org.slf4j.Logger;

@Plugin(id = "test", name = "Test", version = "0.0.0-SNAPSHOT", authors = {"cowtorode"})
public class VelocityTest {
	private final ProxyServer server;
	private final Logger logger;

	private ChannelIdentifier mainChannel;
	private ChannelWriter mainOut;
	private ConfigStateListener heldPlayers;

	@Inject
	public VelocityTest(ProxyServer server, Logger logger) {
		this.server = server;
		this.logger = logger;
	}

	@Subscribe
	private void onInitialize(ProxyInitializeEvent event) {
		mainChannel = MinecraftChannelIdentifier.from("common:main");

		server.getChannelRegistrar().register(mainChannel);

		mainOut = new ChannelWriterDebug(logger, mainChannel);
		heldPlayers = new ConfigStateListener(logger, mainOut);

		server.getEventManager().register(this, heldPlayers);
		server.getCommandManager().register(server.getCommandManager().metaBuilder("test").build(), new TestCommand(mainOut));
	}
}
