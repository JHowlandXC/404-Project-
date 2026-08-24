public class Shifter {
    public static void LeftShift(Word32 source, int amount, Word32 result) {
        int shift = amount & 0x1F; // Only use low 5 bits
        Bit zero = new Bit(false);
        Bit temp = new Bit(false);

        for (int i = 0; i < 32; i++) {
            // To shift left, bit at i comes from the right (i + shift)
            if (i + shift < 32) {
                source.getBitN(i + shift, temp);
                result.setBitN(i, temp);
            } else {
                result.setBitN(i, zero);
            }
        }
    }

    public static void RightShift(Word32 source, int amount, Word32 result) {
        int shift = amount & 0x1F;
        Bit zero = new Bit(false);
        Bit temp = new Bit(false);

        for (int i = 31; i >= 0; i--) { // Fixed loop direction and bounds
            // To shift right, bit at i comes from the left (i - shift)
            if (i - shift >= 0) {
                source.getBitN(i - shift, temp);
                result.setBitN(i, temp);
            } else {
                result.setBitN(i, zero);
            }
        }
    }
}