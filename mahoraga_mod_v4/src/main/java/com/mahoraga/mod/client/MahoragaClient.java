package com.mahoraga.mod.client;

import com.mahoraga.mod.registry.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.entity.EntityRenderers;

public class MahoragaClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRenderers.register(ModEntities.MAHORAGA, MahoragaRenderer::new);
        EntityRenderers.register(ModEntities.IMMORTAL_MAHORAGA, MahoragaRenderer::new);
        EntityRenderers.register(ModEntities.DIVINE_SLASH, DivineSlashRenderer::new);
    }
}
