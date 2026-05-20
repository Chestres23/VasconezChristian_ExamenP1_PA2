package ec.edu.espe.springlab.service;

import ec.edu.espe.springlab.dto.DeviceCreateRequest;
import ec.edu.espe.springlab.dto.DeviceResponse;

import java.util.List;
import java.util.Map;

public interface DeviceService {

    DeviceResponse create(DeviceCreateRequest request);

    DeviceResponse getById(Long id);

    List<DeviceResponse> list();

    DeviceResponse deactivate(Long id);

    DeviceResponse delete(Long id);

    Map<String, Long> stats();

    List<DeviceResponse> searchByCategory(String category);

    List<DeviceResponse> lowStock();
}