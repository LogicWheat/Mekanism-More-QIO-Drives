package dev.qiofluiddrive.client;

import java.util.UUID;
import mekanism.api.MekanismAPI;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import mekanism.common.inventory.ISlotClickHandler.IScrollableSlot;
import mekanism.common.lib.inventory.HashedItem;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** A chemical entry shown in the QIO item viewer grid, with exact chemical identity. */
public final class ChemicalScrollableSlot implements IScrollableSlot {
    private static final UUID NIL_UUID = new UUID(0L, 0L);
    private static final HashedItem DISPLAY_ANCHOR = HashedItem.raw(new ItemStack(Items.BUCKET));

    private final Holder<Chemical> chemical;
    private final ChemicalStack identity;
    private final long amount;

    public ChemicalScrollableSlot(Holder<Chemical> chemical, long amount) {
        this.chemical = chemical;
        this.identity = new ChemicalStack(chemical, 1);
        this.amount = Math.max(0L, amount);
    }

    public Holder<Chemical> chemical() {
        return chemical;
    }

    public ChemicalStack chemicalStack() {
        return identity;
    }

    @Override
    public HashedItem item() {
        return DISPLAY_ANCHOR;
    }

    @Override
    public UUID itemUUID() {
        return NIL_UUID;
    }

    @Override
    public long count() {
        return amount;
    }

    @Override
    public String getDisplayName() {
        return identity.getTextComponent().getString();
    }

    @Override
    public String getModID() {
        ResourceLocation key = MekanismAPI.CHEMICAL_REGISTRY.getKey(chemical.value());
        return key == null ? "mekanism" : key.getNamespace();
    }

    @Override
    public ResourceLocation getRegistryName() {
        ResourceLocation key = MekanismAPI.CHEMICAL_REGISTRY.getKey(chemical.value());
        return key == null ? ResourceLocation.fromNamespaceAndPath("mekanism", "empty") : key;
    }

    @Override
    public ItemStack getInternalStack() {
        return ItemStack.EMPTY;
    }
}
