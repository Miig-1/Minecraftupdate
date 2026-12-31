package io.github.miig1.flecheiro;

import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

public class FlecheiroMenu extends AbstractContainerMenu {
    private final ContainerLevelAccess acesso;
    private final SimpleContainer entrada = new SimpleContainer(3) {
        @Override
        public void setChanged() {
            super.setChanged();
            FlecheiroMenu.this.slotsChanged(this);
        }
    };
    private final ResultContainer saida = new ResultContainer();

    public FlecheiroMenu(int id, Inventory inv) {
        this(id, inv, ContainerLevelAccess.NULL);
    }

    public FlecheiroMenu(int id, Inventory inv, ContainerLevelAccess acesso) {
        super(Flecheiro.MENU, id);
        this.acesso = acesso;
        for (int i = 0; i < 3; i++) {
            final int n = i;
            addSlot(new Slot(entrada, i, 48, 17 + i * 18, Slot.Section.INPUT) {
                @Override
                public boolean mayPlace(ItemStack s) {
                    return aceita(n, s);
                }
            });
        }
        addSlot(new Slot(saida, 0, 116, 35, Slot.Section.RESULT) {
            @Override
            public boolean mayPlace(ItemStack s) {
                return false;
            }

            @Override
            public void onTake(Player p, ItemStack s) {
                gastar(p);
                super.onTake(p, s);
            }
        });
        addStandardInventorySlots(inv, 8, 84);
    }

    private static String ponta(ItemStack s) {
        if (s.is(h -> h.value() == Items.FLINT)) return "flint";
        if (s.is(ItemTags.STONE_TOOL_MATERIALS)) return "stone";
        if (s.is(h -> h.value() == Items.COPPER_INGOT)) return "copper";
        if (s.is(h -> h.value() == Items.IRON_INGOT)) return "iron";
        if (s.is(h -> h.value() == Items.GOLD_INGOT)) return "gold";
        if (s.is(h -> h.value() == Items.DIAMOND)) return "diamond";
        return null;
    }

    private static boolean haste(ItemStack s) {
        return s.is(h -> h.value() == Items.STICK || h.value() == Items.BAMBOO);
    }

    private static String extra(ItemStack s) {
        if (s.isEmpty()) return "none";
        for (DyeColor c : DyeColor.values()) {
            if (s.is(h -> h.value() == Items.DYE.pick(c))) return "dye_" + c.getName();
        }
        if (s.is(h -> h.value() == Items.ENDER_PEARL)) return "pearl";
        if (s.is(h -> h.value() == Items.FIRE_CHARGE)) return "fire";
        if (s.is(h -> h.value() == Items.ICE_BALL)) return "ice";
        if (s.is(h -> h.value() == Items.GLOW_INK_SAC)) return "glow";
        if (s.is(h -> h.value() == Items.WIND_CHARGE)) return "wind";
        if (s.is(h -> h.value() == Items.ECHO_SHARD)) return "sonic";
        if (s.is(h -> h.value() == Items.TNT)) return "tnt";
        if (s.is(h -> h.value() == Items.POTION)) return "potion_normal";
        if (s.is(h -> h.value() == Items.SPLASH_POTION)) return "potion_splash";
        if (s.is(h -> h.value() == Items.LINGERING_POTION)) return "potion_lingering";
        return null;
    }

    private static boolean aceita(int slot, ItemStack s) {
        return switch (slot) {
            case 0 -> ponta(s) != null;
            case 1 -> haste(s);
            default -> !s.isEmpty() && extra(s) != null;
        };
    }

    private ItemStack resultado() {
        ItemStack topo = entrada.getItem(0);
        ItemStack meio = entrada.getItem(1);
        ItemStack baixo = entrada.getItem(2);
        if (topo.isEmpty() || meio.isEmpty()) return ItemStack.EMPTY;
        String p = ponta(topo);
        String e = extra(baixo);
        if (p == null || e == null || !haste(meio)) return ItemStack.EMPTY;
        if (p.equals("flint") && e.equals("none")) return new ItemStack(Items.ARROW, 4);
        int n = switch (e) {
            case "tnt", "pearl" -> 1;
            case "potion_normal", "potion_lingering" -> 8;
            default -> 4;
        };
        return new Flecha(p, e).pilha(n, e.startsWith("potion_") ? baixo.get(DataComponents.POTION_CONTENTS) : null);
    }

    private void gastar(Player p) {
        boolean pocao = String.valueOf(extra(entrada.getItem(2))).startsWith("potion_");
        for (int i = 0; i < 3; i++) {
            if (!entrada.getItem(i).isEmpty()) entrada.removeItem(i, 1);
        }
        if (pocao && !p.level().isClientSide()) p.getInventory().placeItemBackInInventory(new ItemStack(Items.GLASS_BOTTLE), net.minecraft.util.Prediction.SERVER_ONLY);
    }

    @Override
    public void slotsChanged(net.minecraft.world.Container c) {
        if (c == entrada) {
            saida.setItem(0, resultado());
            broadcastChanges();
        }
    }

    @Override
    public ItemStack quickMoveStack(Player p, int indice) {
        Slot slot = slots.get(indice);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack atual = slot.getItem();
        ItemStack copia = atual.copy();
        if (indice < 4) {
            if (!moveItemStackTo(atual, 4, slots.size(), indice == 3)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(atual, 0, 3, false)) {
            return ItemStack.EMPTY;
        }
        if (atual.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        if (atual.getCount() == copia.getCount()) return ItemStack.EMPTY;
        if (indice == 3) slot.onTake(p, atual);
        return copia;
    }

    @Override
    public boolean stillValid(Player p) {
        return stillValid(acesso, p, Blocks.FLETCHING_TABLE);
    }

    @Override
    public void removed(Player p) {
        super.removed(p);
        acesso.execute((level, pos) -> clearContainer(p, entrada));
    }
}
