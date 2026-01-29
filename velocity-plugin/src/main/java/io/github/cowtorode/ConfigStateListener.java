package io.github.cowtorode;

import com.velocitypowered.api.event.EventTask;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.player.configuration.PlayerConfigurationEvent;
import com.velocitypowered.api.proxy.Player;
import org.slf4j.Logger;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import static com.velocitypowered.api.event.EventTask.withContinuation;

public class ConfigStateListener {
	private final Logger logger;
	private final ChannelWriter mainOut;
	private final Map<UUID, CompletableFuture<Void>> heldUuids;

	public ConfigStateListener(Logger logger, ChannelWriter mainOut) {
		this.logger = logger;
		this.mainOut = mainOut;
		this.heldUuids = new ConcurrentHashMap<>();
	}

	/**
	 * Holds the player in the configuration state if called before.
	 */
	public CompletableFuture<Void> hold(UUID uuid, long timeout, TimeUnit unit) {
		CompletableFuture<Void> releasedFuture = new CompletableFuture<>();

		releasedFuture.completeOnTimeout(null, timeout, unit);

		heldUuids.put(uuid, releasedFuture);
		return releasedFuture;
	}

	public void release(UUID uuid) {
		CompletableFuture<Void> future = heldUuids.remove(uuid);

		if (future != null) {
			future.complete(null);
		}
	}

	@Subscribe
	private EventTask onConfiguration(PlayerConfigurationEvent event) {
		Player player = event.player();
		UUID uuid = player.getUniqueId();

		logger.info("Player has begun configuration (uuid={},username={})", uuid, player.getUsername());

		CompletableFuture<Void> releasedFuture = hold(uuid, 10, TimeUnit.SECONDS);

		// Write message on configuration
		mainOut.write(event.server().getServer(), encoder -> {
			encoder.writeUTF("Hello World!");
		});

		// Complete when the releasedFuture completes
		return withContinuation(continuation -> releasedFuture.whenComplete((v, throwable) -> {
			if (throwable != null) {
				continuation.resumeWithException(throwable);
			} else {
				continuation.resume();
			}
		}));
	}

	@Subscribe
	private void onDisconnect(DisconnectEvent event) {
		Player player = event.getPlayer();

		release(player.getUniqueId());
	}
}
