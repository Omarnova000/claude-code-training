package s2gx

class OrderLine {
    Product product
    int quantity

    BigDecimal getPrice() { (product?.price ?: BigDecimal.ZERO) * quantity }

    String toString() {
        "$quantity $product @ $product.price = $price"
    }

    static belongsTo = Order

    static constraints = {
        quantity min:0
    }
}
