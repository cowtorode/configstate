package io.github.cowtorode;

import com.velocitypowered.api.event.EventTask;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.connection.LoginEvent;
import com.velocitypowered.api.event.connection.PreLoginEvent;
import com.velocitypowered.api.event.player.PlayerChannelRegisterEvent;
import com.velocitypowered.api.event.player.PlayerChannelUnregisterEvent;
import com.velocitypowered.api.event.player.PlayerChooseInitialServerEvent;
import com.velocitypowered.api.event.player.configuration.*;
import com.velocitypowered.api.proxy.Player;
import org.slf4j.Logger;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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

	private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("mm:ss.SSS");

	private String now() {
		return LocalDateTime.now().format(formatter);
	}

	@Subscribe
	private void onPreLogin(PreLoginEvent event) {
		logger.info("PreLoginEvent at {} (user={})", now(), event.getUsername());
	}

	@Subscribe
	private void onLogin(LoginEvent event) {
		logger.info("LoginEvent at {} (user={})", now(), event.getPlayer().getUsername());
	}

	@Subscribe
	private void onRegister(PlayerChannelRegisterEvent event) {
		logger.info("PlayerChannelRegisterEvent at {} (user={})", now(), event.getPlayer().getUsername());
	}

	@Subscribe
	private void onUnregister(PlayerChannelUnregisterEvent event) {
		logger.info("PlayerChannelUnregisterEvent at {} (user={})", now(), event.getPlayer().getUsername());
	}

	@Subscribe
	private void onChoose(PlayerChooseInitialServerEvent event) {
		logger.info("PlayerChooseInitialServerEvent at {} (user={})", now(), event.getPlayer().getUsername());
	}

	@Subscribe
	private void onEnterConfig(PlayerEnterConfigurationEvent event) {
		logger.info("PlayerEnterConfigurationEvent at {} (user={})", now(), event.player().getUsername());
	}

	@Subscribe
	private void onEnteredConfig(PlayerEnteredConfigurationEvent event) {
		logger.info("PlayerEnteredConfigurationEvent at {} (user={})", now(), event.player().getUsername());
	}

	@Subscribe
	private void onFinishConfig(PlayerFinishConfigurationEvent event) {
		logger.info("PlayerFinishConfigurationEvent at {} (user={})", now(), event.player().getUsername());
	}

	@Subscribe
	private void onFinishedConfig(PlayerFinishedConfigurationEvent event) {
		logger.info("PlayerFinishedConfigurationEvent at {} (user={})", now(), event.player().getUsername());
	}

	@Subscribe
	private EventTask onConfiguration(PlayerConfigurationEvent event) {
		Player player = event.player();
		UUID uuid = player.getUniqueId();

		logger.info("PlayerConfigurationEvent at {} (user={})", now(), event.player().getUsername());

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
