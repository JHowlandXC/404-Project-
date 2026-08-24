
public class InstructionCache {

    /** Number of Word32 slots in a single cache line. */
    private static final int LINE_SIZE = 8;

    /** Sentinel value meaning "cache is empty / invalid". */
    private static final int INVALID = -1;

    // ── cache state ──────────────────────────────────────────────────────────
    /** Word-address of slot 0 in the cached line (-1 = invalid). */
    private int lineBaseAddress = INVALID;

    /** The 8 cached words. */
    private final Word32[] line = new Word32[LINE_SIZE];

    // ── wiring ───────────────────────────────────────────────────────────────
    private final L2Cache  l2;
    private final Memory   mem;

    // ── bus ──────────────────────────────────────────────────────────────────
    /** The word returned by the most recent read(). */
    public final Word32 value = new Word32();

    // ────────────────────────────────────────────────────────────────────────
    public InstructionCache(L2Cache l2, Memory mem) {
        this.l2  = l2;
        this.mem = mem;
        for (int i = 0; i < LINE_SIZE; i++) line[i] = new Word32();
    }

    public int read(int wordAddress) {
        if (isHit(wordAddress)) {
            // ── Cache hit ────────────────────────────────────────────────────
            line[wordAddress - lineBaseAddress].copy(value);
            return 10;
        }

        // ── Cache miss: fill from L2 ─────────────────────────────────────────
        int baseAddr = alignToLine(wordAddress);
        lineBaseAddress = baseAddr;

        for (int i = 0; i < LINE_SIZE; i++) {
            // L2 read cost is intentionally NOT counted here; the 350-cycle
            // miss penalty already accounts for the full round-trip time.
            l2.readWord(baseAddr + i, mem);
            mem.value.copy(line[i]);
        }

        line[wordAddress - lineBaseAddress].copy(value);
        return 350; // 10 (check) + 340 (fill)
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    /** True when wordAddress falls inside the currently cached line. */
    private boolean isHit(int wordAddress) {
        return lineBaseAddress != INVALID
                && wordAddress >= lineBaseAddress
                && wordAddress <  lineBaseAddress + LINE_SIZE;
    }

    /** Round wordAddress down to the nearest LINE_SIZE boundary. */
    private static int alignToLine(int wordAddress) {
        return (wordAddress / LINE_SIZE) * LINE_SIZE;
    }
}