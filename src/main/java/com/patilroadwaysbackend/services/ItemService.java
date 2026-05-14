package com.patilroadwaysbackend.services;

import com.patilroadwaysbackend.modals.Item;
import com.patilroadwaysbackend.modals.reponses.PaginatedResponse;
import com.patilroadwaysbackend.modals.requesetDtos.ItemDto;

import java.util.List;
import java.util.UUID;

public interface ItemService {

    Item createItem(ItemDto itemDto);

    ItemDto getItemById(UUID itemId);

    Item updateItem(UUID itemId, ItemDto itemDto);

    boolean deleteItem(UUID itemId);

    PaginatedResponse<ItemDto> getAllItems(int pageNo, int size);

    List<ItemDto> search(String keyword);
}
