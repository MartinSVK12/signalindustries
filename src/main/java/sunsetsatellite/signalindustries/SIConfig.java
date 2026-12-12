package sunsetsatellite.signalindustries;

import net.minecraft.core.block.Block;
import net.minecraft.core.item.Item;
import sunsetsatellite.signalindustries.util.config.TomlConfigHandler;
import sunsetsatellite.signalindustries.util.config.Toml;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static sunsetsatellite.signalindustries.SignalIndustries.MOD_ID;

public class SIConfig {
    private static final int blockIdStart = 1200;
    private static final int itemIdStart = 17100;
    public static final TomlConfigHandler config;

	public static final int signaliteGeodeChance;
	public static final int ironMeteorChance;
	public static final int signaliteMeteorChance;
	public static final int dilithiumMeteorChance;
	public static final int obeliskChance;
	public static final double suitDamageCostMultiplier;
	public static final int wingsFlightCost;

    static {
		SignalIndustries.LOGGER.info("Loading SI config...");

        List<Field> blockFields = Arrays.stream(SIBlocks.class.getDeclaredFields()).filter((F) -> Block.class.isAssignableFrom(F.getType())).collect(Collectors.toList());
        List<Field> itemFields = Arrays.stream(SIItems.class.getDeclaredFields()).filter((F) -> Item.class.isAssignableFrom(F.getType())).collect(Collectors.toList());

        Toml defaultConfig = new Toml("Signal Industries configuration file.");
        defaultConfig.addCategory("BlockIDs");
        defaultConfig.addCategory("ItemIDs");
        defaultConfig.addCategory("EntityIDs");
        defaultConfig.addCategory("Other");
        //defaultConfig.addCategory("Experimental");
		defaultConfig.addCategory("These options can make the mod harder or easier to match your liking, or to adjust balance on public servers.","Balance");
        defaultConfig.addCategory("These options modify the world generation, the values for chances here are interpreted by the game as 1 in x. A config having the value of 10 would mean 1 in 10. Set any of these options to 0 to disable them, be careful though as completely disabling any of these might prevent you from progressing through the mod properly.", "WorldGen");
        //defaultConfig.addEntry("Experimental.enableDynamicChunkProvider", "Switches the vanilla BTA static provider with a new dynamic one, required for chunkloading to work.", false);
        defaultConfig.addEntry("Other.enableQuests", true);
        defaultConfig.addEntry("Other.totemsRequireOP", false);
        defaultConfig.addEntry("Other.eternityDimId", 3);
        defaultConfig.addEntry("Other.GuiId", 10);
        defaultConfig.addEntry("Other.machinePacketId", 113);
        defaultConfig.addEntry("Other.dilithiumMiningLevel", 4);
        defaultConfig.addEntry("Other.awakenedMiningLevel", 5);
        defaultConfig.addEntry("EntityIDs.infernalId", 100);
        defaultConfig.addEntry("EntityIDs.volatileCrystalId", 50);
        defaultConfig.addEntry("EntityIDs.energyOrbId", 51);
        defaultConfig.addEntry("EntityIDs.fallingMeteorId", 52);
        defaultConfig.addEntry("EntityIDs.sunbeamId", 53);
		defaultConfig.addEntry("EntityIDs.shockwaveId", 54);
		defaultConfig.addEntry("EntityIDs.realityTearId", 55);
		defaultConfig.addEntry("EntityIDs.satelliteId", 56);
        defaultConfig.addEntry("WorldGen.signaliteGeodeChance", "Default is 10.", 10);
        defaultConfig.addEntry("WorldGen.ironMeteorChance", "Default is 256", 256);
        defaultConfig.addEntry("WorldGen.signaliteMeteorChance", "Default is 512", 512);
        defaultConfig.addEntry("WorldGen.dilithiumMeteorChance", "Default is 1024", 1024);
        defaultConfig.addEntry("WorldGen.obeliskChance", "Default is 2048", 2048);
		defaultConfig.addEntry("Balance.suitDamageCostMultiplier", "Default is 1.0", 1.0);
		defaultConfig.addEntry("Balance.wingsFlightCost", "Default is 1", 1);

        int blockId = blockIdStart;
        int itemId = itemIdStart;
        for (Field blockField : blockFields) {
            defaultConfig.addEntry("BlockIDs." + blockField.getName(), blockId++);
        }
        for (Field itemField : itemFields) {
            defaultConfig.addEntry("ItemIDs." + itemField.getName(), itemId++);
        }

        config = new TomlConfigHandler(MOD_ID, new Toml("Signal Industries configuration file."), false);

        File configFile = config.getConfigFile();

        if (config.getConfigFile().exists()) {
            config.loadConfig();
            Toml rawConfig = config.getRawParsed();
            Toml blockToml = (Toml) rawConfig.get(".BlockIDs");
            Toml itemToml = (Toml) rawConfig.get(".ItemIDs");
            int maxBlocks = 0;
            int maxItems = 0;
            if (blockToml != null) {
                maxBlocks = blockToml.getOrderedKeys().size();
            }
            if (itemToml != null) {
                maxItems = itemToml.getOrderedKeys().size();
            }
            int newNextBlockId = blockIdStart + maxBlocks;
            int newNextItemId = itemIdStart + maxItems;
            SignalIndustries.LOGGER.info("Using {} block IDs and {} item IDs.", maxBlocks, maxItems);
            SignalIndustries.LOGGER.info("Next block ID will be {}, next item ID will be {}.", newNextBlockId, newNextItemId);
            boolean changed = false;

            for (Field F : blockFields) {
                if (!rawConfig.contains("BlockIDs." + F.getName())) {
                    rawConfig.addEntry("BlockIDs." + F.getName(), newNextBlockId++);
                    changed = true;
                }
            }
            for (Field F : itemFields) {
                if (!rawConfig.contains("ItemIDs." + F.getName())) {
                    rawConfig.addEntry("ItemIDs." + F.getName(), newNextItemId++);
                    changed = true;
                }
            }

            if (!rawConfig.contains(".WorldGen")) {
                rawConfig.addCategory("These options modify the world generation, the values for chances here are interpreted by the game as 1 in x. A config having the value of 10 would mean 1 in 10.", "WorldGen");
                changed = true;
            }

			if (!rawConfig.contains(".Balance")) {
				rawConfig.addCategory("These options can make the mod harder or easier to match your liking, or to adjust balance on public servers.","Balance");
				changed = true;
			}

            if (!rawConfig.contains("WorldGen.signaliteGeodeChance")) {
                rawConfig.addEntry("WorldGen.signaliteGeodeChance", "Default is 10", 10);
                changed = true;
            }

            if (!rawConfig.contains("WorldGen.ironMeteorChance")) {
                rawConfig.addEntry("WorldGen.ironMeteorChance", "Default is 256", 256);
                changed = true;
            }

            //fixme: on some systems, the raw config cannot be read apparently so it is constantly overriding the config with the defaults?
            if (!rawConfig.contains("WorldGen.signaliteMeteorChance")) {
                rawConfig.addEntry("WorldGen.signaliteMeteorChance", "Default is 512", 512);
                changed = true;
            }

            if (!rawConfig.contains("WorldGen.dilithiumMeteorChance")) {
                rawConfig.addEntry("WorldGen.dilithiumMeteorChance", "Default is 1024", 1024);
                changed = true;
            }

            if (!rawConfig.contains("WorldGen.obeliskChance")) {
                rawConfig.addEntry("WorldGen.obeliskChance", "Default is 2048", 2048);
                changed = true;
            }

            if (!rawConfig.contains("EntityIDs.infernalId")) {
                rawConfig.addEntry("EntityIDs.infernalId", 100);
                changed = true;
            }

            if (!rawConfig.contains("EntityIDs.volatileCrystalId")) {
                rawConfig.addEntry("EntityIDs.volatileCrystalId", 50);
                changed = true;
            }

            if (!rawConfig.contains("EntityIDs.energyOrbId")) {
                rawConfig.addEntry("EntityIDs.energyOrbId", 51);
                changed = true;
            }

            if (!rawConfig.contains("EntityIDs.fallingMeteorId")) {
                rawConfig.addEntry("EntityIDs.fallingMeteorId", 52);
                changed = true;
            }


            if (!rawConfig.contains("EntityIDs.sunbeamId")) {
                rawConfig.addEntry("EntityIDs.sunbeamId", 53);
                changed = true;
            }

			if(!rawConfig.contains("EntityIDs.shockwaveId")){
				defaultConfig.addEntry("EntityIDs.shockwaveId", 54);
				changed = true;
			}

			if(!rawConfig.contains("EntityIDs.realityTearId")){
				defaultConfig.addEntry("EntityIDs.realityTearId", 55);
				changed = true;
			}

			try {
				if (!rawConfig.contains("EntityIDs.satelliteId")) {
					defaultConfig.addEntry("EntityIDs.satelliteId", 56);
					changed = true;
				}
			} catch (NullPointerException e) {
				rawConfig.addEntry("EntityIDs.satelliteId", 56);
				changed = true;
			}

            /*try {
                if (!rawConfig.contains("Experimental.enableDynamicChunkProvider")) {
                    rawConfig.addEntry("Experimental.enableDynamicChunkProvider", false);
                    changed = true;
                }
            } catch (NullPointerException e) {
                rawConfig.addEntry("Experimental.enableDynamicChunkProvider", false);
                changed = true;
            }*/

            try {
                if (!rawConfig.contains("Other.enableQuests")) {
                    rawConfig.addEntry("Other.enableQuests", true);
                    changed = true;
                }
            } catch (NullPointerException e) {
                rawConfig.addEntry("Other.enableQuests", true);
                changed = true;
            }

            try {
                if (!rawConfig.contains("Other.totemsRequireOP")) {
                    rawConfig.addEntry("Other.totemsRequireOP", false);
                    changed = true;
                }
            } catch (NullPointerException e) {
                rawConfig.addEntry("Other.totemsRequireOP", false);
                changed = true;
            }

            if (!rawConfig.contains("Other.eternityDimId")) {
                rawConfig.addEntry("Other.eternityDimId", 3);
                changed = true;
            }

            if (!rawConfig.contains("Other.GuiId")) {
                rawConfig.addEntry("Other.GuiId", 10);
                changed = true;
            }

            if (!rawConfig.contains("Other.machinePacketId")) {
                rawConfig.addEntry("Other.machinePacketId", 113);
                changed = true;
            }

            if (!rawConfig.contains("Other.dilithiumMiningLevel")) {
                rawConfig.addEntry("Other.dilithiumMiningLevel", 4);
                changed = true;
            }

            if (!rawConfig.contains("Other.awakenedMiningLevel")) {
                rawConfig.addEntry("Other.awakenedMiningLevel", 5);
                changed = true;
            }

			if(!rawConfig.contains("Balance.suitDamageCostMultiplier")) {
				rawConfig.addEntry("Balance.suitDamageCostMultiplier", "Default is 1.0", 1.0);
				changed = true;
			}

			if(!rawConfig.contains("Balance.wingsFlightCost")) {
				rawConfig.addEntry("Balance.wingsFlightCost", "Default is 1", 1);
				changed = true;
			}

			config.setDefaults(rawConfig);
            if (changed) {
                config.writeConfig();
				SignalIndustries.LOGGER.info("Config updated.");
            }
			SignalIndustries.LOGGER.info("Config loaded successfully.");
			signaliteGeodeChance = config.getInt("WorldGen.signaliteGeodeChance");
			ironMeteorChance = config.getInt("WorldGen.ironMeteorChance");
			signaliteMeteorChance = config.getInt("WorldGen.signaliteMeteorChance");
			dilithiumMeteorChance = config.getInt("WorldGen.dilithiumMeteorChance");
			obeliskChance = config.getInt("WorldGen.obeliskChance");
			suitDamageCostMultiplier = config.getDouble("Balance.suitDamageCostMultiplier");
			wingsFlightCost = config.getInt("Balance.wingsFlightCost");
        } else {
            config.setDefaults(defaultConfig);
            try {
				SignalIndustries.LOGGER.info("No config file found! Generating default config...");
                //noinspection ResultOfMethodCallIgnored
                configFile.getParentFile().mkdirs();
                //noinspection ResultOfMethodCallIgnored
                configFile.createNewFile();
                config.writeConfig();
				SignalIndustries.LOGGER.info("Default config loaded successfully.");
				signaliteGeodeChance = config.getInt("WorldGen.signaliteGeodeChance");
				ironMeteorChance = config.getInt("WorldGen.ironMeteorChance");
				signaliteMeteorChance = config.getInt("WorldGen.signaliteMeteorChance");
				dilithiumMeteorChance = config.getInt("WorldGen.dilithiumMeteorChance");
				obeliskChance = config.getInt("WorldGen.obeliskChance");
				suitDamageCostMultiplier = config.getDouble("Balance.suitDamageCostMultiplier");
				wingsFlightCost = config.getInt("Balance.wingsFlightCost");
            } catch (IOException e) {
                throw new RuntimeException("Failed to generate config!", e);
            }
        }
    }

    public static int item(String cfgId) {
        return config.getInt("ItemIDs." + cfgId);
    }

    public static int block(String cfgId) {
        return config.getInt("BlockIDs." + cfgId);
    }
}
