package io.github.miig1.flecheiro;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/** Flechas tematicas nas estruturas e nos mobs. */
public final class Mundo {
    private static ItemStack escolher(RandomSource r, String[] pontas, String... extras) {
        return new Flecha(pontas[r.nextInt(pontas.length)], extras[r.nextInt(extras.length)]).pilha(1);
    }

    private static ItemStack pocao(String ponta, PotionContents p) {
        return new Flecha(ponta, "potion_normal").pilha(1, p);
    }

    private static ItemStack tema(String tabela, RandomSource r) {
        if (tabela.equals("chests/jungle_temple_dispenser")) return pocao("flint", new PotionContents(Potions.POISON));
        if (r.nextFloat() > 0.6F) return null;
        if (tabela.startsWith("chests/jungle")) return pocao("stone", new PotionContents(Potions.POISON));
        if (tabela.startsWith("chests/bastion")) return escolher(r, new String[] {"gold"}, "none", "fire");
        if (tabela.equals("chests/pillager_outpost")) return escolher(r, new String[] {"iron"}, "none", "wind", "tnt");
        if (tabela.equals("chests/village/village_fletcher")) return escolher(r, new String[] {"stone", "copper", "iron"}, "none", "glow");
        if (tabela.contains("trial_chambers")) return escolher(r, new String[] {"copper"}, "wind", "none");
        if (tabela.contains("abandoned_camp")) return escolher(r, new String[] {"stone"}, "none", "dye_red", "dye_blue");
        return null;
    }

    /** Da a um mob recem-nascido uma aljava com a flecha do seu tema. */
    public static void equipar(Mob mob) {
        RandomSource r = mob.getRandom();
        if (r.nextFloat() > 0.25F) return;
        String tipo = net.minecraft.world.entity.EntityType.getKey(mob.getType()).getPath();
        ItemStack flecha = switch (tipo) {
            case "stray" -> escolher(r, new String[] {"stone", "iron"}, "ice");
            case "bogged" -> pocao("flint", new PotionContents(Potions.POISON));
            case "parched" -> pocao("stone", new PotionContents(Potions.WEAKNESS));
            case "skeleton" -> escolher(r, new String[] {"stone", "stone", "copper", "iron"}, "none");
            case "piglin" -> escolher(r, new String[] {"gold"}, "none", "fire");
            default -> null;
        };
        if (flecha != null) mob.setAttached(Flecheiro.ALJAVA, flecha);
    }

    private static boolean ehFlecha(ItemStack s) {
        return s.is(h -> h.value() == Items.ARROW || h.value() == Items.TIPPED_ARROW || h.value() == Items.SPECTRAL_ARROW);
    }

    static void registrar() {
        LootTableEvents.MODIFY_DROPS.register((tabela, contexto, itens) -> {
            if (tabela.unwrapKey().isEmpty()) return;
            String caminho = tabela.unwrapKey().get().identifier().getPath();
            ItemStack aljava = null;
            if (caminho.startsWith("entities/") && contexto.hasParameter(LootContextParams.THIS_ENTITY)) {
                Entity e = contexto.getOptional(LootContextParams.THIS_ENTITY);
                aljava = e.getAttached(Flecheiro.ALJAVA);
                if (aljava == null) return;
            }
            for (int i = 0; i < itens.size(); i++) {
                ItemStack original = itens.get(i);
                if (!ehFlecha(original)) continue;
                ItemStack nova = aljava != null ? aljava : tema(caminho, contexto.getRandom());
                if (nova != null) itens.set(i, nova.copyWithCount(original.getCount()));
            }
        });
    }
}
