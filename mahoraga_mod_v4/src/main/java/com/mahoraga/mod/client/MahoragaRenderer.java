package com.mahoraga.mod.client;

import com.mahoraga.mod.entity.MahoragaEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.base.GeoRenderState;

public class MahoragaRenderer<T extends MahoragaEntity> extends GeoEntityRenderer<T, MahoragaRenderer.MahoragaRenderState> {
    public MahoragaRenderer(EntityRendererProvider.Context context) {
        super(context, new MahoragaModel<>());
        this.shadowRadius = 0.75f;
    }

    @Override
    public MahoragaRenderState createRenderState() {
        return new MahoragaRenderState();
    }

    public static class MahoragaRenderState extends LivingEntityRenderState implements GeoRenderState {
        private final java.util.Map<software.bernie.geckolib.constant.dataticket.DataTicket<?>, Object> dataMap = new java.util.IdentityHashMap<>();

        @Override
        public java.util.Map<software.bernie.geckolib.constant.dataticket.DataTicket<?>, Object> getDataMap() {
            return this.dataMap;
        }
    }
}
