package io.github.miig1.flecheiro;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class FlechaItem extends ArrowItem {
    public FlechaItem(Properties p) {
        super(p);
    }

    @Override
    public AbstractArrow createArrow(Level level, ItemStack municao, LivingEntity atirador, ItemStack arma) {
        return new FlechaEntity(level, atirador, municao.copyWithCount(1), arma);
    }

    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction dir) {
        FlechaEntity f = new FlechaEntity(level, pos.x(), pos.y(), pos.z(), stack.copyWithCount(1), null);
        f.pickup = AbstractArrow.Pickup.ALLOWED;
        return f;
    }
}
