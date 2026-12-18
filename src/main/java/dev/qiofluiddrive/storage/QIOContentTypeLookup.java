package dev.qiofluiddrive.storage;

import dev.qiofluiddrive.registry.ModDataComponents;
import java.util.UUID;
import mekanism.api.chemical.Chemical;
import mekanism.common.content.qio.QIOGlobalItemLookup;
import mekanism.common.lib.inventory.HashedItem;
import net.minecraft.core.Holder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

/**
 * Compact UUID registry for fluid and chemical types, powered by Mekanism's own
 * QIOGlobalItemLookup. Each type is represented in the global lookup by a
 * non-obtainable synthetic paper stack carrying our typed key component. Drive
 * items only store UUID -> long amount, exactly like native QIO DriveContents.
 */
public final class QIOContentTypeLookup {
    private QIOContentTypeLookup() {
    }

    /** True on the logical server thread, where lookup mutations may create saved data. */
    public static boolean canRegisterOnCurrentThread() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        return server != null && server.isSameThread();
    }

    private static void ensureLoaded() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            QIOGlobalItemLookup.INSTANCE.createOrLoad();
        }
    }

    public static UUID uuidForFluid(FluidKey key) {
        ensureLoaded();
        ItemStack carrier = new ItemStack(Items.PAPER);
        carrier.set(ModDataComponents.FLUID_TYPE_KEY.get(), key);
        return QIOGlobalItemLookup.INSTANCE.getOrTrackUUID(HashedItem.create(carrier));
    }

    @Nullable
    public static FluidKey fluidForKey(UUID uuid) {
        HashedItem item = QIOGlobalItemLookup.INSTANCE.getTypeByUUID(uuid);
        if (item == null) {
            return null;
        }
        ItemStack carrier = item.getInternalStack();
        if (!carrier.is(Items.PAPER)) {
            return null;
        }
        return carrier.get(ModDataComponents.FLUID_TYPE_KEY.get());
    }

    public static UUID uuidForChemical(Holder<Chemical> chemical) {
        ensureLoaded();
        ItemStack carrier = new ItemStack(Items.PAPER);
        carrier.set(ModDataComponents.CHEMICAL_TYPE_KEY.get(), chemical);
        return QIOGlobalItemLookup.INSTANCE.getOrTrackUUID(HashedItem.create(carrier));
    }

    @Nullable
    public static Holder<Chemical> chemicalForKey(UUID uuid) {
        HashedItem item = QIOGlobalItemLookup.INSTANCE.getTypeByUUID(uuid);
        if (item == null) {
            return null;
        }
        ItemStack carrier = item.getInternalStack();
        if (!carrier.is(Items.PAPER)) {
            return null;
        }
        return carrier.get(ModDataComponents.CHEMICAL_TYPE_KEY.get());
    }
}
