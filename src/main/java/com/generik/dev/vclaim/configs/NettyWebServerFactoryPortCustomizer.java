package com.generik.dev.vclaim.configs;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.embedded.netty.NettyReactiveWebServerFactory;
import org.springframework.boot.web.embedded.netty.NettyServerCustomizer;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

import reactor.netty.http.server.HttpServer;

//import reactor.netty.http.server.HttpServer;

//import lombok.Value;

@Component
@PropertySource("classpath:db.properties")
public class NettyWebServerFactoryPortCustomizer 
  implements WebServerFactoryCustomizer<NettyReactiveWebServerFactory> {

    @Value("${server_port}")
    private int port;	
    
    @Override
    public void customize(NettyReactiveWebServerFactory serverFactory) {
    	serverFactory.addServerCustomizers(new PortCustomizer(port));
    	//        serverFactory.setPort(3001);
    }
    
    private static class PortCustomizer implements NettyServerCustomizer {
        private final int port;

        private PortCustomizer(int port) {
            this.port = port;
        }
        
        @Override
        public HttpServer apply(HttpServer httpServer) {
            return httpServer.port(port);
        }
    }    
}
