package de.derfrzocker.custom.ore.generator.plugin.oraxen.v1;

import de.derfrzocker.custom.ore.generator.api.OreConfig;
import de.derfrzocker.custom.ore.generator.api.customdata.CustomData;
import de.derfrzocker.custom.ore.generator.api.customdata.CustomDataApplier;
import io.th0rgal.oraxen.api.OraxenBlocks;
import io.th0rgal.oraxen.mechanics.MechanicsManager;
import io.th0rgal.oraxen.mechanics.provided.gameplay.block.BlockMechanic;
import io.th0rgal.oraxen.mechanics.provided.gameplay.block.BlockMechanicFactory;
import io.th0rgal.oraxen.mechanics.provided.gameplay.noteblock.NoteBlockMechanic;
import io.th0rgal.oraxen.mechanics.provided.gameplay.noteblock.NoteBlockMechanicFactory;
import io.th0rgal.oraxen.mechanics.provided.gameplay.stringblock.StringBlockMechanic;
import io.th0rgal.oraxen.mechanics.provided.gameplay.stringblock.StringBlockMechanicFactory;
import java.util.Optional;
import org.apache.commons.lang.Validate;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.MultipleFacing;
import org.bukkit.generator.LimitedRegion;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class OraxenApplier implements CustomDataApplier {

    private static final boolean HAS_LEGACY_BLOCK_MECHANIC = hasLegacyBlockMechanic();
    private final static BlockFace[] BLOCK_FACES = new BlockFace[]{BlockFace.EAST, BlockFace.WEST, BlockFace.SOUTH,
            BlockFace.NORTH, BlockFace.DOWN, BlockFace.UP};

    @NotNull
    private final CustomData customData;
    @Nullable
    private BlockMechanicFactory blockMechanicFactory;
    @Nullable
    private NoteBlockMechanicFactory noteBlockMechanicFactory;
    @Nullable
    private StringBlockMechanicFactory stringBlockMechanicFactory;

    public OraxenApplier(@NotNull CustomData customData) {
        Validate.notNull(customData, "CustomData can not be null");

        this.customData = customData;
    }

    @Override
    public void apply(@NotNull final OreConfig oreConfig, @NotNull final Object position, @NotNull final Object blockAccess) {
        final Location location = (Location) position;
        final LimitedRegion limitedRegion = (LimitedRegion) blockAccess;

        Optional<Object> objectOptional = oreConfig.getCustomData(customData);

        if (!objectOptional.isPresent())
            return;

        final String name = (String) objectOptional.get();

        if (!HAS_LEGACY_BLOCK_MECHANIC) {
            BlockData blockData = OraxenBlocks.getOraxenBlockData(name);
            if (blockData != null) {
                limitedRegion.setBlockData(location, blockData);
            }
            return;
        }

        applyLegacyBlock(location, limitedRegion, name);
    }

    private void applyLegacyBlock(Location location, LimitedRegion limitedRegion, String name) {
        BlockData blockData = limitedRegion.getBlockData(location);

        if (blockMechanicFactory == null) {
            blockMechanicFactory = (BlockMechanicFactory) MechanicsManager.getMechanicFactory("block");
        }
        if (noteBlockMechanicFactory == null) {
            noteBlockMechanicFactory = (NoteBlockMechanicFactory) MechanicsManager.getMechanicFactory("noteblock");
        }
        if (stringBlockMechanicFactory == null) {
            stringBlockMechanicFactory = (StringBlockMechanicFactory) MechanicsManager.getMechanicFactory("stringblock");
        }

        if (blockMechanicFactory != null) {
            BlockMechanic blockMechanic = (BlockMechanic) blockMechanicFactory.getMechanic(name);
            if (blockMechanic != null) {
                int code = blockMechanic.getCustomVariation();

                for (int i = 0; i < BLOCK_FACES.length; i++) {
                    ((MultipleFacing) blockData).setFace(BLOCK_FACES[i], (code & 0x1 << i) != 0);
                }
            }
        }

        if (noteBlockMechanicFactory != null) {
            NoteBlockMechanic noteBlockMechanic = noteBlockMechanicFactory.getMechanic(name);
            if (noteBlockMechanic != null) {
                blockData = NoteBlockMechanicFactory.createNoteBlockData(noteBlockMechanic.getCustomVariation());
            }
        }

        if (stringBlockMechanicFactory != null) {
            StringBlockMechanic stringBlockMechanic = stringBlockMechanicFactory.getMechanic(name);
            if (stringBlockMechanic != null) {
                blockData = StringBlockMechanicFactory.createTripwireData(stringBlockMechanic.getCustomVariation());
            }
        }

        limitedRegion.setBlockData(location, blockData);
    }

    private static boolean hasLegacyBlockMechanic() {
        // Oraxen 1.222 still reports a 1.x version after removing this class.
        try {
            Class.forName("io.th0rgal.oraxen.mechanics.provided.gameplay.block.BlockMechanic", false, OraxenBlocks.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException ignored) {
            return false;
        }
    }

}
