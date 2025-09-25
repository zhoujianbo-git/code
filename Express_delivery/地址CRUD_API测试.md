# 地址CRUD API测试文档

## API端点概览

所有地址相关的API都需要JWT认证，请在请求头中包含：
```
Authorization: Bearer <your_jwt_token>
```

## 1. 添加收货地址

**POST** `/api/v1/addresses`

### 请求体示例：
```json
{
    "addressName": "宿舍地址",
    "campus": "南校区",
    "building": "1号楼",
    "room": "101",
    "isDefault": true
}
```

### 响应示例：
```json
{
    "code": 200,
    "message": "操作成功",
    "data": {
        "addressId": 1,
        "addressName": "宿舍地址",
        "campus": "南校区",
        "building": "1号楼",
        "room": "101",
        "isDefault": true,
        "createdAt": "2024-01-15T10:30:00",
        "updatedAt": "2024-01-15T10:30:00"
    }
}
```

## 2. 获取用户地址列表

**GET** `/api/v1/addresses`

### 响应示例：
```json
{
    "code": 200,
    "message": "操作成功",
    "data": [
        {
            "addressId": 1,
            "addressName": "宿舍地址",
            "campus": "南校区",
            "building": "1号楼",
            "room": "101",
            "isDefault": true,
            "createdAt": "2024-01-15T10:30:00",
            "updatedAt": "2024-01-15T10:30:00"
        },
        {
            "addressId": 2,
            "addressName": "教学楼地址",
            "campus": "北校区",
            "building": "教学楼A",
            "room": "201",
            "isDefault": false,
            "createdAt": "2024-01-15T11:00:00",
            "updatedAt": "2024-01-15T11:00:00"
        }
    ]
}
```

## 3. 更新地址信息

**PUT** `/api/v1/addresses/{addressId}`

### 请求体示例：
```json
{
    "addressName": "更新后的地址名称",
    "campus": "南校区",
    "building": "2号楼",
    "room": "202",
    "isDefault": false
}
```

### 响应示例：
```json
{
    "code": 200,
    "message": "操作成功",
    "data": {
        "addressId": 1,
        "addressName": "更新后的地址名称",
        "campus": "南校区",
        "building": "2号楼",
        "room": "202",
        "isDefault": false,
        "createdAt": "2024-01-15T10:30:00",
        "updatedAt": "2024-01-15T12:00:00"
    }
}
```

## 4. 删除地址

**DELETE** `/api/v1/addresses/{addressId}`

### 响应示例：
```json
{
    "code": 200,
    "message": "操作成功",
    "data": null
}
```

## 错误响应示例

### 地址不存在：
```json
{
    "code": 404,
    "message": "地址不存在",
    "data": null
}
```

### 参数验证失败：
```json
{
    "code": 400,
    "message": "参数验证失败",
    "data": {
        "addressName": "地址名称不能为空",
        "campus": "校区不能为空"
    }
}
```

## 测试用例

### 测试场景1：正常流程
1. 添加第一个地址（设为默认）
2. 添加第二个地址（非默认）
3. 获取地址列表，验证默认地址排序
4. 更新第二个地址为默认，验证第一个地址自动变为非默认
5. 删除一个地址

### 测试场景2：边界条件
1. 尝试更新不存在的地址
2. 尝试删除不存在的地址
3. 尝试访问其他用户的地址

### 测试场景3：数据验证
1. 提交空的地址名称
2. 提交超长的字段值
3. 提交无效的数据格式

## 注意事项

1. 所有API都需要用户认证
2. 用户只能操作自己的地址
3. 设置新的默认地址时，原默认地址会自动变为非默认
4. 地址列表按默认地址优先，然后按创建时间倒序排列
5. 删除地址是物理删除，不可恢复