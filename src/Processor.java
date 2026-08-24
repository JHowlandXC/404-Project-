import java.util.Stack;
import java.util.LinkedList;
import java.util.List;

public class Processor {

    // ── hardware ─────────────────────────────────────────────────────────────
    private final Memory   mem;
    private final L2Cache  l2;
    private final InstructionCache ic;

    private final Word32[] registers    = new Word32[32];
    private final Word32   pc           = new Word32();
    private       Word16   currentInstruction = new Word16();
    private final Bit      halted        = new Bit(false);
    private final ALU      alu           = new ALU();
    private final Stack<Integer> callStack = new Stack<>();

    // ── prefetch buffer ───────────────────────────────────────────────────────
    private boolean hasPrefetched = false;
    private Word16  prefetched    = new Word16();

    // ── performance counter ───────────────────────────────────────────────────

    public long clockCycles = 0;

    // ── output ────────────────────────────────────────────────────────────────
    public List<String> output = new LinkedList<>();

    // ─────────────────────────────────────────────────────────────────────────
    public Processor(Memory m) {
        this.mem = m;
        this.l2  = new L2Cache();
        this.ic  = new InstructionCache(l2, mem);
        for (int i = 0; i < 32; i++) registers[i] = new Word32();
    }

    public void run() {
        int cycles = 0;
        while (!halted.getValue() && cycles < 10000) {
            fetch();
            executeCycle();
            cycles++;
        }
        // Print the total hardware clock cycles when the processor halts.
        output.add("Clock cycles: " + clockCycles);
    }

    private void fetch() {
        int pcVal   = TestConverter.toInt(pc);
        int wordAddr = pcVal / 2;  // word-addressed index

        if (pcVal % 2 == 0) {
            // Even PC: read the word through the instruction cache.
            clockCycles += ic.read(wordAddr);

            // ic.read() placed the result in mem.value (via IC internals).
            // We need to split it: top half → currentInstruction, bottom → prefetch.
            mem.value.getTopHalf(currentInstruction);
            mem.value.getBottomHalf(prefetched);
            hasPrefetched = true;
        } else {
            // Odd PC: use the cached bottom half from the previous read.
            if (hasPrefetched) {
                prefetched.copy(currentInstruction);
                // No memory access; no cycle cost (register-speed).
            } else {
                // Safety fallback – should not occur in a well-formed program.
                clockCycles += ic.read(wordAddr);
                mem.value.getBottomHalf(currentInstruction);
            }
            hasPrefetched = false;
        }
    }

