package com.co.bancolombia.config;

import com.co.bancolombia.model.solicitud.gateways.SolicitudRepository;
import com.co.bancolombia.r2dbc.SolicitudEntityRepository;
import com.co.bancolombia.usecase.solicitud.SolicitudUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;

@Configuration
@ComponentScan(basePackages = "com.co.bancolombia.usecase",
        includeFilters = {
                @ComponentScan.Filter(type = FilterType.REGEX, pattern = "^.+UseCase$")
        },
        useDefaultFilters = false)
public class UseCasesConfig {
        @Bean
        public SolicitudUseCase solicitudUseCase(SolicitudRepository solicitudRepository){
                return new SolicitudUseCase(solicitudRepository);
        }
}
