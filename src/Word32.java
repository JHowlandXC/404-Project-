public class Word32 {
    private Bit[] bits = new Bit[32];

    public Word32() {
        for (int i = 0; i < 32; i++) bits[i] = new Bit(false);
    }

    public Word32(Bit[] in) {
        for (int i = 0; i < 32; i++) {
            bits[i] = new Bit(in[i].getValue());
        }
    }

    public void getTopHalf(Word16 result) {
        for (int i = 0; i < 16; i++) {
            Bit b = new Bit(bits[i].getValue());
            result.setBitN(i, b);
        }
    }

    public void getBottomHalf(Word16 result) {
        for (int i = 0; i < 16; i++) {
            Bit b = new Bit(bits[i + 16].getValue());
            result.setBitN(i, b);
        }
    }

    public void copy(Word32 result) {
        for (int i = 0; i < 32; i++) {
            result.bits[i].assign(this.bits[i].getValue() ? Bit.boolValues.TRUE : Bit.boolValues.FALSE);
        }
    }

    // Logic operations (And, Or, Xor, Not) follow the same loop pattern as Word16
    public void and(Word32 other, Word32 result) {
        for (int i = 0; i < 32; i++) Bit.and(this.bits[i], other.bits[i], result.bits[i]);
    }

    public static void and(Word32 a, Word32 b, Word32 result) {
        for (int i = 0; i < 32; i++) Bit.and(a.bits[i], b.bits[i], result.bits[i]);
    }

    public void or(Word32 other, Word32 result) {
        for (int i = 0; i < 32; i++) Bit.or(this.bits[i], other.bits[i], result.bits[i]);
    }

    public static void or(Word32 a, Word32 b, Word32 result) {
        for (int i = 0; i < 32; i++) Bit.or(a.bits[i], b.bits[i], result.bits[i]);
    }

    public void xor(Word32 other, Word32 result) {
        for (int i = 0; i < 32; i++) Bit.xor(this.bits[i], other.bits[i], result.bits[i]);
    }

    public static void xor(Word32 a, Word32 b, Word32 result) {
        for (int i = 0; i < 32; i++) Bit.xor(a.bits[i], b.bits[i], result.bits[i]);
    }

    public void not(Word32 result) {
        for (int i = 0; i < 32; i++) Bit.not(this.bits[i], result.bits[i]);
    }

    public static void not(Word32 a, Word32 result) {
        for (int i = 0; i < 32; i++) Bit.not(a.bits[i], result.bits[i]);
    }

    public void getBitN(int n, Bit result) {
        result.assign(bits[n].getValue() ? Bit.boolValues.TRUE : Bit.boolValues.FALSE);
    }

    public void setBitN(int n, Bit source) {
        bits[n].assign(source.getValue() ? Bit.boolValues.TRUE : Bit.boolValues.FALSE);
    }

    public boolean equals(Word32 other) {
        for (int i = 0; i < 32; i++) {
            if (this.bits[i].getValue() != other.bits[i].getValue()) return false;
        }
        return true;
    }

    public static boolean equals(Word32 a, Word32 b) {
        return a.equals(b);
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 32; i++) {
            sb.append(bits[i].toString());
            if (i < 31) sb.append(",");
        }
        return sb.toString();
    }
}