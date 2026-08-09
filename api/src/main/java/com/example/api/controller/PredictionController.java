package com.example.api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.api.dto.ImageResponse;
import com.example.api.dto.ResultResponse;
import com.example.api.service.PredictionService;

@RestController
public class PredictionController {

    private final PredictionService predictionService;

    public PredictionController(PredictionService predictionService) {
        this.predictionService = predictionService;
    }

    @PostMapping("/images")
    public ResponseEntity<ImageResponse> postImage(@RequestParam MultipartFile image){
        String jobId = predictionService.handleImageSubmission(image);

        return ResponseEntity
                .status(200)
                .body(new ImageResponse("success", jobId));
    }

    @GetMapping("/results/{jobId}")
    public ResponseEntity<ResultResponse> getResult(@PathVariable String jobId){
        ResultResponse result = predictionService.getResult(jobId);
        return ResponseEntity
                .status(200)
                .body(result);
    }
}
