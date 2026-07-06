package com.xyf.common.error.spring;

import com.xyf.common.error.impl.ErrorService;
import com.xyf.common.error.impl.source.InMemoryConfigSource;
import com.xyf.common.error.spi.ConfigSource;
import com.xyf.common.error.spi.RequestContextProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ErrorSdkConfiguration {

    @Bean
    public ConfigSource configSource() {
        return new InMemoryConfigSource();
    }

    @Bean
    public RequestContextProvider requestContextProvider() {
        return () -> null;
    }

    @Bean
    public ErrorService errorService(ConfigSource configSource, RequestContextProvider requestContextProvider) {
        return ErrorService.builder()
                .configSource(configSource)
                .requestContextProvider(requestContextProvider)
                .build();
    }
}
