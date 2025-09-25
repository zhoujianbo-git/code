package com.itzhou.express_delivery.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itzhou.express_delivery.entity.Payments;
import com.itzhou.express_delivery.service.PaymentsService;
import com.itzhou.express_delivery.mapper.PaymentsMapper;
import org.springframework.stereotype.Service;

/**
* @author 32584
* @description 针对表【payments】的数据库操作Service实现
* @createDate 2025-09-24 10:43:26
*/
@Service
public class PaymentsServiceImpl extends ServiceImpl<PaymentsMapper, Payments>
    implements PaymentsService{

}




