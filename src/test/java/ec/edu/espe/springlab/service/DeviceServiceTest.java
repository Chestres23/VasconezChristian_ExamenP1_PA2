package ec.edu.espe.springlab.service;

import ec.edu.espe.springlab.domain.Device;
import ec.edu.espe.springlab.dto.DeviceCreateRequest;
import ec.edu.espe.springlab.repository.DeviceRepository;
import ec.edu.espe.springlab.service.impl.DeviceServiceImpl;
import ec.edu.espe.springlab.web.advice.BadRequestException;
import ec.edu.espe.springlab.web.advice.ConflictException;
import ec.edu.espe.springlab.web.advice.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Import(DeviceServiceImpl.class)
class DeviceServiceTest {

    @Autowired
    private DeviceServiceImpl service;

    @Autowired
    private DeviceRepository repository;

    @Test
    void shouldNotAllowDuplicateSerial() {
        Device existing = new Device();
        existing.setName("Existing Device");
        existing.setSerial("ABC-001");
        existing.setCategory("Laptop");
        existing.setStock(7);
        existing.setAvailable(true);

        repository.save(existing);

        DeviceCreateRequest request = new DeviceCreateRequest();
        request.setName("New Device");
        request.setSerial("ABC-001");
        request.setCategory("Router");
        request.setStock(3);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(ConflictException.class);
        assertThat(repository.count()).isEqualTo(1);
    }

    @Test
    void shouldNotAllowNegativeStock() {
        DeviceCreateRequest request = new DeviceCreateRequest();
        request.setName("Invalid Device");
        request.setSerial("NEG-001");
        request.setCategory("Peripherals");
        request.setStock(-1);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void shouldDeactivateDevice() {
        Device device = new Device();
        device.setName("Laptop Office");
        device.setSerial("ABC-010");
        device.setCategory("Laptop");
        device.setStock(9);
        device.setAvailable(true);

        repository.save(device);

        var response = service.deactivate(device.getId());
        var stored = repository.findById(device.getId()).orElseThrow();

        assertThat(response.getAvailable()).isFalse();
        assertThat(stored.getAvailable()).isFalse();
        assertThat(stored.getName()).isEqualTo("Laptop Office");
        assertThat(stored.getSerial()).isEqualTo("ABC-010");
        assertThat(stored.getCategory()).isEqualTo("Laptop");
    }

    @Test
    void shouldReturnCorrectStats() {
        Device a = new Device();
        a.setName("Device A");
        a.setSerial("ABC-020");
        a.setCategory("Laptop");
        a.setStock(8);
        a.setAvailable(true);

        Device b = new Device();
        b.setName("Device B");
        b.setSerial("ABC-021");
        b.setCategory("Router");
        b.setStock(5);
        b.setAvailable(true);

        Device c = new Device();
        c.setName("Device C");
        c.setSerial("ABC-022");
        c.setCategory("Printer");
        c.setStock(2);
        c.setAvailable(false);

        repository.save(a);
        repository.save(b);
        repository.save(c);

        var stats = service.stats();

        assertThat(stats.get("total")).isEqualTo(3L);
        assertThat(stats.get("available")).isEqualTo(2L);
        assertThat(stats.get("unavailable")).isEqualTo(1L);
    }

    @Test
    void shouldSoftDeleteDevice() {
        Device device = new Device();
        device.setName("Printer Office");
        device.setSerial("ABC-030");
        device.setCategory("Printer");
        device.setStock(6);
        device.setAvailable(true);

        repository.save(device);

        var response = service.delete(device.getId());
        var stored = repository.findById(device.getId()).orElseThrow();

        assertThat(response.getDeleted()).isTrue();
        assertThat(stored.getDeleted()).isTrue();
        assertThat(service.list()).extracting(ec.edu.espe.springlab.dto.DeviceResponse::getId)
                .doesNotContain(device.getId());
        assertThatThrownBy(() -> service.getById(device.getId()))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldSearchByPartialCategory() {
        Device a = new Device();
        a.setName("Laptop");
        a.setSerial("ABC-040");
        a.setCategory("Laptop");
        a.setStock(9);
        a.setAvailable(true);

        Device b = new Device();
        b.setName("Laptop Gamer");
        b.setSerial("ABC-041");
        b.setCategory("Laptop Gamer");
        b.setStock(7);
        b.setAvailable(true);

        Device c = new Device();
        c.setName("Router");
        c.setSerial("ABC-042");
        c.setCategory("Router");
        c.setStock(10);
        c.setAvailable(true);

        repository.save(a);
        repository.save(b);
        repository.save(c);

        var result = service.searchByCategory("lap");

        assertThat(result).extracting(ec.edu.espe.springlab.dto.DeviceResponse::getCategory)
                .contains("Laptop", "Laptop Gamer")
                .doesNotContain("Router");
    }
}