package ec.edu.espe.springlab.repository;

import ec.edu.espe.springlab.domain.Device;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeviceRepository extends JpaRepository<Device, Long> {

    Optional<Device> findByIdAndDeletedFalse(Long id);

    boolean existsBySerial(String serial);

    List<Device> findAllByDeletedFalse();

    List<Device> findByCategoryContainingIgnoreCaseAndDeletedFalse(String category);

    List<Device> findByStockLessThanAndDeletedFalse(Integer stock);

    long countByDeletedFalse();

    long countByDeletedFalseAndAvailableTrue();

    long countByDeletedFalseAndAvailableFalse();
}