    private void executeCycle() {
        int opcode = extractBits(0, 4);
        int rd     = extractBits(11, 15);
        int rs     = extractBits(6, 10);
        boolean pcJumped = false;

        switch (opcode) {

            // ── 0: HALT ──────────────────────────────────────────────────────
            case 0:
                halted.assign(Bit.boolValues.TRUE);
                break;

            // ── 1-7: ALU ops ─────────────────────────────────────────────────
            case 1: case 2: case 4: case 5: case 6: case 7:
                setupALUOperands(rd, rs);
                currentInstruction.copy(alu.instruction);
                alu.doInstruction();
                alu.result.copy(registers[rd]);
                clockCycles += 2;   // add / sub / and / or / shift
                break;

            case 3:
                setupALUOperands(rd, rs);
                currentInstruction.copy(alu.instruction);
                alu.doInstruction();
                alu.result.copy(registers[rd]);
                clockCycles += 10;  // multiply
                break;

            // ── 8: SYSCALL ───────────────────────────────────────────────────
            case 8: {
                int sysType = extractImmediate(5, 15);
                if      (sysType == 0) printReg();
                else if (sysType == 1) printMem();
                break;
            }

            // ── 9: CALL ──────────────────────────────────────────────────────
            case 9: {
                int offset    = extractImmediate(5, 15);
                int currentPC = TestConverter.toInt(pc);
                callStack.push(currentPC + 1);
                int targetPC  = ((currentPC / 2) + offset) * 2;
                updatePC(targetPC);
                pcJumped = true;
                break;
            }

            // ── 10: RETURN ───────────────────────────────────────────────────
            case 10:
                if (!callStack.isEmpty()) {
                    updatePC(callStack.pop());
                    pcJumped = true;
                }
                break;

            // ── 11: COMPARE ──────────────────────────────────────────────────
            case 11:
                setupALUOperands(rd, rs);
                currentInstruction.copy(alu.instruction);
                alu.doInstruction();
                clockCycles += 2;
                break;

            // ── 12-17: BRANCH ────────────────────────────────────────────────
            case 12: case 13: case 14: case 15: case 16: case 17:
                if (checkBranch(opcode)) {
                    int currentPC = TestConverter.toInt(pc);
                    int offset    = extractImmediate(5, 15);
                    int targetPC  = ((currentPC / 2) + offset) * 2;
                    updatePC(targetPC);
                    pcJumped = true;
                }
                clockCycles += 2;
                break;

            // ── 18: LOAD ─────────────────────────────────────────────────────
            case 18: {
                int wordAddr;
                if (extractBits(5, 5) == 1) {
                    // Immediate mode: address = registers[rd] + offset
                    int base = TestConverter.toInt(registers[rd]);
                    int off  = extractImmediate(6, 10);
                    wordAddr = base + off;
                } else {
                    // Register mode: address = registers[rs]
                    wordAddr = TestConverter.toInt(registers[rs]);
                }
                // Route through L2 (data path).
                clockCycles += l2.read(wordAddr, mem, true);
                mem.value.copy(registers[rd]);
                break;
            }

            // ── 19: STORE ────────────────────────────────────────────────────
            case 19: {
                int addr = TestConverter.toInt(registers[rd]);
                Word32 storeVal = new Word32();
                if (extractBits(5, 5) == 1) {
                    TestConverter.fromInt(extractImmediate(6, 10), storeVal);
                } else {
                    registers[rs].copy(storeVal);
                }
                // Route through L2 (write-through).
                clockCycles += l2.write(addr, storeVal, mem);
                break;
            }

            // ── 20: COPY ─────────────────────────────────────────────────────
            case 20:
                if (extractBits(5, 5) == 1) {
                    TestConverter.fromInt(extractImmediate(6, 10), registers[rd]);
                } else {
                    registers[rs].copy(registers[rd]);
                }
                clockCycles += 2;
                break;
        }

        // Advance PC unless a branch / call / return already set it.
        if (!pcJumped && !halted.getValue()) {
            updatePC(TestConverter.toInt(pc) + 1);
        }
    }

    private void setupALUOperands(int rd, int rs) {
        registers[rd].copy(alu.op1);
        if (extractBits(5, 5) == 1) {
            TestConverter.fromInt(extractImmediate(6, 10), alu.op2);
        } else {
            registers[rs].copy(alu.op2);
        }
    }

    //when branch conditions are met
    private boolean checkBranch(int op) {
        boolean less  = alu.less.getValue();
        boolean equal = alu.equal.getValue();
        switch (op) {
            case 12: return  less || equal;   // ble  (<=)
            case 13: return  less && !equal;  // blt  (<)
            case 14: return !less;            // bge  (>=)
            case 15: return !less && !equal;  // bgt  (>)
            case 16: return  equal;           // beq  (==)
            case 17: return !equal;           // bne  (!=)
            default: return false;
        }
    }

    private void updatePC(int val) {
        TestConverter.fromInt(val, pc);
    }

    private int extractBits(int start, int end) {
        int val  = 0;
        Bit b    = new Bit(false);
        for (int i = start; i <= end; i++) {
            currentInstruction.getBitN(i, b);
            if (b.getValue()) val += (1 << (end - i));
        }
        return val;
    }

    //extend bit field
    private int extractImmediate(int start, int end) {
        int val = extractBits(start, end);
        int len = (end - start) + 1;
        if (val >= (1 << (len - 1))) val -= (1 << len);
        return val;
    }

    // ── syscall helpers ───────────────────────────────────────────────────────

    private void printReg() {
        for (int i = 0; i < 32; i++) {
            output.add("r" + i + ":" + registers[i].toString() + ",");
        }
    }

    private void printMem() {
        for (int i = 0; i < 40; i++) {
            TestConverter.fromInt(i, mem.address);
            mem.read();
            output.add(i + ":" + mem.value.toString() + ",(" + TestConverter.toInt(mem.value) + ")");
        }
    }
}