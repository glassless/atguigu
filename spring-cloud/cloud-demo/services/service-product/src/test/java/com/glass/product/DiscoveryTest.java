package com.glass.product;

import com.alibaba.cloud.nacos.discovery.NacosServiceDiscovery;
import com.alibaba.nacos.api.exception.NacosException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;

@SpringBootTest
public class DiscoveryTest {

    @Autowired
    private DiscoveryClient discoveryClient;

    @Autowired
    private NacosServiceDiscovery nacosServiceDiscovery;

    @Test
    public void nacosServiceDiscoveryTest() throws NacosException {
        for (String service : nacosServiceDiscovery.getServices()) {
            System.out.println("service=" + service);
            for (ServiceInstance instance : nacosServiceDiscovery.getInstances(service)) {
                System.out.println("instance=" + instance.getServiceId() + " " + instance.getHost() + " " + instance.getPort());
            }
        }
    }

    @Test
    public void discoveryClientTest(){

        for (String service : discoveryClient.getServices()) {
            System.out.println("service: " + service);
            // 获取ip和port
            for (ServiceInstance instance : discoveryClient.getInstances(service)) {
                System.out.println("instance: " + instance.getServiceId() + " " + instance.getHost() + " " + instance.getPort());
            }
        }

    }
}
