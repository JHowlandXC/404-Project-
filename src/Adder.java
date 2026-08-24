public class Adder {
    // Helper to allow subtraction to use a carry-in
    public static void add(Word32 a, Word32 b, Word32 result) {
        addWithCarry(a, b, result, false);
    }

    private static void addWithCarry(Word32 a, Word32 b, Word32 result, boolean carryIn) {
        Bit carry = new Bit(carryIn);
        Bit tempA = new Bit(false);
        Bit tempB = new Bit(false);

        // Process from LSB (31) to MSB (0)
        for (int i = 31; i >= 0; i--) {
            a.getBitN(i, tempA);
            b.getBitN(i, tempB);

            // Full Adder Logic: Sum = A ^ B ^ Carry
            boolean aVal = tempA.getValue();
            boolean bVal = tempB.getValue();
            boolean cVal = carry.getValue();

            result.setBitN(i, new Bit(aVal ^ bVal ^ cVal));

            // New Carry = (A & B) | (Carry & (A ^ B))
            boolean nextCarry = (aVal && bVal) || (cVal && (aVal ^ bVal));
            carry.assign(nextCarry ? Bit.boolValues.TRUE : Bit.boolValues.FALSE);
        }
    }

    public static void subtract(Word32 a, Word32 b, Word32 result) {
        Word32 notB = new Word32();
        b.not(notB);
        // a - b is a + not(b) + 1.
        // pass 'true' as the initial carry to represent the +1.
        addWithCarry(a, notB, result, true);
    }
}