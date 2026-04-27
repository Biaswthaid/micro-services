# 用户服务 API 文档

## 基础信息

- **服务名称**: user-service
- **端口**: 8081
- **基础路径**: /api/user

---

## API 接口

### 1. 用户注册

**接口地址**: `POST /api/user/register`

**请求参数**:
```json
{
  "username": "testuser",
  "password": "Test1234",
  "confirmPassword": "Test1234",
  "nickname": "测试用户",
  "phone": "13800138000",
  "email": "test@example.com"
}
```

**参数说明**:
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| username | String | 是 | 用户名，4-20位字母、数字或下划线 |
| password | String | 是 | 密码，8-20位，包含大小写字母和数字 |
| confirmPassword | String | 是 | 确认密码 |
| nickname | String | 否 | 昵称 |
| phone | String | 否 | 手机号 |
| email | String | 否 | 邮箱 |

**响应示例**:
```json
{
  "code": 200,
  "message": "注册成功",
  "data": 1,
  "timestamp": 1234567890
}
```

---

### 2. 用户登录

**接口地址**: `POST /api/user/login`

**请求参数**:
```json
{
  "username": "testuser",
  "password": "Test1234"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "tokenType": "Bearer",
    "expiresIn": 86400,
    "userId": 1,
    "username": "testuser",
    "nickname": "测试用户",
    "avatar": null
  },
  "timestamp": 1234567890
}
```

---

### 3. 获取用户信息

**接口地址**: `GET /api/user/{userId}`

**路径参数**:
- userId: 用户ID

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "username": "testuser",
    "nickname": "测试用户",
    "avatar": null,
    "phone": "13800138000",
    "email": "test@example.com",
    "gender": 0,
    "status": 1,
    "createdAt": "2026-04-27T10:00:00",
    "updatedAt": "2026-04-27T10:00:00"
  },
  "timestamp": 1234567890
}
```

---

### 4. 更新用户信息

**接口地址**: `PUT /api/user/update`

**请求参数**:
```json
{
  "id": 1,
  "nickname": "新昵称",
  "avatar": "http://example.com/avatar.jpg",
  "phone": "13800138001",
  "email": "new@example.com",
  "gender": 1
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "更新成功",
  "data": null,
  "timestamp": 1234567890
}
```

---

### 5. 健康检查

**接口地址**: `GET /api/user/health`

**响应示例**:
```json
{
  "code": 200,
  "message": "user-service is running",
  "data": null,
  "timestamp": 1234567890
}
```

---

## 收货地址管理 API

### 6. 添加地址

**接口地址**: `POST /api/address/add?userId={userId}`

**请求头**:
```
Authorization: Bearer {token}
```

**请求参数**:
```json
{
  "receiverName": "张三",
  "receiverPhone": "13800138000",
  "province": "广东省",
  "city": "深圳市",
  "district": "南山区",
  "detailAddress": "科技南路1001号",
  "isDefault": 1
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "添加成功",
  "data": 1,
  "timestamp": 1234567890
}
```

---

### 7. 更新地址

**接口地址**: `PUT /api/address/update?userId={userId}`

**请求头**:
```
Authorization: Bearer {token}
```

**请求参数**:
```json
{
  "id": 1,
  "receiverName": "李四",
  "receiverPhone": "13800138001",
  "province": "广东省",
  "city": "深圳市",
  "district": "福田区",
  "detailAddress": "深南大道1002号",
  "isDefault": 0
}
```

---

### 8. 删除地址

**接口地址**: `DELETE /api/address/delete/{addressId}?userId={userId}`

**请求头**:
```
Authorization: Bearer {token}
```

---

### 9. 获取地址列表

**接口地址**: `GET /api/address/list?userId={userId}`

**请求头**:
```
Authorization: Bearer {token}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "userId": 1,
      "receiverName": "张三",
      "receiverPhone": "13800138000",
      "province": "广东省",
      "city": "深圳市",
      "district": "南山区",
      "detailAddress": "科技南路1001号",
      "isDefault": 1,
      "createdAt": "2026-04-27T10:00:00",
      "updatedAt": "2026-04-27T10:00:00"
    }
  ],
  "timestamp": 1234567890
}
```

---

### 10. 获取默认地址

**接口地址**: `GET /api/address/default?userId={userId}`

**请求头**:
```
Authorization: Bearer {token}
```

---

### 11. 设置默认地址

**接口地址**: `PUT /api/address/setDefault/{addressId}?userId={userId}`

**请求头**:
```
Authorization: Bearer {token}
```

---

## 测试用例

### 使用 cURL 测试

#### 1. 注册用户

```bash
curl -X POST http://localhost:8081/api/user/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "Test1234",
    "confirmPassword": "Test1234",
    "nickname": "测试用户",
    "phone": "13800138000",
    "email": "test@example.com"
  }'
```

#### 2. 用户登录

```bash
curl -X POST http://localhost:8081/api/user/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "Test1234"
  }'
```

#### 3. 获取用户信息

```bash
curl -X GET http://localhost:8081/api/user/1
```

#### 4. 更新用户信息

```bash
curl -X PUT http://localhost:8081/api/user/update \
  -H "Content-Type: application/json" \
  -d '{
    "id": 1,
    "nickname": "新昵称",
    "phone": "13800138001"
  }'
```

#### 5. 添加地址（需要Token）

```bash
# 先登录获取Token
TOKEN=$(curl -s -X POST http://localhost:8081/api/user/login \
  -H "Content-Type: application/json" \
  -d '{"username": "testuser", "password": "Test1234"}' | jq -r '.data.token')

# 添加地址
curl -X POST "http://localhost:8081/api/address/add?userId=1" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "receiverName": "张三",
    "receiverPhone": "13800138000",
    "province": "广东省",
    "city": "深圳市",
    "district": "南山区",
    "detailAddress": "科技南路1001号",
    "isDefault": 1
  }'
```

#### 6. 获取地址列表

```bash
curl -X GET "http://localhost:8081/api/address/list?userId=1" \
  -H "Authorization: Bearer $TOKEN"
```

---

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 参数错误 |
| 401 | 未认证 |
| 500 | 系统异常 |
| 600 | 业务异常 |

---

## 常见错误

### 1. 用户名已存在
```json
{
  "code": 600,
  "message": "用户名已存在",
  "data": null
}
```

### 2. 密码不一致
```json
{
  "code": 600,
  "message": "两次输入的密码不一致",
  "data": null
}
```

### 3. 用户名或密码错误
```json
{
  "code": 600,
  "message": "用户名或密码错误",
  "data": null
}
```

### 4. 账号已被禁用
```json
{
  "code": 600,
  "message": "账号已被禁用",
  "data": null
}
```

---

## JWT Token 使用

登录成功后，在后续请求的 Header 中携带 Token：

```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

---

## 注意事项

1. **密码要求**: 8-20位，必须包含大小写字母和数字
2. **用户名要求**: 4-20位，只能是字母、数字或下划线
3. **Token 有效期**: 24小时
4. **手机号格式**: 中国大陆11位手机号
5. **邮箱格式**: 标准邮箱格式

---

**文档版本**: v1.0  
**最后更新**: 2026-04-27
