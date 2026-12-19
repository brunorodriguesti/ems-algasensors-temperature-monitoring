package com.algaworks.algasensors.temperature.monitoring.api.controller;

import com.algaworks.algasensors.temperature.monitoring.api.model.SensorMonitoringOutPut;
import com.algaworks.algasensors.temperature.monitoring.domain.model.SensorId;
import com.algaworks.algasensors.temperature.monitoring.domain.model.SensorMonitoring;
import com.algaworks.algasensors.temperature.monitoring.domain.repository.SensorMonitoringRepository;
import io.hypersistence.tsid.TSID;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;

@RestController
@RequestMapping("/api/sensors/{sensorId}/monitoring")
@RequiredArgsConstructor
public class SensorMonitoringController {

    private final SensorMonitoringRepository sensorMonitoringRepository;

    @GetMapping
    public SensorMonitoringOutPut getDetail(@PathVariable  TSID sensorId){
        SensorMonitoring sensorMonitoring = findByIdOrDefault(sensorId);

        return SensorMonitoringOutPut.builder()
                .id(sensorMonitoring.getId().getValue())
                .enable(sensorMonitoring.getEnable())
                .lastTemperature(sensorMonitoring.getLastTemperature())
                .updateAt(sensorMonitoring.getUpdateAt())
                .build();

    }

    private SensorMonitoring findByIdOrDefault(TSID sensorId) {
        SensorMonitoring sensorMonitoring = sensorMonitoringRepository.findById(new SensorId(sensorId))
                .orElse(SensorMonitoring.builder()
                        .id(new SensorId(sensorId))
                        .enable(false)
                        .lastTemperature(null)
                        .updateAt(null)
                        .build());
        return sensorMonitoring;
    }

    @PutMapping("/enable")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void enable(@PathVariable TSID sensorId){
        SensorMonitoring sensorMonitoring = findByIdOrDefault(sensorId);
        if(sensorMonitoring.getEnable()){
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY);
        }
        sensorMonitoring.setEnable(true);
        sensorMonitoringRepository.saveAndFlush(sensorMonitoring);
    }

    @DeleteMapping("/enable")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @SneakyThrows
    public void disable(@PathVariable TSID sensorId){
        SensorMonitoring sensorMonitoring = findByIdOrDefault(sensorId);
        if(!sensorMonitoring.getEnable()){
            Thread.sleep(Duration.ofSeconds(10));
        }
        sensorMonitoring.setEnable(false);
        sensorMonitoringRepository.saveAndFlush(sensorMonitoring);
    }
}
