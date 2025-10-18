public enum PaymentMethod {
    CASH,
    VISA,
    MASTERCARD,
    REVOLUT;

    public static PaymentMethod fromString(String s) {
        if (s == null) return CASH;
        s = s.trim().toUpperCase();
        switch (s) {
            case "CASH": return CASH;
            case "VISA": return VISA;
            case "MASTERCARD": return MASTERCARD;
            case "REVOLUT": return REVOLUT;
            default: return CASH;
        }
    }
}