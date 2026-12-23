package com.mahoraga.mod.client;

import com.mahoraga.mod.entity.DivineSlashProjectile;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class DivineSlashRenderer extends EntityRenderer<DivineSlashProjectile, EntityRenderState> {
    public DivineSlashRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }
}
