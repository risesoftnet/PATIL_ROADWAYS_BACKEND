package com.patilroadwaysbackend.controllers;

import com.patilroadwaysbackend.modals.requesetDtos.ItemDto;
import com.patilroadwaysbackend.services.ItemService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/item")
@AllArgsConstructor
@CrossOrigin("*")
public class ItemController {

    private final ItemService itemService;

    @PostMapping("/create")
    public ResponseEntity<?> createItem(@RequestBody ItemDto itemDto) {
        return ResponseEntity.ok(itemService.createItem(itemDto));
    }

    @GetMapping("/get-by-id")
    public ResponseEntity<?> getItemById(@RequestParam UUID id) {
        return ResponseEntity.ok(itemService.getItemById(id));
    }

    @PutMapping("/update")
    public ResponseEntity<?> updateItem(@RequestParam UUID id, @RequestBody ItemDto itemDto) {
        return ResponseEntity.ok(itemService.updateItem(id, itemDto));
    }

    @DeleteMapping("/delete")
    public ResponseEntity<?> deleteItem(@RequestParam UUID id) {
        return ResponseEntity.ok(itemService.deleteItem(id));
    }

    @GetMapping("/get-all")
    public ResponseEntity<?> getAllItems(@RequestParam(defaultValue = "0") int pageNo,
                                         @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(itemService.getAllItems(pageNo , size));
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchItems(@RequestParam String keyword) {
        return ResponseEntity.ok(itemService.search(keyword));
    }
}
