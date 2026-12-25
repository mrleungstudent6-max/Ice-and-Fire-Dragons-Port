package paulevs.edenring.world.generator;

import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import paulevs.edenring.lib.MHelper;
import paulevs.edenring.lib.OpenSimplexNoise;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

/** From WorldWeaver (MIT) */
public class HexBiomeMap {
    private static final float RAD_INNER = (float) Math.sqrt(3.0) * 0.5F;
    private static final float COEF = 0.25F * (float) Math.sqrt(3.0);
    private static final float COEF_HALF = COEF * 0.5F;
    private static final float SIN = (float) Math.sin(0.4);
    private static final float COS = (float) Math.cos(0.4);

    private final Map<Long, HexBiomeChunk> chunks = new ConcurrentHashMap<>();
    private final BiomePicker picker;

    private final OpenSimplexNoise[] noises = new OpenSimplexNoise[2];
    private final byte noiseIterations;
    private final float scale;
    private final int seed;

    public HexBiomeMap(long seed, int size, BiomePicker picker) {
        this.picker = picker;
        this.scale = HexBiomeChunk.scaleMap(size);
        Random random = new Random(seed);

        noises[0] = new OpenSimplexNoise(random.nextInt());
        noises[1] = new OpenSimplexNoise(random.nextInt());
        noiseIterations = (byte) Math.min(Math.ceil(Math.log(scale) / Math.log(2)), 5);
        this.seed = random.nextInt();
    }

    public void clearCache() {
        if (chunks.size() > 127) {
            chunks.clear();
        }
    }

    public Holder<Biome> getBiome(double x, double z) {
        return getRawBiome(x, z).biome;
    }

    private HexBiomeChunk getChunk(int cx, int cz) {
        final long pos = ChunkPos.asLong(cx, cz);
        HexBiomeChunk chunk = chunks.get(pos);
        if (chunk == null) {
            chunk = new HexBiomeChunk(RandomSource.create(MHelper.getSeed(seed, cx, cz)), picker);
            chunks.put(pos, chunk);
        }
        return chunk;
    }

    private BiomePicker.Entry getRawBiome(double x, double z) {
        double px = x / scale * RAD_INNER;
        double pz = z / scale;
        double dx = rotateX(px, pz);
        double dz = rotateZ(px, pz);
        px = dx;
        pz = dz;

        dx = getNoise(px, pz, (byte) 0) * 0.2F;
        dz = getNoise(pz, px, (byte) 1) * 0.2F;
        px += dx;
        pz += dz;

        int cellZ = (int) Math.floor(pz);
        boolean offset = (cellZ & 1) == 1;

        if (offset) {
            px += 0.5;
        }

        int cellX = (int) Math.floor(px);

        float pointX = (float) (px - cellX - 0.5);
        float pointZ = (float) (pz - cellZ - 0.5);

        if (Math.abs(pointZ) < 0.3333F) {
            return getChunkBiome(cellX, cellZ);
        }

        if (insideHexagon(pointZ * RAD_INNER, pointX)) {
            return getChunkBiome(cellX, cellZ);
        }

        cellX = pointX < 0 ? (offset ? cellX - 1 : cellX) : (offset ? cellX : cellX + 1);
        cellZ = pointZ < 0 ? cellZ - 1 : cellZ + 1;

        return getChunkBiome(cellX, cellZ);
    }

    private BiomePicker.Entry getChunkBiome(int x, int z) {
        int cx = HexBiomeChunk.scaleCoordinate(x);
        int cz = HexBiomeChunk.scaleCoordinate(z);

        if (((z >> 2) & 1) == 0 && HexBiomeChunk.isBorder(x)) {
            x = 0;
            cx += 1;
        } else if (((x >> 2) & 1) == 0 && HexBiomeChunk.isBorder(z)) {
            z = 0;
            cz += 1;
        }

        return getChunk(cx, cz).getBiome(x, z);
    }

    private boolean insideHexagon(float x, float z) {
        double dx = Math.abs(x) / (float) 1.1555;
        double dy = Math.abs(z) / (float) 1.1555;
        return (dy <= COEF) && (COEF * dx + 0.25F * dy <= COEF_HALF);
    }

    private double getNoise(double x, double z, byte state) {
        double result = 0;
        for (byte i = 1; i <= noiseIterations; i++) {
            OpenSimplexNoise noise = noises[state];
            state = (byte) ((state + 1) & 1);
            result += noise.eval(x * i, z * i) / i;
        }
        return result;
    }

    private double rotateX(double x, double z) {
        return x * COS - z * SIN;
    }

    private double rotateZ(double x, double z) {
        return x * SIN + z * COS;
    }
}
