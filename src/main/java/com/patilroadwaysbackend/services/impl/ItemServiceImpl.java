package com.patilroadwaysbackend.services.impl;

import com.patilroadwaysbackend.modals.Item;
import com.patilroadwaysbackend.modals.reponses.PaginatedResponse;
import com.patilroadwaysbackend.modals.requesetDtos.ItemDto;
import com.patilroadwaysbackend.repositories.ItemRepository;
import com.patilroadwaysbackend.services.ItemService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@AllArgsConstructor
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;
    private final PaginationResponseImpl paginationResponse;

    @Override
    public Item createItem(ItemDto itemDto) {
        Item item = new Item();
        item.setItemName(itemDto.getItemName());
        item.setItemPrice(itemDto.getItemPrice());
        return itemRepository.save(item);
    }

    @Override
    public ItemDto getItemById(UUID itemId) {
        return itemResponse(itemRepository.findById(itemId).orElseThrow(() -> new RuntimeException("Item not found")));
    }

    /**
     * Convert Item entity to ItemDto
     * @param item
     * @return
     */
    public ItemDto itemResponse(Item item){
        ItemDto itemDto = new ItemDto();
        itemDto.setId(item.getId());
        itemDto.setItemName(item.getItemName());
        itemDto.setItemPrice(item.getItemPrice());
        return itemDto;
    }

    @Override
    public Item updateItem(UUID itemId, ItemDto itemDto) {
        Optional<Item> optionalItem = itemRepository.findById(itemId);
        if (optionalItem.isPresent()) {
            Item item = optionalItem.get();
            item.setItemName(itemDto.getItemName());
            item.setItemPrice(itemDto.getItemPrice());
            return itemRepository.save(item);
        }else {
            throw new RuntimeException("Item not found");
        }
    }

    @Override
    public boolean deleteItem(UUID itemId) {
        Optional<Item> optionalItem = itemRepository.findById(itemId);
        if (optionalItem.isPresent()){
            itemRepository.delete(optionalItem.get());
            return true;
        }
        return false;
    }

    @Override
    public PaginatedResponse<ItemDto> getAllItems(int pageNo, int size) {
        Pageable pageable = PageRequest.of(pageNo, size);
        Page<Item> allItems = itemRepository.findAll(pageable);
        List<ItemDto> list = allItems.getContent().stream().map(this::itemResponse).toList();
        return paginationResponse.buildPaginatedResponse(list, allItems);
    }

    @Override
    public List<ItemDto> search(String keyword) {
        Specification<Item> specification = (root, query, criteriaBuilder) -> {
            String likePattern = "%" + keyword.toLowerCase() + "%";
            return criteriaBuilder.or(
                            criteriaBuilder.like(criteriaBuilder.lower(root.get("itemName")), likePattern)
            );
        };
        return itemRepository.findAll(specification).stream().map(this::itemResponse).toList();
    }
}
