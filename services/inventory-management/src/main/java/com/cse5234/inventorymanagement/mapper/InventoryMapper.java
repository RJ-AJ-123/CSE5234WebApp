package com.cse5234.inventorymanagement.mapper;

import com.cse5234.inventorymanagement.dto.Item;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

/** SQL and Item constructor mapping are defined in mapper/InventoryMapper.xml. */
@Mapper
public interface InventoryMapper {
    List<Item> findAll();

    Optional<Item> findById(@Param("id") String id);

    List<Item> findByName(@Param("pattern") String pattern);
}
