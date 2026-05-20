package ec.edu.espe.springlab.repository;

import ec.edu.espe.springlab.domain.Device;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class DeviceRepositoryTest {

    @Autowired
    private DeviceRepository repository;

    @Test
    void shouldFindDevicesByPartialCategory() {
        Device laptop = new Device();
        laptop.setName("Laptop Office");
        laptop.setSerial("ABC-001");
        laptop.setCategory("Laptop");
        laptop.setStock(8);
        laptop.setAvailable(true);

        Device gamer = new Device();
        gamer.setName("Laptop Gamer");
        gamer.setSerial("ABC-002");
        gamer.setCategory("Laptop Gamer");
        gamer.setStock(4);
        gamer.setAvailable(true);

        Device router = new Device();
        router.setName("Router WiFi");
        router.setSerial("ABC-003");
        router.setCategory("Router");
        router.setStock(10);
        router.setAvailable(true);

        repository.save(laptop);
        repository.save(gamer);
        repository.save(router);

        var result = repository.findByCategoryContainingIgnoreCaseAndDeletedFalse("lap");

        assertThat(result).extracting(Device::getCategory)
                .contains("Laptop", "Laptop Gamer")
                .doesNotContain("Router");
    }

    @Test
    void shouldFindLowStockDevices() {
        Device one = new Device();
        one.setName("Access Point");
        one.setSerial("ABC-010");
        one.setCategory("Network");
        one.setStock(2);
        one.setAvailable(true);

        Device two = new Device();
        two.setName("Switch");
        two.setSerial("ABC-011");
        two.setCategory("Network");
        two.setStock(4);
        two.setAvailable(true);

        Device three = new Device();
        three.setName("Monitor");
        three.setSerial("ABC-012");
        three.setCategory("Peripherals");
        three.setStock(6);
        three.setAvailable(true);

        repository.save(one);
        repository.save(two);
        repository.save(three);

        var result = repository.findByStockLessThanAndDeletedFalse(5);

        assertThat(result).hasSize(2);
    }
}