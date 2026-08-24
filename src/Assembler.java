import java.util.HashMap;

public class Assembler {
    private static final HashMap<String, String> OPCODES = new HashMap<>();
    static {
        OPCODES.put("halt", "00000"); OPCODES.put("add", "00001");
        OPCODES.put("and", "00010"); OPCODES.put("multiply", "00011");
        OPCODES.put("leftshift", "00100"); OPCODES.put("subtract", "00101");
        OPCODES.put("or", "00110"); OPCODES.put("rightshift", "00111");
        OPCODES.put("syscall", "01000"); OPCODES.put("call", "01001");
        OPCODES.put("return", "01010"); OPCODES.put("compare", "01011");
        OPCODES.put("ble", "01100"); OPCODES.put("blt", "01101");
        OPCODES.put("bge", "01110"); OPCODES.put("bgt", "01111");
        OPCODES.put("beq", "10000"); OPCODES.put("bne", "10001");
        OPCODES.put("load", "10010"); OPCODES.put("store", "10011");
        OPCODES.put("copy", "10100");
    }

    public static String[] assemble(String[] input) {
        String[] result = new String[input.length];
        for (int i = 0; i < input.length; i++) {
            String[] tokens = input[i].trim().toLowerCase().split("\\s+");
            StringBuilder sb = new StringBuilder();
            String mnemonic = tokens[0];
            sb.append(OPCODES.get(mnemonic));
            if (mnemonic.equals("syscall") || mnemonic.equals("call") || mnemonic.startsWith("b")) {
                sb.append(toBinary(tokens[1], 11));
            } else if (tokens.length == 3) {
                if (tokens[1].startsWith("r")) {
                    sb.append("0").append(toBinary(tokens[1].substring(1), 5)).append(toBinary(tokens[2].substring(1), 5));
                } else {
                    sb.append("1").append(toBinary(tokens[1], 5)).append(toBinary(tokens[2].substring(1), 5));
                }
            } else sb.append("00000000000");
            result[i] = String.format("%-16s", sb.toString()).replace(' ', '0');
        }
        return result;
    }

    private static String toBinary(String val, int bits) {
        int num = Integer.parseInt(val);
        String bin = Integer.toBinaryString(num & ((1 << bits) - 1));
        return String.format("%" + bits + "s", bin).replace(' ', '0');
    }

    public static String[] finalOutput(String[] input) {
        String[] packed = new String[(int) Math.ceil(input.length / 2.0)];
        for (int i = 0; i < packed.length; i++) {
            String first = input[i * 2];
            String second = (i * 2 + 1 < input.length) ? input[i * 2 + 1] : "0000000000000000";
            packed[i] = first + second;
        }
        return packed;
    }
}