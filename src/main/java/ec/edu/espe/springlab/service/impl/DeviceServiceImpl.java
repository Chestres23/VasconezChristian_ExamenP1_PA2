package ec.edu.espe.springlab.service.impl;

import ec.edu.espe.springlab.domain.Device;
import ec.edu.espe.springlab.dto.DeviceCreateRequest;
import ec.edu.espe.springlab.dto.DeviceResponse;
import ec.edu.espe.springlab.repository.DeviceRepository;
import ec.edu.espe.springlab.service.DeviceService;
import ec.edu.espe.springlab.web.advice.BadRequestException;
import ec.edu.espe.springlab.web.advice.ConflictException;
import ec.edu.espe.springlab.web.advice.NotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DeviceServiceImpl implements DeviceService {

    private final DeviceRepository repo;

    public DeviceServiceImpl(DeviceRepository repo) {
        this.repo = repo;
    }

    @Override
    public DeviceResponse create(DeviceCreateRequest request) {
        if (request.getStock() == null || request.getStock() < 0) {
            throw new BadRequestException("El stock no puede ser negativo");
        }
        if (repo.existsBySerial(request.getSerial())) {
            throw new ConflictException("Serial ya está registrado");
        }

        Device device = new Device();
        device.setName(request.getName());
        device.setSerial(request.getSerial());
        device.setCategory(request.getCategory());
        device.setStock(request.getStock());
        device.setAvailable(true);
        device.setDeleted(false);

        return toResponse(repo.save(device));
    }

    @Override
    public DeviceResponse getById(Long id) {
        Device device = repo.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Dispositivo no encontrado"));
        return toResponse(device);
    }

    @Override
    public List<DeviceResponse> list() {
        return repo.findAllByDeletedFalse().stream().map(this::toResponse).toList();
    }

    @Override
    public DeviceResponse deactivate(Long id) {
        Device device = repo.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Dispositivo no encontrado"));
        device.setAvailable(false);
        return toResponse(repo.save(device));
    }

    @Override
    public DeviceResponse delete(Long id) {
        Device device = repo.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Dispositivo no encontrado"));
        device.setDeleted(true);
        return toResponse(repo.save(device));
    }

    @Override
    public Map<String, Long> stats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("total", repo.countByDeletedFalse());
        stats.put("available", repo.countByDeletedFalseAndAvailableTrue());
        stats.put("unavailable", repo.countByDeletedFalseAndAvailableFalse());
        return stats;
    }

    @Override
    public List<DeviceResponse> searchByCategory(String category) {
        return repo.findByCategoryContainingIgnoreCaseAndDeletedFalse(category)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<DeviceResponse> lowStock() {
        return repo.findByStockLessThanAndDeletedFalse(5)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private DeviceResponse toResponse(Device device) {
        DeviceResponse response = new DeviceResponse();
        response.setId(device.getId());
        response.setName(device.getName());
        response.setSerial(device.getSerial());
        response.setCategory(device.getCategory());
        response.setStock(device.getStock());
        response.setAvailable(device.getAvailable());
        response.setDeleted(device.getDeleted());
        return response;
    }
}