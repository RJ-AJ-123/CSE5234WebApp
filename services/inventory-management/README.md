# Inventory management

Java 21 / Spring Boot 4.1.1 库存微服务，与 `order-processing` 使用相同的 Lambda 适配器和打包方式。

- `InventoryManagementApplication`：Spring Boot 入口。
- `controller/InventoryController`：HTTP 路由、查询参数、状态码和跨域。
- `service/InventoryService`：库存数据和查询逻辑；Lab 7 允许服务内部硬编码数据。
- `dto/Item`：商品 JSON 字段。

## 接口

| 接口 | 返回 |
|---|---|
| `GET /inventory-management/inventory` | 全部商品数组 |
| `GET /inventory-management/inventory/items/{id}` | 单个商品对象 |
| `GET /inventory-management/inventory/items?name=mouse` | 名称包含关键字的商品数组，不区分大小写 |
| `GET /inventory-management/inventory/items?id=p2` | 单个商品对象，兼容原来的查询参数写法 |

字段保持为 `id, name, price, availableQuantity, imageUrl, categoryId, category, description`。
未找到 ID 或名称时返回 HTTP 404 和 `{"error":"..."}`；ID 查询优先于名称查询。
跨域允许任意 Origin、GET/OPTIONS 和 Content-Type。商品数据和图片文件名沿用原实现。

## 构建

在仓库根目录执行（需要 JDK 21 和 Maven）：

```shell
mvn -f services/inventory-management/pom.xml package
```

上传产物为 `services/inventory-management/target/inventory-management-0.0.1-SNAPSHOT.jar`，
其中包含 Lambda 所需依赖。`original-*.jar` 不用于部署。
本地开发可在 IDE 运行 `InventoryManagementApplication`，默认端口 8081，可用 `PORT` 覆盖。

## 更新现有 Lambda

继续使用原来的 `inventoryManagement` 函数和 API Gateway 路由，区域为 `us-east-2`。
这次从原生 Handler 迁到 Spring Boot，上传新 JAR 时还需要更新两项设置：

1. Runtime settings 中保持 Java 21，将 **Handler** 改成：
   ```text
   com.amazonaws.serverless.proxy.spring.SpringDelegatingLambdaContainerHandler
   ```
2. Configuration → Environment variables 中添加 **MAIN_CLASS**：
   ```text
   com.cse5234.inventorymanagement.InventoryManagementApplication
   ```

建议将内存设置为 1024 MB、超时设置为 30 秒，给 Spring Boot 冷启动留出时间。
原来的函数名、执行角色、API 路径、REST API Lambda proxy integration 和 Gateway OPTIONS 配置继续沿用。
订单服务仍通过 HTTP 调用上述接口并读取 `availableQuantity`，无需更换 URL 或 JSON 字段。

## 验证

`mvn package` 会运行接口回归测试。`events-examples/` 中三个 JSON 是 Lambda 控制台 Test 输入，
模拟 API Gateway 的 REST proxy 事件，依次应返回全部 5 个商品、p2 和包含 Wireless Mouse 的数组。
实际部署后也应检查不存在的 ID 返回 404，以及响应的跨域头。
