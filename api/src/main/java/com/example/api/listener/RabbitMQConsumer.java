package com.example.api.listener;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import com.example.api.dto.InferenceResponseMessage;
import com.example.api.dto.JobCache;
import com.example.api.entity.Result;
import com.example.api.repository.ResultRepository;
import com.example.api.service.MinioService;
import com.example.api.service.RedisService;

@Service
public class RabbitMQConsumer {

    private final RedisService redisService;
    private final MinioService minioService;
    private final ResultRepository resultRepository;

    public RabbitMQConsumer(RedisService redisService,
                            MinioService minioService,
                            ResultRepository resultRepository) {
        this.redisService = redisService;
        this.minioService = minioService;
        this.resultRepository = resultRepository;
    }

    @RabbitListener(queues = "${rabbitmq.queue.api}")
    public void consume(InferenceResponseMessage responseMessage) {

        String jobId = responseMessage.getJobId();
        String prediction = responseMessage.getPrediction();
        Double confidence = responseMessage.getConfidence();
        System.out.println("here's the prediction: "+prediction);

        // update redis
        String key = jobId;
        JobCache value = new JobCache(
            jobId, "processed", prediction, confidence);
        redisService.set(key, value);
        System.out.println("result updated on redis");

        // update mysql
        Result result = new Result(jobId, prediction, confidence);
        resultRepository.save(result);
        System.out.println("mysql update successful");

        // update minio
        if (confidence > 0.7){
            String imageName = jobId;
            minioService.delete(imageName);
            System.out.println("minio deletion successful");
        }
        
        System.out.println("Result processed successfully for " + responseMessage.getJobId());

        // send ack
        // spring automatically sends ack, and requeues the message if exception occurs
    }
}
