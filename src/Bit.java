public class Bit {
    public enum boolValues { FALSE, TRUE }
    private boolean bitValue;

    public Bit(boolean value) {
        this.bitValue = value;
    }

    public boolean getValue() {
        return bitValue;
    }

    public void assign(boolValues value) {
        this.bitValue = (value == boolValues.TRUE);
    }


    public void and(Bit b2, Bit result) { and(this, b2, result); }
    public void or(Bit b2, Bit result) { or(this, b2, result); }
    public void xor(Bit b2, Bit result) { xor(this, b2, result); }
    public void not(Bit result) { not(this, result); }


    public static void and(Bit b1, Bit b2, Bit result) {
        if (b1.getValue()) {
            if (b2.getValue()) {
                result.assign(boolValues.TRUE);
                return;
            }
        }
        result.assign(boolValues.FALSE);
    }

    public static void or(Bit b1, Bit b2, Bit result) {
        if (b1.getValue() || b2.getValue()) {
            result.assign(boolValues.TRUE);
        } else {
            result.assign(boolValues.FALSE);
        }
    }

    public static void xor(Bit b1, Bit b2, Bit result) {
        if (b1.getValue() != b2.getValue()) {
            result.assign(boolValues.TRUE);
        } else {
            result.assign(boolValues.FALSE);
        }
    }

    public static void not(Bit source, Bit result) {
        if (source.getValue()) {
            result.assign(boolValues.FALSE);
        } else {
            result.assign(boolValues.TRUE);
        }
    }

    public String toString() {
        return bitValue ? "1" : "0";
    }
}