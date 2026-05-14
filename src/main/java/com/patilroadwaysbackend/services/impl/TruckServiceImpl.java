package com.patilroadwaysbackend.services.impl;

import com.patilroadwaysbackend.modals.Truck;
import com.patilroadwaysbackend.modals.reponses.PaginatedResponse;
import com.patilroadwaysbackend.modals.requesetDtos.TruckDto;
import com.patilroadwaysbackend.repositories.TruckRepository;
import com.patilroadwaysbackend.services.TruckService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@AllArgsConstructor
public class TruckServiceImpl implements TruckService {

    private final TruckRepository truckRepository;
    private final PaginationResponseImpl paginationResponse;

    @Override
    public Truck createTruck(TruckDto truckDto) {
        truckRepository.findByTruckNumber(truckDto.getTruckNumber()).ifPresent(t -> {
            throw new RuntimeException("Truck with number " + truckDto.getTruckNumber() + " already exists.");
        });
        Truck truck = new Truck();
        truck.setName(truckDto.getName());
        truck.setTruckNumber(truckDto.getTruckNumber());
        truck.setOwnerName(truckDto.getOwnerName());
        truck.setOwnerContact(truckDto.getOwnerContact());
        truck.setCapacity(truckDto.getCapacity());
        return truckRepository.save(truck);
    }

    @Override
    public TruckDto getTruckById(UUID truckId) {
        Optional<Truck> truck = truckRepository.findById(truckId);
        return responseTruck(truck.get());
    }

    /**
     * Convert Truck entity to TruckDto
     * @param truck
     * @return
     */
    public TruckDto responseTruck(Truck truck){
        TruckDto truckDto = new TruckDto();
        truckDto.setId(truck.getId());
        truckDto.setName(truck.getName());
        truckDto.setTruckNumber(truck.getTruckNumber());
        truckDto.setOwnerName(truck.getOwnerName());
        truckDto.setOwnerContact(truck.getOwnerContact());
        truckDto.setCapacity(truck.getCapacity());
        truckDto.setIsAvailable(truck.getIsAvailable());
        return truckDto;
    }

    @Override
    public Truck updateTruck(UUID truckId, TruckDto truckDto) {
        Optional<Truck> truck = truckRepository.findById(truckId);
        if (truck.isPresent()){
            Truck existingTruck = truck.get();
            existingTruck.setName(truckDto.getName());
            existingTruck.setTruckNumber(truckDto.getTruckNumber());
            existingTruck.setOwnerName(truckDto.getOwnerName());
            existingTruck.setOwnerContact(truckDto.getOwnerContact());
            existingTruck.setCapacity(truckDto.getCapacity());
            existingTruck.setIsAvailable(truckDto.getIsAvailable());
            return truckRepository.save(existingTruck);
        }else {
            throw new RuntimeException("Truck not found with id: " + truckId);
        }
    }

    @Override
    public boolean deleteTruck(UUID truckId) {
        Optional<Truck> truck = truckRepository.findById(truckId);
        if (truck.isPresent()){
            truckRepository.delete(truck.get());
            return true;
        }
        return false;
    }

    @Override
    public boolean isTruckAvailable(UUID truckId) {
        Optional<Truck> truck = truckRepository.findById(truckId);
        return truck.isPresent() && truck.get().getIsAvailable();
    }

    @Override
    public PaginatedResponse<TruckDto> getAllTrucks(int pageNo, int size) {
        Page<Truck> trucks = truckRepository.findAll(PageRequest.of(pageNo, size));
        if(!trucks.getContent().isEmpty()){
            List<TruckDto> truckDtos = trucks.getContent().stream().map(this::responseTruck).toList();
            return paginationResponse.buildPaginatedResponse(truckDtos , trucks);
        }
        return null;
    }

    @Override
    public List<TruckDto> search(String keyword) {
        Specification<Truck> truckSpecification = (root, query, criteriaBuilder) ->{
            String likePattern = "%" + keyword.toLowerCase() + "%";
            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("truckNumber")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("ownerName")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("ownerContact")), likePattern)
            );
        };
        return truckRepository.findAll(truckSpecification).stream().map(this::responseTruck).toList();
    }
}
