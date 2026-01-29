package io.github.cowtorode;

import io.papermc.paper.connection.PlayerConnection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.PluginMessageListener;

public final class PaperTest extends JavaPlugin {
	@Override
	public void onEnable() {
		getServer().getMessenger().registerIncomingPluginChannel(this, "common:main", new PluginMessageListener() {
			@Override
			public void onPluginMessageReceived(String channel, PlayerConnection conn, byte[] data) {
				getLogger().info("Received play/config-state plugin message (channel=\" + channel + \")");
			}

			@Override
			public void onPluginMessageReceived(String channel, Player player, byte[] bytes) {
				getLogger().info("Received play-state plugin message (channel=\" + channel + \")");
			}
		});
	}
}
