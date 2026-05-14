package com.patilroadwaysbackend.controllers;

import com.patilroadwaysbackend.modals.requesetDtos.RouteDto;
import com.patilroadwaysbackend.services.RouteService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/route")
@AllArgsConstructor
@CrossOrigin("*")
public class RouteController {

    private final RouteService routeService;

    @PostMapping("/create")
    public ResponseEntity<?> generateRoutes(@RequestBody RouteDto routeDto) {
        return ResponseEntity.ok(routeService.createRoute(routeDto));
    }

    @GetMapping("/get-by-id")
    public ResponseEntity<?> getRouteById(@RequestParam UUID id) {
        return ResponseEntity.ok(routeService.getRouteById(id));
    }

    @PutMapping("/update")
    public ResponseEntity<?> updateRoute(@RequestBody RouteDto routeDto) {
        return ResponseEntity.ok(routeService.updateRoute(routeDto));
    }

    @DeleteMapping("/delete")
    public ResponseEntity<?> deleteRoute(@RequestParam UUID id) {
        return ResponseEntity.ok(routeService.deleteRoute(id));
    }

    @GetMapping("/get-all")
    public ResponseEntity<?> getAllRoutes(@RequestParam(defaultValue = "0") int pageNo,
                                          @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(routeService.getAllRoutes(pageNo , size));
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchRoutes(@RequestParam String keyword) {
        return ResponseEntity.ok(routeService.search(keyword));
    }
}
