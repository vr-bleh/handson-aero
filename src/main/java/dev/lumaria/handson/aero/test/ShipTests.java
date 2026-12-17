package dev.lumaria.handson.aero.test;

import dev.lumaria.handson.Ships;
import dev.lumaria.handson.aero.HandsOnAero;
import dev.lumaria.handson.api.ShipFrames;
import dev.ryanhcode.sable.api.SubLevelAssemblyHelper;
import dev.ryanhcode.sable.companion.math.BoundingBox3i;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The add-on against real Sable ships, built in the test world. */
@GameTestHolder(HandsOnAero.MODID)
@PrefixGameTestTemplate(false)
public class ShipTests {
    private static ServerSubLevel buildShip(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos a = helper.absolutePos(new BlockPos(2, 3, 2));
        List<BlockPos> blocks = List.of(a, a.east(), a.east(2));
        for (BlockPos pos : blocks) level.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
        BoundingBox3i bounds = new BoundingBox3i(a.getX(), a.getY(), a.getZ(), a.getX() + 2, a.getY(), a.getZ());
        return SubLevelAssemblyHelper.assembleBlocks(level, a, blocks, bounds);
    }

    @GameTest(template = "empty")
    public static void theAddOnPlugsShipsIntoHandsOn(GameTestHelper helper) {
        helper.assertTrue(Ships.frames() != null, "Hands On was never told about ships");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void aRealShipIsFoundAndFollowed(GameTestHelper helper) {
        ShipFrames frames = Ships.frames();
        ServerSubLevel ship = buildShip(helper);
        helper.assertTrue(ship != null, "no ship was made");
        UUID id = ship.getUniqueId();
        BlockPos centre = ship.getPlot().getCenterBlock();
        Vec3 local = Vec3.atCenterOf(centre);

        helper.assertTrue(id.equals(frames.shipAt(helper.getLevel(), centre)), "the block is not on the ship");
        Vec3 world = frames.world(helper.getLevel(), id, local);
        helper.assertTrue(world != null, "no world position for a ship point");
        Vec3 back = frames.local(helper.getLevel(), id, world);
        helper.assertTrue(back != null && back.distanceTo(local) < 1.0e-3, "not back where it began: " + back + " vs " + local);

        // Sable only counts a new ship as being somewhere after it has ticked.
        helper.runAfterDelay(10, () -> {
            // The ship has been falling meanwhile, so work out where its point is now.
            Vec3 now = frames.world(helper.getLevel(), id, local);
            helper.assertTrue(now.y < world.y - 0.2, "the ship did not move: Sable physics is not running");
            Ships.Anchor found = frames.find(helper.getLevel(), now, 0.1);
            helper.assertTrue(found != null && id.equals(found.ship()), "a hand at the ship did not find it: " + found);
            helper.assertTrue(found.local().distanceTo(local) < 0.5, "found the wrong spot");
            // The same through Hands On's own entry point.
            Ships.Anchor viaCore = Ships.find(helper.getLevel(), now, 0.1);
            helper.assertTrue(viaCore != null && id.equals(viaCore.ship()), "Hands On does not see the ship");
            helper.assertTrue(Ships.world(helper.getLevel(), viaCore).distanceTo(now) < 0.5, "followed to the wrong place");
            // And it keeps following as the ship moves.
            helper.runAfterDelay(5, () -> {
                Vec3 later = Ships.world(helper.getLevel(), viaCore);
                helper.assertTrue(later != null && later.y < now.y - 0.05, "the held point did not go down with the ship");
                Ships.Anchor again = Ships.moved(helper.getLevel(), viaCore, later);
                helper.assertTrue(again != null && id.equals(again.ship()), "lost the ship when moving the hold");
                helper.succeed();
            });
        });
    }

    @GameTest(template = "empty")
    public static void withNoShipNearEverythingIsEmpty(GameTestHelper helper) {
        ShipFrames frames = Ships.frames();
        // A fake player never "joins", so no other mod's join handling gets in the way.
        ServerPlayer player = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(helper.getLevel());
        Vec3 air = helper.absoluteVec(new Vec3(2.5, 3.5, 2.5));
        helper.assertTrue(frames.find(helper.getLevel(), air, 0.1) == null, "found a ship in empty air");
        helper.assertTrue(frames.shipAt(helper.getLevel(), helper.absolutePos(new BlockPos(2, 3, 2))) == null, "a ship from nowhere");
        UUID unknown = UUID.randomUUID();
        helper.assertTrue(frames.world(helper.getLevel(), unknown, air) == null && frames.local(helper.getLevel(), unknown, air) == null,
            "an unknown ship has a position");
        helper.assertTrue(!frames.standingOn(player, unknown), "standing on a ship that is not there");
        // Letting go of nothing, and holding something that is not a handle, must be harmless.
        frames.holdHandle(player, InteractionHand.MAIN_HAND, null, 0f);
        frames.holdHandle(player, InteractionHand.OFF_HAND, null, 2f);
        helper.succeed();
    }
}
