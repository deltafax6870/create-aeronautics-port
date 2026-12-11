package portchecks;

import java.util.UUID;
import java.util.stream.Stream;
import dev.simulated_team.simulated.port.SimNbt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;

/** Check production compatibility codecs against saved-data formats from the old game version. */
public final class PersistenceChecks {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        var anchor = new BlockPos(8, 40, -3);
        check(dev.simulated_team.simulated.port.SimHangingAnchor.fromPacket(anchor, new Vec3(8.5, 40.5, -2.5), new Vec3(10.5, 41.5, -3.5)).equals(new BlockPos(10, 41, -4)), "Hanging entity packet must preserve the block anchor offset");
        check(dev.simulated_team.simulated.port.SimHangingAnchor.fromPacket(anchor, new Vec3(8.5, 40.5, -2.5), new Vec3(8.25, 40.5, -2.5)).equals(new BlockPos(7, 40, -3)), "Negative packet offsets must preserve floor behavior");
        var legacyPosition = new CompoundTag();
        legacyPosition.putInt("X", 12); legacyPosition.putInt("Y", 64); legacyPosition.putInt("Z", -3);
        var legacy = new CompoundTag(); legacy.put("PlungedBlockPos", legacyPosition);
        var expected = new BlockPos(12, 64, -3);
        check(SimNbt.readBlockPos(legacy, "PlungedBlockPos").orElseThrow().equals(expected), "Legacy XYZ position must decode");
        check(SimNbt.writeBlockPos(expected).equals(legacyPosition), "Position encoding must retain XYZ compound schema");
        check(SimNbt.readBlockPos(legacy, "Missing").isEmpty(), "Missing position must remain absent");
        legacy.putString("PlungedDir", "WEST");
        check(SimNbt.readEnum(legacy, "PlungedDir", Direction.class) == Direction.WEST, "Named enum must decode");
        legacy.putString("PlungedDir", "invalid");
        check(SimNbt.readEnum(legacy, "PlungedDir", Direction.class) == Direction.values()[0], "Unknown enum must preserve old fallback");
        var uuid = UUID.fromString("00000000-0000-0000-0000-000000000123");
        SimNbt.putUuid(legacy, "OtherPlunger", uuid);
        check(SimNbt.hasUuid(legacy, "OtherPlunger") && SimNbt.uuid(legacy, "OtherPlunger").equals(uuid), "UUID format must round-trip");
        var vector = new ListTag(); vector.add(DoubleTag.valueOf(1.25)); vector.add(DoubleTag.valueOf(2.5)); vector.add(DoubleTag.valueOf(-3.75));
        legacy.put("TargetPos", vector);
        var lookup = HolderLookup.Provider.create(Stream.empty());
        var input = TagValueInput.create(ProblemReporter.DISCARDING, lookup, legacy);
        check(input.read("PlungedBlockPos", SimNbt.BLOCK_POS_CODEC).orElseThrow().equals(expected), "Native ValueInput must accept legacy position");
        check(input.read("OtherPlunger", UUIDUtil.CODEC).orElseThrow().equals(uuid), "Native ValueInput must accept legacy UUID");
        var position = new Vec3(1.25, 2.5, -3.75);
        check(input.read("TargetPos", Vec3.CODEC).orElseThrow().equals(position), "Native vector codec must accept legacy double list");
        var output = TagValueOutput.createWithoutContext(ProblemReporter.DISCARDING);
        output.store("PlungedBlockPos", SimNbt.BLOCK_POS_CODEC, expected);
        output.store("TargetPos", Vec3.CODEC, position);
        check(output.buildResult().getCompoundOrEmpty("PlungedBlockPos").equals(legacyPosition), "Native save must retain legacy position representation");
        check(output.buildResult().getListOrEmpty("TargetPos").equals(vector), "Native save must retain legacy vector representation");
        check(SimNbt.contains(legacyPosition, "X", dev.simulated_team.simulated.port.SimNbt.ANY_NUMERIC), "Numeric type checks must accept integers");
        check(!SimNbt.contains(legacy, "PlungedDir", dev.simulated_team.simulated.port.SimNbt.ANY_NUMERIC), "Numeric type checks must reject strings");
        System.out.println("Persistence compatibility checks passed");
    }
}
