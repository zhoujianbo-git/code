package com.itzhou.express_delivery.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itzhou.express_delivery.entity.Notifications;
import com.itzhou.express_delivery.mapper.NotificationsMapper;
import com.itzhou.express_delivery.service.NotificationsService;
import org.springframework.stereotype.Service;
/**
* @author 32584
* @description 针对表【notifications】的数据库操作Service实现
* @createDate 2025-09-24 10:43:26
*/


@Service
public class NotificationsServiceImpl extends ServiceImpl<NotificationsMapper, Notifications>
    implements NotificationsService {

}


