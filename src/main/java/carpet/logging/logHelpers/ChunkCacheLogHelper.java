package carpet.logging.logHelpers;

import carpet.utils.Messenger;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ExpiringMap;
import net.minecraft.util.Util;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.world.WorldServer;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.AbstractChunkGenerator;
import net.minecraft.world.gen.ChunkProviderServer;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.gen.feature.Feature;

import java.util.Arrays;
import java.util.Locale;
import java.util.function.ToLongFunction;

public class ChunkCacheLogHelper
{
    public static ITextComponent[] protoChunks(MinecraftServer server)
    {
        return display(server, "ProtoChunk", ChunkProviderServer::getProtoChunkExpiryTime$TISCM);
    }

    public static ITextComponent[] structureStarts(MinecraftServer server, String option)
    {
        boolean endCity = "endcity".equalsIgnoreCase(option);
        return display(server, endCity ? "EndCity" : "Structure starts", provider -> {
            IChunkGenerator<?> generator = provider.getChunkGenerator();
            if (!(generator instanceof AbstractChunkGenerator)) return ExpiringMap.NO_EXPIRY;
            return ((AbstractChunkGenerator<?>) generator).getStructureStartExpiryTime$TISCM(endCity ? Feature.END_CITY : null);
        });
    }

    private static String countdown(long deadline)
    {
        if (deadline == ExpiringMap.NO_EXPIRY) return "g  --";
        long remaining = deadline - Util.milliTime();
        if (remaining <= 0) return "r  Due";
        return String.format(Locale.ROOT, remaining <= 1000 ? "y  %.3fs" : "w  %.3fs", remaining / 1000.0);
    }

    private static ITextComponent[] display(MinecraftServer server, String name, ToLongFunction<ChunkProviderServer> expiry)
    {
        ITextComponent line = Messenger.c("g " + name);
        for (DimensionType dim : Arrays.asList(DimensionType.OVERWORLD, DimensionType.NETHER, DimensionType.THE_END))
        {
            WorldServer world = server.getWorld(dim);
            if (world == null) continue;
            long deadline = expiry.applyAsLong(world.getChunkProvider());
            line.appendSibling(Messenger.c("g   ", Messenger.getColoredDimensionSymbol(dim), countdown(deadline)));
        }
        return new ITextComponent[]{line};
    }
}
