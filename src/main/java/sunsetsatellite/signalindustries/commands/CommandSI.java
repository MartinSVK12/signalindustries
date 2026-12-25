package sunsetsatellite.signalindustries.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilderLiteral;
import net.minecraft.core.net.command.CommandManager;
import net.minecraft.core.net.command.CommandSource;
import sunsetsatellite.catalyst.Catalyst;
import sunsetsatellite.signalindustries.SIConfig;
import sunsetsatellite.signalindustries.SignalIndustries;

public class CommandSI implements CommandManager.CommandRegistry {
	@Override
	public void register(CommandDispatcher<CommandSource> dispatcher) {
		ArgumentBuilderLiteral<CommandSource> builder = ArgumentBuilderLiteral.literal("si");
		builder.then(ArgumentBuilderLiteral.<CommandSource>literal("info").executes(ctx -> {
			ctx.getSource().sendMessage(String.format("%s is %s", "signaliteGeodeChance", SIConfig.signaliteGeodeChance));
			ctx.getSource().sendMessage(String.format("%s is %s", "ironMeteorChance", SIConfig.ironMeteorChance));
			ctx.getSource().sendMessage(String.format("%s is %s", "signaliteMeteorChance", SIConfig.signaliteMeteorChance));
			ctx.getSource().sendMessage(String.format("%s is %s", "dilithiumMeteorChance", SIConfig.dilithiumMeteorChance));
			ctx.getSource().sendMessage(String.format("%s is %s", "obeliskChance", SIConfig.obeliskChance));
			ctx.getSource().sendMessage(String.format("%s is %s", "suitDamageCostMultiplier", SIConfig.suitDamageCostMultiplier));
			ctx.getSource().sendMessage(String.format("%s is %s", "wingsFlightCost", SIConfig.wingsFlightCost));
			if(SignalIndustries.DEBUG){
				ctx.getSource().sendMessage(String.format("Incoming packets: last 10s: %f, last tick: %d", Catalyst.INCOMING_PACKETS.getAverage(), Catalyst.INCOMING_PACKETS.getLast()));
				ctx.getSource().sendMessage(String.format("Outgoing packets: last 10s: %f, last tick: %d", Catalyst.OUTGOING_PACKETS.getAverage(), Catalyst.OUTGOING_PACKETS.getLast()));
				ctx.getSource().sendMessage(String.format("Outgoing slow packet: last 10s: %f, last tick: %d", Catalyst.OUTGOING_SLOW_PACKETS.getAverage(), Catalyst.OUTGOING_SLOW_PACKETS.getLast()));
				ctx.getSource().sendMessage("Top 5 most frequently received packets:");
				Catalyst.PACKET_COUNTS.entrySet().stream().sorted((a,b) -> Long.compare(b.getValue(), a.getValue())).limit(5).forEach(e -> ctx.getSource().sendMessage(String.format("%s: %d", e.getKey(), e.getValue())));
			}
			return Command.SINGLE_SUCCESS;
		}));
		dispatcher.register(builder);
	}
}
