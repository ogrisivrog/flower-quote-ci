package studio;

public record Quote(int subtotal, int delivery, int total) {
    public static Quote calculate(int count, int price) {
        if (count < 1 || count > 100 || price < 1 || price > 100000) {
            throw new IllegalArgumentException("Invalid count or price");
        }
        int subtotal = count * price;
        int delivery = subtotal >= 10000 ? 0 : 500;
        return new Quote(subtotal, delivery, subtotal + delivery);
    }
}
