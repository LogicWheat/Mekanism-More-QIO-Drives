package dev.qiofluiddrive.mixin;

import dev.qiofluiddrive.port.FluidFilter;
import dev.qiofluiddrive.port.FluidFilterHolder;
import dev.qiofluiddrive.port.FluidPortRouting;
import dev.qiofluiddrive.port.FluidPortSpeedAccess;
import dev.qiofluiddrive.port.ChemicalFilter;
import dev.qiofluiddrive.port.ChemicalFilterHolder;
import java.util.ArrayList;
import java.util.List;
import mekanism.api.Upgrade;
import mekanism.api.chemical.ChemicalStack;
import mekanism.common.tile.qio.TileEntityQIOFilterHandler;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.neoforged.neoforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TileEntityQIOFilterHandler.class, remap = false)
public abstract class TileEntityQIOFilterHandlerMixin implements FluidFilterHolder, FluidPortSpeedAccess, ChemicalFilterHolder {
    @Unique
    private static final String qioFluidDrive$FILTER_TAG = "QIOFluidDriveFluidFilters";
    @Unique
    private static final String qioDrives$CHEMICAL_FILTER_TAG = "QIODrivesChemicalFilters";

    @Unique
    private List<FluidFilter> qioFluidDrive$fluidFilters = new ArrayList<>();
    @Unique
    private List<ChemicalFilter> qioDrives$chemicalFilters = new ArrayList<>();

    @Override
    public int qioFluidDrive$getFluidBudgetMb() {
        TileEntityQIOFilterHandler self = (TileEntityQIOFilterHandler) (Object) this;
        return (int) FluidPortRouting.fluidBudgetFor(self.getComponent().getUpgrades(Upgrade.SPEED));
    }

    @Override
    public List<FluidFilter> qioFluidDrive$getFluidFilters() {
        return List.copyOf(qioFluidDrive$fluidFilters);
    }

    @Override
    public void qioFluidDrive$setFluidFilters(List<FluidFilter> filters) {
        List<FluidFilter> clean = new ArrayList<>();
        if (filters != null) {
            for (FluidFilter filter : filters) {
                if (filter != null && !filter.fluid().isEmpty() && clean.size() < FluidFilter.MAX_FILTERS) {
                    clean.add(filter);
                }
            }
        }
        qioFluidDrive$fluidFilters = clean;
    }

    @Override
    public List<ChemicalFilter> qioDrives$getChemicalFilters() {
        return List.copyOf(qioDrives$chemicalFilters);
    }

    @Override
    public void qioDrives$setChemicalFilters(List<ChemicalFilter> filters) {
        List<ChemicalFilter> clean = new ArrayList<>();
        if (filters != null) {
            for (ChemicalFilter filter : filters) {
                if (filter != null && !filter.chemical().isEmpty() && clean.size() < ChemicalFilter.MAX_FILTERS) {
                    clean.add(filter);
                }
            }
        }
        qioDrives$chemicalFilters = clean;
    }

    @Inject(method = "writeSustainedData", at = @At("RETURN"), remap = false)
    private void qioFluidDrive$writeFilters(HolderLookup.Provider provider, CompoundTag dataMap, CallbackInfo ci) {
        ListTag list = new ListTag();
        for (FluidFilter filter : qioFluidDrive$fluidFilters) {
            if (filter == null || filter.fluid().isEmpty()) {
                continue;
            }
            CompoundTag entry = new CompoundTag();
            entry.put("Fluid", filter.fluid().save(provider));
            entry.putBoolean("Enabled", filter.enabled());
            list.add(entry);
        }
        dataMap.put(qioFluidDrive$FILTER_TAG, list);
        ListTag chemicalList = new ListTag();
        for (ChemicalFilter filter : qioDrives$chemicalFilters) {
            if (filter == null || filter.chemical().isEmpty()) {
                continue;
            }
            CompoundTag entry = new CompoundTag();
            entry.put("Chemical", filter.chemical().save(provider));
            entry.putBoolean("Enabled", filter.enabled());
            chemicalList.add(entry);
        }
        dataMap.put(qioDrives$CHEMICAL_FILTER_TAG, chemicalList);
    }

    @Inject(method = "readSustainedData", at = @At("RETURN"), remap = false)
    private void qioFluidDrive$readFilters(HolderLookup.Provider provider, CompoundTag dataMap, CallbackInfo ci) {
        List<FluidFilter> loaded = new ArrayList<>();
        ListTag list = dataMap.getList(qioFluidDrive$FILTER_TAG, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size() && loaded.size() < FluidFilter.MAX_FILTERS; i++) {
            CompoundTag entry = list.getCompound(i);
            Tag fluidTag = entry.get("Fluid");
            if (fluidTag == null) {
                continue;
            }
            FluidStack parsed = FluidStack.parse(provider, fluidTag).orElse(FluidStack.EMPTY);
            if (!parsed.isEmpty()) {
                loaded.add(new FluidFilter(parsed, !entry.contains("Enabled") || entry.getBoolean("Enabled")));
            }
        }
        qioFluidDrive$fluidFilters = loaded;
        List<ChemicalFilter> loadedChemicals = new ArrayList<>();
        ListTag chemicalList = dataMap.getList(qioDrives$CHEMICAL_FILTER_TAG, Tag.TAG_COMPOUND);
        for (int i = 0; i < chemicalList.size() && loadedChemicals.size() < ChemicalFilter.MAX_FILTERS; i++) {
            CompoundTag entry = chemicalList.getCompound(i);
            Tag chemicalTag = entry.get("Chemical");
            if (chemicalTag == null) {
                continue;
            }
            ChemicalStack parsed = ChemicalStack.parse(provider, chemicalTag).orElse(ChemicalStack.EMPTY);
            if (!parsed.isEmpty()) {
                loadedChemicals.add(new ChemicalFilter(parsed, !entry.contains("Enabled") || entry.getBoolean("Enabled")));
            }
        }
        qioDrives$chemicalFilters = loadedChemicals;
    }
}
