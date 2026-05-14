package com.patilroadwaysbackend.services.impl;

import com.patilroadwaysbackend.modals.Route;
import com.patilroadwaysbackend.modals.reponses.PaginatedResponse;
import com.patilroadwaysbackend.modals.requesetDtos.RouteDto;
import com.patilroadwaysbackend.repositories.RouteRepository;
import com.patilroadwaysbackend.services.RouteService;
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
public class RouteServiceImpl implements RouteService {

    private final RouteRepository routeRepository;
    private final PaginationResponseImpl paginationResponse;

    @Override
    public Route createRoute(RouteDto routeDto) {
        Route route = new Route();
        route.setRouteName(routeDto.getRouteName());
        route.setRouteFrom(routeDto.getFrom());
        route.setRoutTo(routeDto.getTo());
        return routeRepository.save(route);
    }

    @Override
    public RouteDto getRouteById(UUID routeId) {
        return routeResponse(routeRepository.findById(routeId).orElseThrow(() -> new RuntimeException("Route not found")));
    }

    /**
     * Convert Route to RouteDto
     * @param route
     * @return
     */
    public RouteDto routeResponse(Route route){
        RouteDto routeDto = new RouteDto();
        routeDto.setId(route.getId());
        routeDto.setRouteName(route.getRouteName());
        routeDto.setFrom(route.getRouteFrom());
        routeDto.setTo(route.getRoutTo());
        return routeDto;
    }

    @Override
    public Route updateRoute(RouteDto routeDto) {
        Optional<Route> optionalRoute = routeRepository.findById(routeDto.getId());
        if (optionalRoute.isPresent()){
            Route route = optionalRoute.get();
            route.setRouteName(routeDto.getRouteName());
            route.setRouteFrom(routeDto.getFrom());
            route.setRoutTo(routeDto.getTo());
            return routeRepository.save(route);
        }
        return null;
    }

    @Override
    public Boolean deleteRoute(UUID routeId) {
        Optional<Route> optionalRoute = routeRepository.findById(routeId);
        if (optionalRoute.isPresent()){
            routeRepository.delete(optionalRoute.get());
            return true;
        }
        return null;
    }

    @Override
    public PaginatedResponse<RouteDto> getAllRoutes(int pageNo, int size) {
        Page<Route> routes = routeRepository.findAll(PageRequest.of(pageNo, size));
        if (!routes.getContent().isEmpty()){
            List<RouteDto> routeDtos = routes.getContent().stream().map(this::routeResponse).toList();
            return paginationResponse.buildPaginatedResponse(routeDtos, routes);
        }
        return null;
    }

    @Override
    public List<RouteDto> search(String keyword) {
        Specification<Route> specification = (root, query, criteriaBuilder) ->{
            String likePattern = "%" + keyword.toLowerCase() + "%";
            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("routeName")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("routeFrom")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("routTo")), likePattern)
            );
        };
        return routeRepository.findAll(specification).stream().map(this::routeResponse).toList();
    }
}
