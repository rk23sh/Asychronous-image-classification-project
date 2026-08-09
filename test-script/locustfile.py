from locust import HttpUser, task, between
import time


class ImageSubmissionUser(HttpUser):
    wait_time = between(1, 2)

    @task
    def upload_and_get_result(self):

        # 1. Upload image
        with open("images/dog2.png", "rb") as image:
            response = self.client.post(
                "/images",
                files={
                    "image": ("dog2.png", image, "image/png")
                }
            )

        # 2. Get job ID
        job_id = response.json()["jobId"]

        # 3. Poll until processed
        while True:
            response = self.client.get(f"/results/{job_id}", name="/results/{job_id}")
            data = response.json()

            if response.status_code != 200:
                break

            if data is None:
                break

            if data.get("jobStatus") == "processed":
                break

            time.sleep(0.5)