package com.mahoraga.mod.client;

import com.mahoraga.mod.MahoragaMod;
import com.mahoraga.mod.entity.MahoragaEntity;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;

public class MahoragaModel<T extends MahoragaEntity> extends DefaultedEntityGeoModel<T> {
    public MahoragaModel() {
        // Shared identical model, animations, and texture for BOTH Mahoraga and Immortal Mahoraga!
        super(MahoragaMod.id("mahoraga"));
    }
}
