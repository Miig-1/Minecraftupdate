package io.github.miig1.flecheiro.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class ConjuradorEstado extends LivingEntityRenderState {
    /** Ticks desde o inicio do feitico (0 quando nao esta conjurando). */
    float conjuro;
}
