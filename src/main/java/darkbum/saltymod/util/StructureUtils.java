package darkbum.saltymod.util;

public final class StructureUtils {

    private StructureUtils() {}

    /** Orientation in clockwise quarter turns. NORTH is the orientation a structure was designed in. */
    public enum Rotation {
        NORTH, EAST, SOUTH, WEST;

        public static Rotation fromIndex(int index) {
            return values()[index % values().length];
        }
    }

    /** Turns a position relative to a structure's origin into the matching offset in the world. */
    public static int[] rotatePosition(int dx, int dz, Rotation rotation) {
        return switch (rotation) {
            case EAST -> new int[]{-dz, dx};
            case SOUTH -> new int[]{-dx, -dz};
            case WEST -> new int[]{dz, -dx};
            default -> new int[]{dx, dz};
        };
    }

    /** The initial rotation turned further by another one. */
    public static Rotation rotateRelative(Rotation initial, Rotation by) {
        return Rotation.values()[(initial.ordinal() + getRotationSteps(by)) % 4];
    }

    public static int getRotationSteps(Rotation rotation) {
        return rotation.ordinal();
    }

    /** Chest facing: 2 = north, 3 = south, 4 = west, 5 = east. A clockwise quarter turn is N -> E -> S -> W. */
    public static int rotateChestMeta(int meta, Rotation rotation) {
        for (int i = 0; i < getRotationSteps(rotation); i++) {
            switch (meta) {
                case 2: meta = 5; break;
                case 5: meta = 3; break;
                case 3: meta = 4; break;
                case 4: meta = 2; break;
            }
        }
        return meta;
    }

    /** Bed: bits 0-1 are the direction, bit 3 marks the head part. */
    public static int rotateBedMeta(int meta, Rotation rotation) {
        boolean isHead = (meta & 8) != 0;
        int dir = ((meta & 3) + getRotationSteps(rotation)) % 4;
        return (isHead ? 8 : 0) | dir;
    }

    /** Fence gate: bits 0-1 are the direction, other bits (open) are kept. */
    public static int rotateGateMeta(int meta, Rotation rotation) {
        return (meta & ~3) | (((meta & 3) + getRotationSteps(rotation)) & 3);
    }

    public static int rotateLogMeta(int meta, Rotation rotation) {
        int variant = meta & 3;
        int axisBits = meta & 12;

        int newAxis = switch (axisBits) {
            case 0 -> 0;
            case 4 -> (rotation == Rotation.EAST || rotation == Rotation.WEST) ? 8 : 4;
            case 8 -> (rotation == Rotation.EAST || rotation == Rotation.WEST) ? 4 : 8;
            default -> axisBits;
        };

        return variant | newAxis;
    }
}
