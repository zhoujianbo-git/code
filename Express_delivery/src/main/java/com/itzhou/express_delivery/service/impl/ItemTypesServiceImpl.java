package com.itzhou.express_delivery.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itzhou.express_delivery.entity.ItemTypes;
import com.itzhou.express_delivery.service.ItemTypesService;
import com.itzhou.express_delivery.mapper.ItemTypesMapper;
import org.springframework.stereotype.Service;

/**
* @author 32584
* @description 针对表【item_types】的数据库操作Service实现
* @createDate 2025-09-24 10:43:26
*/
@Service
public class ItemTypesServiceImpl extends ServiceImpl<ItemTypesMapper, ItemTypes>
    implements ItemTypesService{

}




