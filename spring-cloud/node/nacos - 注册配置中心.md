### nacos - 注册/配置中心

#### 基础入门

官网：[Nacos 快速开始 | Nacos 官网](https://nacos.io/zh-cn/docs/v2/quickstart/quick-start.html)

nacos安装与配置参考官网，此处不做多余赘述，此教程使用nacos 3.0.2 版本**standalone**模式。

#### 注册中心

##### 服务注册

作用：将微服务注册到nacos中进行统一管理

![注册中心-服务注册](D:\study\node\SpringCloud\img\注册中心-服务注册.png)

service-order, service-product都加依赖

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

###### service-order模块

application.properties

```properties
server.port=8000
spring.application.name=service-order
spring.cloud.nacos.server-addr=127.0.0.1:8848
```

启动类

```java
@SpringBootApplication
@EnableDiscoveryClient  // 加不加其实没有区别，只不过早期 Spring Cloud 版本需要手动加该注解以启用服务注册发现
public class OrderMainApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderMainApplication.class, args);
    }
}
```

###### service-product模块

application.properties

```properties
server.port=9000
spring.application.name=service-product
spring.cloud.nacos.server-addr=127.0.0.1:8848
```

启动类

```java
@SpringBootApplication
@EnableDiscoveryClient  // 加不加其实没有区别，只不过早期 Spring Cloud 版本需要手动加该注解以启用服务注册发现
public class ProductMainApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProductMainApplication.class, args);
    }
}
```

###### 查看效果

访问：http://192.168.64.132:8080/index.html#/serviceManagement?dataId=&group=&appName=&namespace=&namespaceShowName=&serviceNameParam=&groupNameParam= 可以看到服务已经注册上来；

<img src="D:\study\node\SpringCloud\img\服务列表.png" alt="服务列表"  />

###### 启动集群

例如：service-order启动两个，service-product启动3个

order端口:8000/8001

product端口：9000/9001/9002

![img](https://i-blog.csdnimg.cn/img_convert/f937cff150007b760b6856714e975352.png)

![img](https://i-blog.csdnimg.cn/img_convert/e834a478cff511fb825b08dd3dd40f63.png)

##### 服务发现

服务发现的作用是：服务间的远程调用通过nacos发现对方的服务，然后进行调用，后续不用手动调，这里只要加上注解，两个API作为了解。

启动类加注解

@EnableDiscoveryClient

```java
@EnableDiscoveryClient
@SpringBootApplication
public class ProductMainApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProductMainApplication.class, args);
    }
}
```

测试类

测试类的包和启动类的包保持一致

```java
@SpringBootTest
public class ProductApplicationTest {
    @Autowired
    DiscoveryClient discoveryClient;
    @Autowired
    NacosDiscoveryClient nacosDiscoveryClient;//二者效果一样，这个依赖nacos
 
    @Test
    public void discoveryClientTest(){
        List<String> services = discoveryClient.getServices();
        for (String service : services) {
            System.out.println("service = " + service);
            List<ServiceInstance> instances = discoveryClient.getInstances(service);
            for (ServiceInstance instance : instances) {
                System.out.println("instance.getHost() = " + instance.getHost());
                System.out.println("instance.getPort() = " + instance.getPort());
            }
        }
    }
 
    @Test
    public void nacosDiscoveryClientTest(){
        List<String> services = nacosDiscoveryClient.getServices();
        for (String service : services) {
            System.out.println("service = " + service);
            List<ServiceInstance> instances = nacosDiscoveryClient.getInstances(service);
            for (ServiceInstance instance : instances) {
                System.out.println("instance.getHost() = " + instance.getHost());
                System.out.println("instance.getPort() = " + instance.getPort());
            }
        }
    }
}
```

##### 远程调用

![img](https://i-blog.csdnimg.cn/img_convert/7d6f8c28b28ba69f49a4f1b6b9a334de.png)

![img](https://i-blog.csdnimg.cn/img_convert/05ba7c80ae4db8bae05cc6796d7fa6a6.png)

###### 新建model模块

和services模块平级，实体类的统一管理

![img](https://i-blog.csdnimg.cn/img_convert/0db3b8cfe6dc3d9b9cee7eca398a76fa.png)

导入依赖

```xml
<dependencies>
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <scope>annotationProcessor</scope>
    </dependency>
</dependencies>
```

实体类

com.atguigu.bean

```java
@Data
public class Order {
    private Long id;
    private BigDecimal totalAmount;
    private Long userId;
    private String nickName;
    private String address;
    private List<Product> productList;
}
```

```java
@Data
public class Product {
    private Long id;
    private BigDecimal price;
    private String productName;
    private int num;
}
```

在services的pom文件中导入model，就可以用了

```xml
<dependency>
    <groupId>com.atguigu</groupId>
    <artifactId>model</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

###### 回到service业务类

###### service-product

controller

```java
@RestController
public class ProductController {
    @Autowired
    ProductService productService;
 
    @GetMapping(value = "/productId/{id}")
    public Product getProductById(@PathVariable("id") Long productId) {
        Product product = productService.getProductById(productId);
        return product;
    }
}
```

service

```java
public interface ProductService {
    Product getProductById(Long productId);
}
```

```java
@Service
public class ProductServiceImpl implements ProductService {
    @Override
    public Product getProductById(Long productId) {
        Product product = new Product();
        product.setId(productId);
        product.setPrice(new BigDecimal("99"));
        product.setProductName("苹果-" + productId);
        product.setNum(11);
        return product;
    }
}
```

测试：http://localhost:9000/product/2

![img](https://i-blog.csdnimg.cn/img_convert/9bdf06fb980f2e31fad2ba3634ca3d1b.png)

###### service-order

controller

```java
@RestController
public class OrderController {
    @Autowired
    OrderService orderService;
 
    @GetMapping(value = "/create")
    public Order createOrder(@RequestParam("userId") Long userId, @RequestParam("productId") Long productId) {
        Order order = orderService.createOrder(userId, productId);
        return order;
    }
}
```

service

```java
public interface OrderService {
    Order createOrder(Long userId, Long productId);
}
```

此处需要对service-product服务进行远程调用，稍后处理，先测试

```java
@Service
public class OrderServiceImpl implements OrderService {
    @Override
    public Order createOrder(Long userId, Long productId) {
        Order order = new Order();
        order.setId(1L);
        //TODO 总金额
        order.setTotalAmount(new BigDecimal("0"));
        order.setUserId(userId);
        order.setNickName("张三");
        order.setAddress("火星");
        //TODO 远程查询商品列表
        order.setProductList(null);
        return order;
    }
}
```

可以自动生成getter/setter方法的IDEA插件

![img](https://i-blog.csdnimg.cn/img_convert/4608f3622a59f5cf91ada6c6cd37175e.png)

![img](https://i-blog.csdnimg.cn/img_convert/fbc14a58e7279331f057a4678750b4f5.png)

测试：http://localhost:8000/create?userId=2&productId=23

###### 完善业务类中远程调用

###### service-order

config

将RestTemplate加入到spring容器

```java
@Configuration
public class OrderConfig {
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
```

service

```java
@Service
@Slf4j
public class OrderServiceImpl implements OrderService {
    @Autowired
    DiscoveryClient discoveryClient;
    @Autowired
    RestTemplate restTemplate;
    @Override
    public Order createOrder(Long userId, Long productId) {
        Product product = getProductFromRemote(productId);
        
        Order order = new Order();
        order.setId(1L);
        // 总金额=价格*数量
        BigDecimal price = product.getPrice();//价格
        int num = product.getNum();//数量
        order.setTotalAmount(price.multiply(new BigDecimal(num)));//总价
        order.setUserId(userId);
        order.setNickName("张三");
        order.setAddress("火星");
        // 远程查询商品列表
        order.setProductList(Arrays.asList(product));
        return order;
    }
 
    //远程调用获取商品信息
    public Product getProductFromRemote(Long productId) {
        //1、获取到商品服务所在的所有机器IP+port
        List<ServiceInstance> instances = discoveryClient.getInstances("service-product");
        ServiceInstance instance = instances.get(0);
        //远程URL
        String url = "http://" + instance.getHost() + ":" + instance.getPort() + "/productId/" + productId;
        log.info("远程请求：{}", url);
        //2、给远程发送请求
        Product product = restTemplate.getForObject(url, Product.class);
        return product;
    }
}
```

测试：http://localhost:8000/create?userId=2&productId=23

![img](https://i-blog.csdnimg.cn/img_convert/8aceda86a161f1bc807d24588e16cb65.png)

![img](https://i-blog.csdnimg.cn/img_convert/18203cfdc61a137514db08c6dd1df407.png)

##### 负载均衡

###### 1.使用loadBalancerClient

![img](https://i-blog.csdnimg.cn/img_convert/68e7a2082175c00eade314ff10ea8afe.png)

在services模块加入依赖

```xml
<!--负载均衡-->
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-loadbalancer</artifactId>
</dependency>
```

测试

前提：只能负载均衡注册到nacos的服务

```java
@SpringBootTest
public class OrderApplicationTest {
    @Autowired
    LoadBalancerClient loadBalancerClient;
 
    @Test
    public void test() {
        ServiceInstance choose = loadBalancerClient.choose("service-product");
        System.out.println("choose.getHost()+choose.getPort() = " + choose.getHost() + ":" + choose.getPort());
        choose = loadBalancerClient.choose("service-product");
        System.out.println("choose.getHost()+choose.getPort() = " + choose.getHost() + ":" + choose.getPort());
        choose = loadBalancerClient.choose("service-product");
        System.out.println("choose.getHost()+choose.getPort() = " + choose.getHost() + ":" + choose.getPort());
        choose = loadBalancerClient.choose("service-product");
        System.out.println("choose.getHost()+choose.getPort() = " + choose.getHost() + ":" + choose.getPort());
        choose = loadBalancerClient.choose("service-product");
        System.out.println("choose.getHost()+choose.getPort() = " + choose.getHost() + ":" + choose.getPort());
    }
}
```

效果

![img](https://i-blog.csdnimg.cn/img_convert/f0191e544a9ca6ce8c979c559ccc6e9e.png)

改造service-order 的OrderServiceImpl的远程调用product服务的方法

```java
@Service
@Slf4j
public class OrderServiceImpl implements OrderService {
    @Autowired
    DiscoveryClient discoveryClient;
    @Autowired
    RestTemplate restTemplate;
    @Autowired
    LoadBalancerClient loadBalancerClient;
    @Override
    public Order createOrder(Long userId, Long productId) {
        //        Product product = this.getProductFromRemote(productId);
        Product product = this.getProductFromRemoteWithLoadBalance(productId);
        Order order = new Order();
        order.setId(1L);
        // 总金额=价格*数量
        BigDecimal price = product.getPrice();//价格
        int num = product.getNum();//数量
        order.setTotalAmount(price.multiply(new BigDecimal(num)));//总价
        order.setUserId(userId);
        order.setNickName("张三");
        order.setAddress("火星");
        // 远程查询商品列表
        order.setProductList(Arrays.asList(product));
        return order;
    }
 
    //阶段二：加入负载均衡
    public Product getProductFromRemoteWithLoadBalance(Long productId) {
        //1、获取到商品服务所在的所有机器IP+port
        ServiceInstance choose = loadBalancerClient.choose("service-product");
        //远程URL
        String url = "http://" + choose.getHost() + ":" + choose.getPort() + "/productId/" + productId;
        log.info("远程请求：{}", url);
        //2、给远程发送请求
        Product product = restTemplate.getForObject(url, Product.class);
        return product;
    }
 
    //远程调用获取商品信息
    public Product getProductFromRemote(Long productId) {
        //1、获取到商品服务所在的所有机器IP+port
        List<ServiceInstance> instances = discoveryClient.getInstances("service-product");
        ServiceInstance instance = instances.get(0);
        //远程URL
        String url = "http://" + instance.getHost() + ":" + instance.getPort() + "/productId/" + productId;
        log.info("远程请求：{}", url);
        //2、给远程发送请求
        Product product = restTemplate.getForObject(url, Product.class);
        return product;
    }
}
```

效果

![img](https://i-blog.csdnimg.cn/img_convert/aca4cf09c84de10a62879c07d7dadd82.png)

###### 2.使用@LoadBalanced注解

config

```java
@Configuration
public class OrderConfig {
    @LoadBalanced //基于注解式的负载均衡
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
```

ProductController

```java
@RestController
public class ProductController {
    @Autowired
    ProductService productService;
 
    @GetMapping(value = "/productId/{id}")
    public Product getProductById(@PathVariable("id") Long productId) {
        System.out.println("正在远程调用service-product...");
        Product product = productService.getProductById(productId);
        return product;
    }
}
```

OrderServiceImpl

```java
@Service
@Slf4j
public class OrderServiceImpl implements OrderService {
    @Autowired
    DiscoveryClient discoveryClient;
    @Autowired
    RestTemplate restTemplate;
    @Autowired
    LoadBalancerClient loadBalancerClient;
    @Override
    public Order createOrder(Long userId, Long productId) {
        //        Product product = this.getProductFromRemote(productId);
        //        Product product = this.getProductFromRemoteWithLoadBalance(productId);
        Product product = this.getProductFromRemoteWithLoadBalanceAnnotation(productId);
        Order order = new Order();
        order.setId(1L);
        // 总金额=价格*数量
        BigDecimal price = product.getPrice();//价格
        int num = product.getNum();//数量
        order.setTotalAmount(price.multiply(new BigDecimal(num)));//总价
        order.setUserId(userId);
        order.setNickName("张三");
        order.setAddress("火星");
        // 远程查询商品列表
        order.setProductList(Arrays.asList(product));
        return order;
    }
 
    //阶段三：于注解的负载均衡
    public Product getProductFromRemoteWithLoadBalanceAnnotation(Long productId) {
        //给远程发送请求；；service-product会被动态替换
        String url = "http://service-product/productId/" + productId;
        Product product = restTemplate.getForObject(url, Product.class);
        return product;
    }
 
    //阶段二：加入负载均衡
    public Product getProductFromRemoteWithLoadBalance(Long productId) {
        //1、获取到商品服务所在的所有机器IP+port
        ServiceInstance choose = loadBalancerClient.choose("service-product");
        //远程URL
        String url = "http://" + choose.getHost() + ":" + choose.getPort() + "/productId/" + productId;
        log.info("远程请求：{}", url);
        //2、给远程发送请求
        Product product = restTemplate.getForObject(url, Product.class);
        return product;
    }
 
    //远程调用获取商品信息
    public Product getProductFromRemote(Long productId) {
        //1、获取到商品服务所在的所有机器IP+port
        List<ServiceInstance> instances = discoveryClient.getInstances("service-product");
        ServiceInstance instance = instances.get(0);
        //远程URL
        String url = "http://" + instance.getHost() + ":" + instance.getPort() + "/productId/" + productId;
        log.info("远程请求：{}", url);
        //2、给远程发送请求
        Product product = restTemplate.getForObject(url, Product.class);
        return product;
    }
}
```

效果：http://localhost:8000/create?userId=2&productId=23

分别在各个service-product打印

![img](https://i-blog.csdnimg.cn/img_convert/d5b205fc5262a50d7e0d50693c5f10bb.png)

**思考：注册中心宕机，远程调用还能成功吗？**

![img](https://i-blog.csdnimg.cn/img_convert/0a430f62a5826d7272bb7b79ec198dd3.png)

可以进行实验

实验一：五个服务启动，在nacos中有注册，但是没有执行http://localhost:8000/create?userId=2&productId=23测试，也就是没有经过远程调用，然后将nacos关闭，再调用请求测试

结论：不能调用，因为远程调用由于nacos宕机找不到地址

实验一：五个服务启动，在nacos中有注册，但是执行http://localhost:8000/create?userId=2&productId=23测试，已经经过远程调用，然后将nacos关闭，再调用请求测试

结论：可以调用，因为缓存中有地址。但如果对方服务宕机则也调不通。

原理

第一次远程调用要经过两个步骤：1.拿到nacos服务地址列表 2.给对方服务的某个地址发送请求。

第二次及后续：就会将步骤1省略，已经将地址列表放到缓存中了，即使nacos宕机也能远程调用，并且能负载均衡。

##### 小结

1. 使用 RestTemplate 可以获取到远程数据
2. 必须精确指定地址和端口
3. 如果远程宕机将不可用

期望：可以负载均衡调用，不用担心远程宕机

#### 配置中心

![img](https://i-blog.csdnimg.cn/img_convert/2a646c3477b3b7e8629dbc61155fc921.png)

![img](https://i-blog.csdnimg.cn/img_convert/755631757c8756eb84555910fab0c88a.png)

##### 整合配置

###### services导入依赖

```xml
<!--配置中心-->
<dependency>
    <groupId>com.alibaba.cloud</groupId>
    <artifactId>spring-cloud-starter-alibaba-nacos-config</artifactId>
</dependency>
```

###### service-order的配置文件application.properties

导入了配置中心的依赖但是没设置（用到）配置中心就会报错，解决办法，关闭自动检查

![img](https://i-blog.csdnimg.cn/img_convert/11c3334ae48e2dc82531da6d71f808f2.png)

```properties
server.port=8000
spring.application.name=service-order
spring.cloud.nacos.server-addr=127.0.0.1:8848
spring.config.import=nacos:service-order.properties
#暂未用到配置中心功能，需要关闭配置检查
spring.cloud.nacos.config.import-check.enabled=false
```

service-product

```properties
spring.application.name=service-product
spring.cloud.nacos.server-addr=127.0.0.1:8848
#暂未用到配置中心功能，需要关闭配置检查
spring.cloud.nacos.config.import-check.enabled=false
```

在nacos服务端进行配置

![img](https://i-blog.csdnimg.cn/img_convert/9554fd63aec3346ea6b4cd070848a62c.png)

![img](https://i-blog.csdnimg.cn/img_convert/1227d54a61c9d40bcd21631231395339.png)

代码测试

order: controller

```java
@RestController
public class OrderController {
    @Autowired
    OrderService orderService;
    @Value("${order.timeout}")
    String orderTimeout;
    @Value("${order.auto-confirm}")
    String orderAutoConfirm;
 
    @GetMapping("/config")
    public String getConfig() {
        return "OrderTimeout+OrderAutoConfirm = " + orderTimeout+" : " + orderAutoConfirm;
    }
    @GetMapping(value = "/create")
    public Order createOrder(@RequestParam("userId") Long userId, @RequestParam("productId") Long productId) {
        Order order = orderService.createOrder(userId, productId);
        return order;
    }
}
```

##### 自动刷新

###### 1. @Value(“${xx}”) 获取配置 + @RefreshScope 实现自动刷新

![img](https://i-blog.csdnimg.cn/img_convert/e91b1f3ab3a8d80e1456d16568324e4e.png)

但是会产生一个问题：nacos配置中修改后，不重启服务，发请求不能自动更新修改后的数据

![img](https://i-blog.csdnimg.cn/img_convert/1f42554b781b7b292fc622a1a8095cdc.png)

实时更新配置显示的办法：在@RestController上加@RefreshScope即可

###### 2. @ConfigurationProperties 无感自动刷新

加com.atguigu.order.properties.OrderProperties

```java
@Component
@ConfigurationProperties(value = "order")//配置批量绑定在nacos下，可以无需@RefreshScope就能实现自动刷新
@Data
public class OrderProperties {
    String timeout;
    String autoConfirm;
}
```

service-order: controller

```java
//@RefreshScope
@RestController
public class OrderController {
    @Autowired
    OrderService orderService;
    //    @Value("${order.timeout}")
    //    String orderTimeout;
    //    @Value("${order.auto-confirm}")
    //    String orderAutoConfirm;
 
    @Autowired
    OrderProperties orderProperties;
 
    @GetMapping("/config")
    public String getConfig() {
        return "OrderTimeout+OrderAutoConfirm = " + orderProperties.getTimeout() + " : " + orderProperties.getAutoConfirm();
    }
    @GetMapping(value = "/create")
    public Order createOrder(@RequestParam("userId") Long userId, @RequestParam("productId") Long productId) {
        Order order = orderService.createOrder(userId, productId);
        return order;
    }
}
```

###### 3.NacosConfigManager 监听配置变化

在启动类中添加ApplicationRunner实例，是一个一次性任务，项目启动其他他就会执行

```java
@SpringBootApplication
public class OrderMainApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderMainApplication.class, args);
    }
 
    //1、项目启动就监听配置文件变化
    //2、发生变化后拿到变化值
    //3、发送邮件
    @Bean
    ApplicationRunner applicationRunner(NacosConfigManager nacosConfigManager) {
//        return new ApplicationRunner() {
//            @Override
//            public void run(ApplicationArguments args) throws Exception {
//
//            }
//        }
        return args -> {
            //这个监听的服务和application.yml中naocs的配置中心有关
            ConfigService configService = nacosConfigManager.getConfigService();
            configService.addListener("service-order.properties", "DEFAULT_GROUP", new Listener() {
                @Override
                public Executor getExecutor() {
                    return Executors.newFixedThreadPool(4);
                }
                @Override
                public void receiveConfigInfo(String s) {
                    System.out.println("变化的配置信息：" + s);
                    System.out.println("邮件通知....");
                }
            });
            System.out.println("=========");
        };
    }
}
```

测试效果

![img](https://i-blog.csdnimg.cn/img_convert/9333b119b16fc491e592a443bc7b8ec3.png)

**思考： Nacos中的数据集 和 application.properties 有相同的 配置项，哪个生效？**

![img](https://i-blog.csdnimg.cn/img_convert/7277f5c0c4760ffa9b50067608127cc3.png)

以配置中心为准，不然要配置中心干什么

测试：

![img](https://i-blog.csdnimg.cn/img_convert/d9c29f08d2f51281246f47da47584d95.png)

![img](https://i-blog.csdnimg.cn/img_convert/d3bfa9477333bcac1af6ca94fd9f8147.png)

![img](https://i-blog.csdnimg.cn/img_convert/6f0446f09324e12a62cd30a4e3472605.png)

![img](https://i-blog.csdnimg.cn/img_convert/a077c7185f23809997a88b3e1f56552c.png)

##### 数据隔离

作用：配置中心基于项目激活哪个环境标识，动态指定名称空间，动态加载指定文件和配置

![img](https://i-blog.csdnimg.cn/img_convert/72534caaacb9fb8ac84b1ea4e7fe1823.png)

![img](https://i-blog.csdnimg.cn/img_convert/ff90c83afc30c1892a03f32203573d6c.png)

创建几个namespace和Group等方便测试

![img](https://i-blog.csdnimg.cn/img_convert/ed306c999d860b4d93d813a50bae9109.png)

###### 设置application.yml

按需加载，设置application.yml配置文件，将application.properties注释掉

```yaml
server:
  port: 8000
spring:
  profiles:
    active: prod
  application:
    name: service-order
  cloud:
    nacos:
      server-addr: 127.0.0.1:8848
      config:
        import-check:
          enabled: false
        namespace: ${spring.profiles.active:public}
 
---
spring:
  config:
    import:
      - nacos:common.properties?group=order
      - nacos:database.properties?group=order
    activate:
      on-profile: dev
 
---
spring:
  config:
    import:
      - nacos:common.properties?group=order
      - nacos:database.properties?group=order
      - nacos:haha.properties?group=order
    activate:
      on-profile: test
 
---
spring:
  config:
    import:
      - nacos:common.properties?group=order
      - nacos:database.properties?group=order
      - nacos:hehe.properties?group=order
    activate:
      on-profile: prod
```

###### 代码层面

OrderProperties

```java
@Component
@ConfigurationProperties(value = "order")//配置批量绑定在nacos下，可以无需@RefreshScope就能实现自动刷新
@Data
public class OrderProperties {
    String timeout;
    String autoConfirm;
    String dbUrl;
}
```

OrderController

```java
//@RefreshScope
@RestController
public class OrderController {
    @Autowired
    OrderService orderService;
//    @Value("${order.timeout}")
//    String orderTimeout;
//    @Value("${order.auto-confirm}")
//    String orderAutoConfirm;
 
    @Autowired
    OrderProperties orderProperties;
 
    @GetMapping("/config")
    public String getConfig() {
        return orderProperties.getTimeout() + " : " + orderProperties.getAutoConfirm() + " : " + orderProperties.getDbUrl();
    }
    @GetMapping(value = "/create")
    public Order createOrder(@RequestParam("userId") Long userId, @RequestParam("productId") Long productId) {
        Order order = orderService.createOrder(userId, productId);
        return order;
    }
}
```

###### 测试效果

![img](https://i-blog.csdnimg.cn/img_convert/50024c79670fc11256331637fc2dedea.png)

![img](https://i-blog.csdnimg.cn/img_convert/977a9f340da86e717570f7134dbf8b90.png)

![img](https://i-blog.csdnimg.cn/img_convert/4dd3310bc68a9cc12fcca379bcbc549c.png)

![img](https://i-blog.csdnimg.cn/img_convert/f884b4d0f28f2854056645de16ae6aa2.png)

![img](https://i-blog.csdnimg.cn/img_convert/4e2fab4bdc77c6cc8847a27b19030238.png)

![img](https://i-blog.csdnimg.cn/img_convert/d1e9f8e2c921154eee0b4e559c8259c2.png)

#### 小节

![img](https://i-blog.csdnimg.cn/img_convert/14120351d7536b4021211379461721ef.png)