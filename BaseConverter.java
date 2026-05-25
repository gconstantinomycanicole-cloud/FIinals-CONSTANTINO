package core;

public class BaseConverter {

    public static boolean validateInput(String value, int base) {
        if (value == null || value.isEmpty()) return false;
        int startIndex = 0;
        if (value.charAt(0) == '-') {
            startIndex = 1;
            if (value.length() == 1) return false;
        }
        for (int i = startIndex; i < value.length(); i++) {
            if (Character.digit(value.charAt(i), base) == -1) return false;
        }
        return true;
    }

    public static long convertToDecimal(String value, int base) {
        return Long.parseLong(value, base);
    }

    public static String convertFromDecimal(long value, int base) {
        if (value < 0) return "-" + Long.toString(Math.abs(value), base).toUpperCase();
        return Long.toString(value, base).toUpperCase();
    }

    public static String performArithmetic(String n1, String n2, int b1, int b2, String op) {
        long dec1 = convertToDecimal(n1, b1);
        long dec2 = convertToDecimal(n2, b2);
        long res = 0;
        switch (op) {
            case "+":            res = dec1 + dec2; break;
            case "−": case "-": res = dec1 - dec2; break;
            case "×": case "*": res = dec1 * dec2; break;
            case "÷": case "/":
                if (dec2 == 0) throw new ArithmeticException("Division by zero prevention triggered.");
                res = dec1 / dec2;
                break;
            // Scientific mode operations
            case "%":  res = dec1 % dec2; break;
            case "<<": res = dec1 << dec2; break;
            case ">>": res = dec1 >> dec2; break;
            case "&":  res = dec1 & dec2; break;
            case "|":  res = dec1 | dec2; break;
            case "^":  res = dec1 ^ dec2; break;
        }
        return String.valueOf(res);
    }

    // Scientific mode: unary operations
    public static String performUnary(String n, int base, String op) {
        long val = convertToDecimal(n, base);
        long res;
        switch (op) {
            case "~":    res = ~val; break;
            case "ABS":  res = Math.abs(val); break;
            case "POW2": res = val * val; break;
            default: throw new ArithmeticException("Unknown unary op: " + op);
        }
        return String.valueOf(res);
    }

    // Live validation: returns null if valid, or an error message
    public static String getLiveValidationError(String value, int base) {
        if (value == null || value.isEmpty()) return null;
        int startIndex = 0;
        if (value.charAt(0) == '-') {
            startIndex = 1;
            if (value.length() == 1) return "Incomplete negative number";
        }
        String allowedChars;
        switch (base) {
            case 2:  allowedChars = "0-1"; break;
            case 8:  allowedChars = "0-7"; break;
            case 10: allowedChars = "0-9"; break;
            case 16: allowedChars = "0-9, A-F"; break;
            default: allowedChars = "valid digits"; break;
        }
        for (int i = startIndex; i < value.length(); i++) {
            if (Character.digit(value.charAt(i), base) == -1) {
                return "Invalid character '" + value.charAt(i) + "' for Base " + base + " (" + allowedChars + ")";
            }
        }
        return null;
    }
}