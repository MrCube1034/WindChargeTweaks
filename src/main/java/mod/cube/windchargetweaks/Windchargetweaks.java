package mod.cube.windchargetweaks;

import mod.cube.windchargetweaks.config.ModConfig;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.Permissions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Windchargetweaks implements ModInitializer {
    public static final String MOD_ID = "wcptweaks";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info(MOD_ID + " Started.");

        ModConfig.load();

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("wcptweaks")
                        .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                        .then(Commands.literal("reload")
                                .executes(ctx -> {
                                    boolean ok = ModConfig.load();
                                    if (ok) {
                                        ModConfig cfg = ModConfig.get();
                                        ctx.getSource().sendSuccess(
                                                () -> Component.literal(
                                                        "Reloaded WindCharge&PearlTweaks.json"
                                                ),
                                                true
                                        );
                                        return 1;
                                    }
                                    ctx.getSource().sendFailure(
                                            Component.literal("Failed to reload WindCharge&PearlTweaks.json; check server logs.")
                                    );
                                    return 0;
                                })
                        )
                )
        );

    }
}
