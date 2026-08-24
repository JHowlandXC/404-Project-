public class Main {

    public static void main(String[] args) {
        System.out.println("=== Program 1: Sum 1-100 (No Memory) ===");
        runProgram(sumNoMemory());

        System.out.println("\n=== Program 2: Sum Array in Memory ===");
        runProgram(sumArray());

        System.out.println("\n=== Program 3: Sum Linked List ===");
        runProgram(sumLinkedList());
    }

    private static void runProgram(String[] program) {
        String[] assembled = Assembler.assemble(program);
        String[] packed    = Assembler.finalOutput(assembled);

        Memory mem = new Memory();
        mem.load(packed);

        Processor proc = new Processor(mem);
        proc.run();

        for (String line : proc.output) {
            System.out.println(line);
        }
    }

    // ── Program 1: Sum 1..100 using only registers ────────────────────────
    // r1 = sum (should be 5050 at end)
    private static String[] sumNoMemory() {
        return new String[]{
                "copy 0 r1",       // r1 = 0  (sum)
                "copy 1 r2",       // r2 = 1  (counter)
                "copy 100 r3",     // r3 = 100 (limit)
                "copy 1 r4",       // r4 = 1  (step)
                "add r1 r2 r1",    // r1 = r1 + r2  <-- loop target (index 4)
                "add r2 r4 r2",    // r2++
                "compare r2 r3",   // r2 vs 100
                "ble -3",          // if r2 <= 100, jump back to index 4
                "syscall 0",       // print registers
                "halt"
        };
    }

    // ── Program 2: Build array [1..100] at addresses 200-299, then sum ────
    // r1 = sum (should be 5050 at end)
    private static String[] sumArray() {
        return new String[]{
                "copy 0 r1",       // r1 = 0  (sum)
                "copy 1 r2",       // r2 = 1  (counter / value)
                "copy 100 r3",     // r3 = 100
                "copy 1 r4",       // r4 = 1
                "copy 200 r5",     // r5 = base address of array

                // fill loop (index 5)
                "copy r2 r6",      // r6 = value to store
                "store r6 r5",     // mem[r5] = r6
                "add r5 r4 r5",    // r5++
                "add r2 r4 r2",    // r2++
                "compare r2 r3",   // r2 vs 100
                "ble -5",          // if r2 <= 100, loop back to index 5

                // reset for sum loop
                "copy 0 r2",       // r2 = 0  (index)
                "copy 200 r5",     // r5 = base address again

                // sum loop (index 13)
                "load r5 r6",      // r6 = mem[r5]
                "add r1 r6 r1",    // r1 += r6
                "add r5 r4 r5",    // r5++
                "add r2 r4 r2",    // r2++
                "compare r2 r3",   // r2 vs 100
                "blt -5",          // if r2 < 100, loop back to index 13

                "syscall 0",       // print registers
                "halt"
        };
    }

    // ── Program 3: Build linked list of 100 nodes at 200-399, then sum ────
    // Node layout: mem[addr] = data, mem[addr+1] = next ptr (0 = null)
    // r1 = sum (should be 5050 at end)
    private static String[] sumLinkedList() {
        return new String[]{
                // initialise (indices 0-6)
                "copy 0 r1",       // r1 = 0  (sum)
                "copy 1 r2",       // r2 = 1  (counter / data value)
                "copy 100 r3",     // r3 = 100
                "copy 1 r4",       // r4 = 1
                "copy 2 r5",       // r5 = 2  (node stride)
                "copy 200 r6",     // r6 = current node address
                "copy 0 r8",       // r8 = 0  (null)

                // build loop (index 7)
                "store r2 r6",     // mem[r6] = data value
                "add r6 r5 r9",    // r9 = r6 + 2  (next node address)
                "add r6 r4 r7",    // r7 = r6 + 1  (next-ptr slot address)
                "compare r2 r3",   // is r2 == 100?
                "beq 2",           // if last node, jump +2 to store null
                "store r9 r7",     // mem[r7] = next node address
                "bne 1",           // skip null store
                "store r8 r7",     // mem[r7] = 0  (null terminator)
                "add r6 r5 r6",    // r6 += 2  (advance to next node)
                "add r2 r4 r2",    // r2++
                "compare r2 r3",   // r2 vs 100
                "ble -11",         // if r2 <= 100, loop back to index 7

                // traverse & sum
                "copy 200 r6",     // r6 = head pointer

                // traverse loop (index 20)
                "compare r6 r8",   // r6 vs 0 (null)
                "beq 5",           // if null, jump to syscall
                "load r6 r7",      // r7 = data at current node
                "add r1 r7 r1",    // r1 += r7
                "add r6 r4 r7",    // r7 = r6 + 1  (next-ptr slot)
                "load r7 r6",      // r6 = next node pointer
                "bne -6",          // if r6 != 0, loop back to index 20

                "syscall 0",       // print registers
                "halt"
        };
    }
}