package com.example.api.service;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.api.dto.JobCache;
import com.example.api.dto.InferenceRequestMessage;
import com.example.api.dto.ResultResponse;
import com.example.api.entity.Result;
import com.example.api.repository.ResultRepository;

@Service
public class PredictionService {

    private final RedisService redisService;
    private final MinioService minioService;
    private final RabbitMQService rabbitMQService;
    private final ResultRepository resultRepository;

    public PredictionService(RedisService redisService, 
                             MinioService minioService,
                             RabbitMQService rabbitMQService,
                             ResultRepository resultRepository){
        this.redisService = redisService;
        this.minioService = minioService;
        this.rabbitMQService = rabbitMQService;
        this.resultRepository = resultRepository;
    }

    public String handleImageSubmission(MultipartFile image) {
        String jobId = UUID.randomUUID().toString();

        // update redis
        String key = jobId;
        JobCache value = new JobCache(
            jobId, "processing", null, null);
        redisService.set(key, value);

        System.out.println("job registered on redis");

        // upload to MinIO
        String imagePath = minioService.upload(image, jobId);
        System.out.println("minio upload successful");

        // publish to RabbitMQ
        rabbitMQService.publish(new InferenceRequestMessage(jobId, imagePath));
        System.out.println("rabbitmq publish successful");

        return jobId;
    }

    public ResultResponse getResult(String jobId){
        JobCache cachedResult = redisService.get(jobId);
        ResultResponse resultResponse = null;
        if (cachedResult == null){
            // check database
            Optional<Result> result = resultRepository.findById(jobId);
            if (result.isPresent()){
                Result resultRow = result.get();
                resultResponse = new ResultResponse(
                    resultRow.getJobId(),
                    "processed",
                    resultRow.getPrediction(),
                    resultRow.getConfidence()
                );
            }
            else{
                resultResponse = null;
            }                                        
        }
        else if(cachedResult.getJobStatus().equals("processing")){
            resultResponse = new ResultResponse(
                cachedResult.getJobId(), 
                cachedResult.getJobStatus(), 
                null, null
            );
        }
        else if(cachedResult.getJobStatus().equals("processed")){
            resultResponse = new ResultResponse(
                cachedResult.getJobId(), 
                cachedResult.getJobStatus(),
                cachedResult.getPrediction(), 
                cachedResult.getConfidence()
            );
        }
        return resultResponse;
    }
}