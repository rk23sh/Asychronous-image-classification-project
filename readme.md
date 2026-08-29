# Asynchronous Image Classification Backend

An asynchronous image-classification backend that accepts images as input, runs a Convolutional Neural Network (CNN) on them, and generates the classification results. The system separates image submission from result retrieval, allowing users to submit images independently without waiting for previous requests to complete.

### Architecture
<!--<img width="1000" height="auto" alt="image" src="https://github.com/user-attachments/assets/8c2f64be-940e-4f3a-8c8c-75686fb4673f" />-->
<img width="1000" height="auto" alt="image" src="https://github.com/user-attachments/assets/1fa746a8-efb6-426e-8b55-09ad5a4190ec" />


The Spring Boot orchestrator handles image submission and result polling, while the Python inference service processes classification jobs asynchronously. RabbitMQ decouples the two services, while Redis, MinIO, and MySQL handle job state, image storage, and persistent results, respectively.

### Technologies
- Java, Spring Boot, and Spring Data JPA
- Python
- RabbitMQ
- Redis
- MySQL
- MinIO
- MLflow
- Locust

### Request Flow
##### Image submission
```text
   POST /images
        │
        ▼
 Generate job ID
        │
        ▼
Store job state in Redis
        │
        ▼
 Store image in MinIO
        │
        ▼
Publish inference request
     to RabbitMQ
        │
        ▼
 Return job ID to client
```
##### Result Polling

```text
GET /results/{jobId}
        │
        ▼
   Check Redis
        │
        ▼
Result available?
        │
   ┌─────────┐
  Yes        No
   │         │
   ▼         ▼
Return    Check MySQL
result       │
             ▼
       Result available?
             │
          ┌─────┐
         Yes    No
          │     │
          ▼     ▼
       Return  Return
       result  result
               not available
```

### Data Storage Responsibilities
| Component | Responsibility                   |
| --------- | -------------------------------- |
| MinIO     | Uploaded image objects           |
| Redis     | Job state and result caching     |
| RabbitMQ  | Message Queue                    |
| MySQL     | Persistent prediction results    |
| MLflow    | Model performance tracking       |

### Load Testing
Test conditions:
- **Ramp-up:** 5 users/second
- **Run time:** 2 minutes, excluding ramp-up
- **Machine:** Apple M4 Silicon, 10 CPU cores, 16 GB RAM

##### `/images` Endpoint

| Concurrent Users | RPS | p95 (ms) | p99 (ms) | Failure Rate (%) |
|---:|---:|---:|---:|---:|
| 10 | 5 | 26 | 29 | 0 |
| 20 | 10 | 24 | 28 | 0 |
| 40 | 20 | 16 | 24 | 0 |
| 60 | 30 | 14 | 23 | 0 |
| 80 | 35 | 14 | 36 | 0 |
| 100 | 32 | 15 | 35 | 0 |
| 120 | 33 | 16 | 30 | 0 |
| 150 | 31 | 19 | 33 | 0 |
| 200 | 32 | 18 | 27 | 0 |
| 300 | 31 | 21 | 28 | 0 |
| 500 | 30 | 83 | 120 | 0 |
| 1000 | 30 | 110 | 140 | 0 |

##### `/results` Endpoint

| Concurrent Users | RPS | p95 (ms) | p99 (ms) | Failure Rate (%) |
|---:|---:|---:|---:|---:|
| 10 | 10 | 4 | 5 | 0 |
| 20 | 20 | 3 | 4 | 0 |
| 40 | 39 | 1 | 3 | 0 |
| 60 | 59 | 1 | 3 | 0 |
| 80 | 88 | 1 | 3 | 0 |
| 100 | 133 | 1 | 3 | 0 |
| 120 | 177 | 2 | 4 | 0 |
| 150 | 235 | 2 | 5 | 0 |
| 200 | 332 | 2 | 5 | 0 |
| 300 | 533 | 4 | 7 | 0 |
| 500 | 923 | 10 | 20 | 0 |
| 1000 | 1873 | 75 | 140 | 0 |

##### Java Spring Boot Orchestrator — Resource Utilization

| Concurrent Users | CPU Usage (%) | RAM Usage (MB) |
| ---------------: | ------------: | -------------: |
|               10 |           7.5 |            294 |
|               20 |            10 |            315 |
|               40 |          15.8 |            335 |
|               60 |            21 |            370 |
|               80 |            25 |            371 |
|              100 |            26 |            371 |
|              120 |            26 |            373 |
|              150 |            28 |            374 |
|              200 |            30 |            366 |
|              300 |            33 |            370 |
|              500 |            40 |            380 |
|             1000 |            60 |            412 |

##### Python Inference Microservice — Resource Utilization

| Concurrent Users | CPU Usage (%) | RAM Usage (MB) |
| ---------------: | ------------: | -------------: |
|               10 |           2.2 |           43.8 |
|               20 |           2.7 |             50 |
|               40 |           3.3 |             50 |
|               60 |           4.5 |             50 |
|               80 |             6 |             52 |
|              100 |           7.2 |             59 |
|              120 |           8.8 |             61 |
|              150 |            10 |             64 |
|              200 |            13 |             76 |
|              300 |            18 |             89 |
|              500 |            26 |            120 |
|             1000 |            50 |            144 |

**Note:** CPU usage is reported per core (100% ≈ one fully utilized CPU core). The test machine has 10 CPU cores, providing up to ~1000% aggregate CPU capacity.

##### Testing Results

- /images endpoint: Consistent 30–33 RPS beyond 60 concurrent users
- /results endpoint: 75 ms p95 and 140 ms p99 at 1000 users
- Request failure rate: 0%
- RabbitMQ unacknowledged messages increased with concurrency
- CPU and memory utilization increased with increasing load

### Future Considerations

- **Containerization & Distributed Deployment:** Dockerize the services and deploy them as independent containers.
- **Independent Horizontal Scaling:** Scale the orchestrator API and inference service independently based on workload requirements.
- **Concurrent Inference:** Enable concurrent processing of multiple inference requests through batch processing instead of processing them sequentially.
- **Backpressure:** Implement backpressure mechanisms to prevent the inference pipeline and message queues from being overwhelmed under heavy load.
- **Deployment Strategies:** Simulate **canary deployment** and **rolling deployment** strategies.
- **Chaos Testing:** Introduce **Chaos Monkey testing** to evaluate system resilience and reliability under unexpected service failures.
- **CI/CD Automation:** Automate build, integration testing, and deployment workflows using a CI/CD pipeline.
