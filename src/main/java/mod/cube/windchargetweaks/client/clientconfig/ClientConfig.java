package mod.cube.windchargetweaks.client.clientconfig;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import mod.cube.windchargetweaks.client.ConfigScreen;
import mod.cube.windchargetweaks.config.ModConfig;

public class ClientConfig implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> new ConfigScreen(parent, ModConfig.get());
    }
}
