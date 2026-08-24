public class Word16 {
    private Bit[] bits = new Bit[16];

    public Word16() {
        for (int i = 0; i < 16; i++) bits[i] = new Bit(false);
    }

    public Word16(Bit[] in) {
        for (int i = 0; i < 16; i++) {
            bits[i] = new Bit(in[i].getValue());
        }
    }

    public void copy(Word16 result) {
        for (int i = 0; i < 16; i++) {
            result.bits[i].assign(this.bits[i].getValue() ? Bit.boolValues.TRUE : Bit.boolValues.FALSE);
        }
    }

    public void setBitN(int n, Bit source) {
        bits[n].assign(source.getValue() ? Bit.boolValues.TRUE : Bit.boolValues.FALSE);
    }

    public void getBitN(int n, Bit result) {
        result.assign(bits[n].getValue() ? Bit.boolValues.TRUE : Bit.boolValues.FALSE);
    }

    public boolean equals(Word16 other) {
        return equals(this, other);
    }

    public static boolean equals(Word16 a, Word16 b) {
        for (int i = 0; i < 16; i++) {
            if (a.bits[i].getValue() != b.bits[i].getValue()) return false;
        }
        return true;
    }

    public void and(Word16 other, Word16 result) { and(this, other, result); }
    public static void and(Word16 a, Word16 b, Word16 result) {
        for (int i = 0; i < 16; i++) Bit.and(a.bits[i], b.bits[i], result.bits[i]);
    }

    public void or(Word16 other, Word16 result) { or(this, other, result); }
    public static void or(Word16 a, Word16 b, Word16 result) {
        for (int i = 0; i < 16; i++) Bit.or(a.bits[i], b.bits[i], result.bits[i]);
    }

    public void xor(Word16 other, Word16 result) { xor(this, other, result); }
    public static void xor(Word16 a, Word16 b, Word16 result) {
        for (int i = 0; i < 16; i++) Bit.xor(a.bits[i], b.bits[i], result.bits[i]);
    }

    public void not(Word16 result) { not(this, result); }
    public static void not(Word16 a, Word16 result) {
        for (int i = 0; i < 16; i++) Bit.not(a.bits[i], result.bits[i]);
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 16; i++) {
            sb.append(bits[i].toString());
            if (i < 15) sb.append(",");
        }
        return sb.toString();
    }
}