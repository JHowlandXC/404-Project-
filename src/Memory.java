public class Memory {
    public Word32 address = new Word32();
    public Word32 value = new Word32();
    private final Word32[] dram = new Word32[1000];

    public Memory() {
        for (int i = 0; i < 1000; i++) {
            dram[i] = new Word32();
        }
    }

    public int addressAsInt() {
        int index = 0;
        Bit temp = new Bit(false);
        for (int i = 0; i < 32; i++) {
            address.getBitN(i, temp);
            if (temp.getValue()) {
                index |= (1 << (31 - i));
            }
        }
        return index;
    }

    public void read() {
        int idx = addressAsInt();
        if (idx >= 0 && idx < 1000) {
            // Copy FROM internal array TO the public bus
            dram[idx].copy(this.value);
        }
    }

    public void write() {
        int idx = addressAsInt();
        if (idx >= 0 && idx < 1000) {
            // Copy FROM the public bus TO the internal array
            this.value.copy(dram[idx]);
        }
    }

    public void load(String[] data) {
        if (data.length > 1000) throw new IllegalArgumentException("Data exceeds memory");
        for (int i = 0; i < data.length; i++) {
            for (int j = 0; j < 32; j++) {
                boolean val = data[i].charAt(j) == '1';
                dram[i].setBitN(j, new Bit(val));
            }
        }
    }
}