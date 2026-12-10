package s2gx

/**
 * Persistence operations for orders, extracted from OrderController.
 * Transactions: relies on the Grails default (transactional services), and
 * joins the transaction opened by the controller's @Transactional actions.
 */
class OrderService {

    List<Order> list(Map params) {
        Order.list(params)
    }

    int count() {
        Order.count()
    }

    Order save(Order order) {
        order.save flush: true
    }

    void delete(Order order) {
        order.delete flush: true
    }
}
