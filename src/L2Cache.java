
public class L2Cache {

    //words per line
    private static final int LINE_SIZE = 8;

    //number of lines
    private static final int NUM_LINES = 4;


    private static final int INVALID = -1;


    //address of each line
    private final int[]      tags = new int[NUM_LINES];

    // cached data
    private final Word32[][] data = new Word32[NUM_LINES][LINE_SIZE];

    public L2Cache() {
        for (int i = 0; i < NUM_LINES; i++) {
            tags[i] = INVALID;
            for (int j = 0; j < LINE_SIZE; j++) data[i][j] = new Word32();
        }
    }

    public int read(int wordAddress, Memory mem, boolean isData) {
        int lineIdx = lineIndex(wordAddress);
        int baseAddr = alignToLine(wordAddress);

        if (isHit(lineIdx, baseAddr)) {
            // Hit: copy the cached word onto the memory bus
            data[lineIdx][wordAddress - baseAddr].copy(mem.value);
            return 20;
        }

        // Miss: fill the line from main memory, then return the word
        fillLine(lineIdx, baseAddr, mem);
        data[lineIdx][wordAddress - baseAddr].copy(mem.value);

        // Instruction misses cost 340 (IC tacks on 10 more for its check).
        // Data misses cost 360 (20 check + 340 fill).
        return isData ? 360 : 340;
    }

    public int readWord(int wordAddress, Memory mem) {
        return read(wordAddress, mem, false);
    }

    public int write(int wordAddress, Word32 valueWord, Memory mem) {
        int lineIdx = lineIndex(wordAddress);
        int baseAddr = alignToLine(wordAddress);
        int cycles;

        if (isHit(lineIdx, baseAddr)) {
            // Update cached copy
            valueWord.copy(data[lineIdx][wordAddress - baseAddr]);
            cycles = 20;
        } else {
            // Write-allocate: bring the line in, then update the slot
            fillLine(lineIdx, baseAddr, mem);
            valueWord.copy(data[lineIdx][wordAddress - baseAddr]);
            cycles = 360;
        }

        // Write-through: always push to main memory
        TestConverter.fromInt(wordAddress, mem.address);
        valueWord.copy(mem.value);
        mem.write();

        return cycles;
    }

    //set index
    private static int lineIndex(int wordAddress) {
        return (wordAddress / LINE_SIZE) % NUM_LINES;
    }

    //align word address to the start
    private static int alignToLine(int wordAddress) {
        return (wordAddress / LINE_SIZE) * LINE_SIZE;
    }


    private boolean isHit(int lineIdx, int baseAddr) {
        return tags[lineIdx] == baseAddr;
    }

    private void fillLine(int lineIdx, int baseAddr, Memory mem) {
        tags[lineIdx] = baseAddr;
        for (int i = 0; i < LINE_SIZE; i++) {
            TestConverter.fromInt(baseAddr + i, mem.address);
            mem.read();
            mem.value.copy(data[lineIdx][i]);
        }
    }
}