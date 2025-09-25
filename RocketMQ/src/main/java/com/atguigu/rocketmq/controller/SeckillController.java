package com.atguigu.rocketmq.controller;

import com.atguigu.rocketmq.dto.SeckillRequestDTO;
import com.atguigu.rocketmq.entity.SeckillProduct;
import com.atguigu.rocketmq.service.SeckillService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/seckill")
public class SeckillController {

    @Autowired
    private SeckillService seckillService;

    /**
     * 获取秒杀商品列表
     */
    @GetMapping("/products")
    public Map<String, Object> getSeckillProducts() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<SeckillProduct> products = seckillService.getSeckillProducts();
            
            // 获取每个商品的当前库存
            for (SeckillProduct product : products) {
                Integer currentStock = seckillService.getCurrentStock(product.getSeckillId());
                product.setSeckillStock(currentStock);
            }
            
            result.put("success", true);
            result.put("data", products);
            result.put("message", "获取成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 初始化秒杀库存
     */
    @PostMapping("/init-stock")
    public Map<String, Object> initSeckillStock() {
        Map<String, Object> result = new HashMap<>();
        try {
            seckillService.initSeckillStock();
            result.put("success", true);
            result.put("message", "库存初始化成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "库存初始化失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 秒杀接口
     */
    @PostMapping("/buy")
    public Map<String, Object> seckill(@RequestBody SeckillRequestDTO request) {
        Map<String, Object> result = new HashMap<>();
        try {
            String message = seckillService.seckill(request);
            
            if (message.contains("成功") || message.contains("已提交")) {
                result.put("success", true);
            } else {
                result.put("success", false);
            }
            result.put("message", message);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "秒杀失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 快速秒杀接口 - 使用URL参数
     */
    @PostMapping("/quick-buy")
    public Map<String, Object> quickSeckill(@RequestParam Long userId,
                                          @RequestParam Long seckillId,
                                          @RequestParam Integer quantity) {
        Map<String, Object> result = new HashMap<>();
        try {
            SeckillRequestDTO request = new SeckillRequestDTO(userId, seckillId, quantity);
            String message = seckillService.seckill(request);
            
            if (message.contains("成功") || message.contains("已提交")) {
                result.put("success", true);
            } else {
                result.put("success", false);
            }
            result.put("message", message);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "秒杀失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 获取指定商品的当前库存
     */
    @GetMapping("/stock/{seckillId}")
    public Map<String, Object> getCurrentStock(@PathVariable Long seckillId) {
        Map<String, Object> result = new HashMap<>();
        try {
            Integer stock = seckillService.getCurrentStock(seckillId);
            result.put("success", true);
            result.put("seckillId", seckillId);
            result.put("currentStock", stock);
            result.put("message", "获取库存成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取库存失败: " + e.getMessage());
        }
        return result;
    }
}