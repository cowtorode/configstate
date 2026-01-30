package io.github.cowtorode;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.command.RawCommand;
import com.velocitypowered.api.proxy.Player;
import net.kyori.adventure.text.Component;

public class TestCommand implements RawCommand {
	private final ChannelWriter mainOut;

	public TestCommand(ChannelWriter mainOut) {
		this.mainOut = mainOut;
	}

	@Override
	public void execute(Invocation context) {
		CommandSource source = context.source();

		if (source instanceof Player player) {
			player.getCurrentServer().ifPresent(server -> {
				player.sendMessage(Component.text("Found server"));

				mainOut.write(server, encoder -> {
					encoder.writeUTF("Hello Command!");
				});
			});
		}
	}
}
