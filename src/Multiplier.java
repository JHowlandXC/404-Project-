public class Multiplier {
    public static void multiply(Word32 a, Word32 b, Word32 result) {
        // Initialize result to all zeros
        Word32 runningSum = new Word32();
        Bit currentBitB = new Bit(false);

        for (int i = 0; i < 32; i++) {
            // Check bit i of b (starting from LSB at index 31)
            b.getBitN(31 - i, currentBitB);

            if (currentBitB.getValue()) {
                Word32 shiftedA = new Word32();
                Shifter.LeftShift(a, i, shiftedA);

                Word32 tempSum = new Word32();
                Adder.add(runningSum, shiftedA, tempSum);
                tempSum.copy(runningSum);
            }
        }
        runningSum.copy(result);
    }
}