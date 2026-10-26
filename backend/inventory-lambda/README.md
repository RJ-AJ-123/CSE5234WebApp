# Inventory Lambda（Person A）部署步骤

Java 21 的 inventory-management 微服务，一个 Lambda 处理三个 GET 接口：

| 接口 | 说明 |
|---|---|
| `GET /inventory-management/inventory` | 返回全部商品 |
| `GET /inventory-management/inventory/items/{id}` | 按 id 查一个商品（如 `p2`） |
| `GET /inventory-management/inventory/items?name=xxx` | 按名字模糊查（不区分大小写） |

返回字段：`id, name, price, availableQuantity, imageUrl, categoryId, category, description`。商品数据和前端 `src/data/products.ts` 一致（p1–p5），多了库存数量，Order Lambda 用它判断库存够不够。
没找到返回 404 + `{"error": "..."}`。响应头里已经带了 CORS（`Access-Control-Allow-Origin: *`）。

## 0. 先做

1. **改密码**：截图里露出了 `inventory-developer` 的密码，登录后马上在 IAM → Security credentials 里改掉。
2. **队友的 PR**：先看一下 PR 里有没有 inventory 的代码。如果已经有，对照下面的接口和字段名，和这里的代码二选一，别重复建。合并前确认 `mvn package` 能过。

## 1. 打包 jar

已经打好了：`dist/inventory-lambda-1.0.0.jar`（约 1.5 MB，含依赖）。改了代码要重打的话：

```bash
cd backend/inventory-lambda
mvn clean package
# 产物：target/inventory-lambda-1.0.0.jar（用这个，不要用 original-*.jar）
```

## 2. 建 Lambda（区域选 us-east-2 / Ohio）

1. Lambda → **Create function** → Author from scratch
2. Function name：`inventoryManagement`（和组员约定好名字，Order 那边要调）
3. Runtime：**Java 21**，Architecture 默认 x86_64
4. Execution role：默认 “Create a new role with basic Lambda permissions”（如果没权限建 role，就选组里已有的 role）
5. Create function
6. Code 标签 → **Upload from → .zip or .jar file** → 上传 jar
7. Runtime settings → Edit → Handler 改成：
   ```
   edu.osu.cse5234.inventory.InventoryHandler::handleRequest
   ```
8. （可选）Configuration → General → Memory 调到 512 MB，冷启动快一些

## 3. 在 Lambda 里测试

Test 标签 → 新建 test event，把 `events/` 里的三个 json 分别贴进去跑：

- `get-all.json` → 200，5 个商品
- `get-by-id.json` → 200，Mechanical Keyboard
- `get-by-name.json` → 200，Wireless Mouse

## 4. API Gateway（如果 C 负责，就把 Lambda 名字发给 C）

REST API → 资源树：

```
/inventory-management
  /inventory            GET  → inventoryManagement（Lambda proxy integration 打开）
    /items              GET  → inventoryManagement（URL query string 加 name）
      /{id}             GET  → inventoryManagement
```

每个 GET 都要勾 **Lambda proxy integration**；每个资源点 **Enable CORS**；最后 **Deploy API** 到一个 stage（如 `dev`），把 Invoke URL 发给组员。

浏览器验证：
```
<invoke-url>/inventory-management/inventory
<invoke-url>/inventory-management/inventory/items/p3
<invoke-url>/inventory-management/inventory/items?name=hub
```

## 5. 给 Order Lambda（B）的说明

B 可以直接调上面的 API URL，或者用 AWS SDK 直接 invoke `inventoryManagement`，用返回的 `availableQuantity` 和下单数量比较。
