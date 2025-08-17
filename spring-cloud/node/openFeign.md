### openFeign

OpenFeign 是一个**声明式远程调用客户端**；

区别于：restTemplate是编程式远程调用

![img](https://i-blog.csdnimg.cn/img_convert/2cc87e7115558a7c0cd36411c5ff2f88.png)

#### 基础使用

![img](https://i-blog.csdnimg.cn/img_convert/59a9881a4749027bf8f5a9abb7346741.png)

##### services中导依赖

```xml
<!--openfeign-->
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-openfeign</artifactId>
</dependency>
```

##### 启动类加注解

@EnableFeignClients(value = "com.atguigu.order.feign")

##### 编写FeignClient接口

远程调用方法直接将调用地方的controller方法粘贴过来即可

```java
@FeignClient(value = "service-product")
public interface ProductFeignClient {
    @GetMapping(value = "/productId/{id}")
    public Product getProductById(@PathVariable("id") Long productId);
}
```

![img](https://i-blog.csdnimg.cn/img_convert/1c81a2934db2f1bb305ce1d12db17341.png)

##### 远程调用外部API

![img](https://i-blog.csdnimg.cn/img_convert/74164109a3fc488abe8b7c0804b2caba.png)

feign接口

```java
@FeignClient(value = "weather-client", url = "http://aliv18.data.moji.com")
public interface WeatherFeignClient {
    @PostMapping("/whapi/json/alicityweather/condition")
    String getWeather(@RequestHeader("Authorization") String auth,
                      @RequestParam("token") String token,
                      @RequestParam("cityId") String cityId);
}
```

测试方法

```java
@SpringBootTest
public class WeatherTest {
    @Autowired
    WeatherFeignClient weatherFeignClient;
    @Test
    public void test() {
        String weather = weatherFeignClient.getWeather("自己的AppCode",
                                                       "50b53ff8dd7d9fa320d3d3ca32cf8ed1","2182");
        System.out.println("weather = " + weather);
    }
}
```

测试效果

![img](https://i-blog.csdnimg.cn/img_convert/51dd4343f83207e44889ed0493dd058a.png)

![img](https://i-blog.csdnimg.cn/img_convert/c6deadbe0856c9635d3b97d6b16a8994.png)

![img](https://i-blog.csdnimg.cn/img_convert/24a81b3ed2486978054c09df16dd29d8.png)

![img](https://i-blog.csdnimg.cn/img_convert/7c213a0c64e2f51a20ec1553695333f7.png)

客户端负载均衡：客户端在选择服务地址进行调用，例如service-order掉哟个service-product

服务端负载均衡：服务端进行负载均衡，客户端只要发请求即可，例如调用墨迹天气API



#### 进阶配置

##### 开启日志

![img](https://i-blog.csdnimg.cn/img_convert/3c4e3e73135eff4c9d1b136f1354833f.png)

application.yml中开启日志

说明： 这行配置是 **Spring Boot 的日志配置**，用于设置 `com.atguigu.order.feign` 这个包下的 **日志级别** 为 `DEBUG`。

```yaml
logging:
  level:
    com.atguigu.order.feign: debug
```

在OrderConfig中设置日志信息

说明：这是 Feign 提供的日志级别配置，它控制 Feign 请求和响应的详细日志，`Logger.Level.FULL` 代表 **打印所有请求和响应的详细信息**

- 请求方法（GET、POST等）
- 请求URL
- 请求头
- 请求体
- 响应状态码
- 响应头
- 响应体
- 请求的执行时间

```java
@Bean
Logger.Level feignLoggerLevel() {
    return Logger.Level.FULL;
}
```

##### 超时控制

![img](https://i-blog.csdnimg.cn/img_convert/41b0915ee4de2e79eaf4d13a8eb36aae.png)

在application.yml引入application-feign.yml

![img](https://i-blog.csdnimg.cn/img_convert/0ad9eef4d62dd653f4f4081eec91841d.png)

添加application-feign.yml

```yaml
spring:
  cloud:
    openfeign:
      client:
        config:
          default:
            logger-level: full
            connect-timeout: 1000
            read-timeout: 2000
          service-product:
            logger-level: full
            connect-timeout: 3000
            read-timeout: 5000
```

源码

![img](https://i-blog.csdnimg.cn/img_convert/9acec24be3d75fc9518358343b43958c.png)

在service-product中模拟超时，后续记得注销

```java
try {
    TimeUnit.SECONDS.sleep(100);
} catch (InterruptedException e) {
    e.printStackTrace();
}
```

![img](https://i-blog.csdnimg.cn/img_convert/f78057549153c2b0e19a31818db9da86.png)

效果

![img](https://i-blog.csdnimg.cn/img_convert/688baddebbccc71c04a03e4ac8c03e14.png)

##### 重试机制

![img](https://i-blog.csdnimg.cn/img_convert/6e682d54b4fe9605149d1817e4d42d20.png)

在service-order 的OrderConfig中加入重试机制

```java
@Bean
Retryer retryer() {
    return new Retryer.Default();
}
```

源码：默认重试5次，初始间隔100毫秒，后续每次乘1.5，最多间隔1秒

![img](https://i-blog.csdnimg.cn/img_convert/b7a31709eee7c932c5e738637510cc71.png)

##### 拦截器

![img](https://i-blog.csdnimg.cn/img_convert/4ac9959c1e475191604bf5bbe0051260.png)

###### 全局拦截器——拦截所有远程调用请求

响应拦截器用的不多，请求拦截器多

在service-order 的包下 com.atguigu.order.interceptor

```java
@Component
public class XTokenRequestIntercepter implements RequestInterceptor {
    @Override
    public void apply(RequestTemplate requestTemplate) {
        requestTemplate.header("X-Token", UUID.randomUUID().toString());
    }
}
```

改造service-product的ProductController

```java
@RestController
public class ProductController {
    @Autowired
    ProductService productService;
 
    @GetMapping(value = "/productId/{id}")
    public Product getProductById(@PathVariable("id") Long productId, HttpServletRequest httpServletRequest) {
        String XToken = httpServletRequest.getHeader("X-Token");
        System.out.println("XToken = " + XToken);
        System.out.println("正在远程调用service-product...");
        //        int i = 10 / 0;
        Product product = productService.getProductById(productId);
        return product;
    }
}
```

效果

![img](https://i-blog.csdnimg.cn/img_convert/ff7123f1d3ca8b82fd3830d251956b03.png)

###### 局部拦截器

![img](https://i-blog.csdnimg.cn/img_convert/c3053bd866bdaef91ed75a8f227210c7.png)

测试

实验一：拦截器不放容器+配置定制拦截器

![img](https://i-blog.csdnimg.cn/img_convert/b01e7e4b3b70f6832a9fbbaff68dc80c.png)

效果：有效

![img](https://i-blog.csdnimg.cn/img_convert/fcddbab72090f2812a46c43c854329d4.png)

实验二：拦截器不放容器+不定制拦截器

![img](https://i-blog.csdnimg.cn/img_convert/bc718371a803e3e21aeb6df284c11daf.png)

效果：失败

![img](https://i-blog.csdnimg.cn/img_convert/bf50066be46be079d9814a58d75039f0.png)

##### fallback - 兜底返回

![img](https://i-blog.csdnimg.cn/img_convert/14cb9a37bd256216ad61769c7872b3a1.png)

引入sentinel依赖

```xml
<!--sentinel-->
<dependency>
    <groupId>com.alibaba.cloud</groupId>
    <artifactId>spring-cloud-starter-alibaba-sentinel</artifactId>
</dependency>
```

开启熔断

在application-feign.yml加配置

```yaml
feign:
  sentinel:
    enabled: true
```

ProductFeignClient加上回调实现

```java
@FeignClient(value = "service-product", fallback = ProductFeignClientFallback.class)
public interface ProductFeignClient {
    @GetMapping(value = "/productId/{id}")
    public Product getProductById(@PathVariable("id") Long productId);
}
```

ProductFeignClientFallback

```java
@Component
public class ProductFeignClientFallback implements ProductFeignClient {
    @Override
    public Product getProductById(Long productId) {
        System.out.println("兜底回调....");
        Product product = new Product();
        product.setId(productId);
        product.setPrice(new BigDecimal("0"));
        product.setProductName("未知商品");
        product.setNum(0);
 
        return product;
    }
}
```

测试前先将重试机制关了，不然会一直重试，无法快速看到兜底结果。

![img](https://i-blog.csdnimg.cn/img_convert/6156dfc4eb06c1678d8705d74d1cfb65.png)

测试：模拟远程调用失败

在调用service-product的controller中加入一个错误。或者将service-order服务给停掉

![img](https://i-blog.csdnimg.cn/img_convert/9f44297fed6283b38ea8989bcc877eb3.png)

![img](https://i-blog.csdnimg.cn/img_convert/cf433e25e57f01ccb3c64d309a2ba26c.png)

![img](https://i-blog.csdnimg.cn/img_convert/36267b7b7fb130d4007b1ed86c94853e.png)

#### 小节

![img](https://i-blog.csdnimg.cn/img_convert/827835f37582e7c44783194e93a1023a.png)