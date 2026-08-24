public class ALU {
    public Word16 instruction = new Word16();
    public Word32 op1 = new Word32();
    public Word32 op2 = new Word32();
    public Word32 result = new Word32();
    public Bit less = new Bit(false);
    public Bit equal = new Bit(false);

    public void doInstruction() {
        int opcode = getOpcode();
        result.copy(new Word32()); // Reset result to 0

        switch (opcode) {
            case 1:  Adder.add(op1, op2, result); break;
            case 2:  op1.and(op2, result); break;
            case 3:  Multiplier.multiply(op1, op2, result); break;
            case 4:  Shifter.LeftShift(op1, extractShiftAmount(), result); break;
            case 5:  Adder.subtract(op1, op2, result); break;
            case 6:  op1.or(op2, result); break;
            case 7:  Shifter.RightShift(op1, extractShiftAmount(), result); break;
            case 11: performCompare(); return;
        }
        updateStatusFlags(result);
    }

    private int getOpcode() {
        int code = 0;
        Bit temp = new Bit(false);
        for (int i = 0; i < 5; i++) {
            instruction.getBitN(i, temp);
            if (temp.getValue()) code += (1 << (4 - i));
        }
        return code;
    }

    private void updateStatusFlags(Word32 res) {
        int val = TestConverter.toInt(res);
        equal.assign(val == 0 ? Bit.boolValues.TRUE : Bit.boolValues.FALSE);
        less.assign(val < 0 ? Bit.boolValues.TRUE : Bit.boolValues.FALSE);
    }

    private void performCompare() {
        Word32 diff = new Word32();
        Adder.subtract(op1, op2, diff);
        updateStatusFlags(diff);
    }

    private int extractShiftAmount() {
        return TestConverter.toInt(op2) & 0x1F;
    }
}