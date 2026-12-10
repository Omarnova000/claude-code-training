package s2gx

import grails.test.mixin.*
import spock.lang.Specification

@TestFor(OrderService)
@Mock([Order, Customer])
class OrderServiceSpec extends Specification {

    private Order newOrder(String number) {
        new Order(number: number, customer: new Customer(name: 'c').save(failOnError: true))
    }

    void "save persists a valid order"() {
        when:
        service.save(newOrder('1'))

        then:
        service.count() == 1
        service.list([:])*.number == ['1']
    }

    void "delete removes the order"() {
        given:
        Order order = service.save(newOrder('1'))

        when:
        service.delete(order)

        then:
        service.count() == 0
    }
}
