# Distributed Rate Limiter and Semaphore

A distributed rate limiting and concurrency control application using Spring Boot, Redis, Lua scripting, and Docker.

## 1. Build and Start the Application

Build the Docker images and start the containers in detached mode.

```bash
docker compose up --build -d
```

## 2. Verify Running Containers

Check the status of all Docker containers.

```bash
docker compose ps
```

## 3. Check Application Health

Verify that the application is running and healthy.

```bash
curl.exe http://localhost:8080/actuator/health
```

## 4. Test Token Bucket Rate Limiting

### Send a Request as Client A

```bash
curl.exe -i -H "X-API-Key: client-a" http://localhost:8080/api/token-bucket
```

### Send a Request as Client B

```bash
curl.exe -i -H "X-API-Key: client-b" http://localhost:8080/api/token-bucket
```

## 5. Test Rate Limiting with Multiple Requests

Execute 20 consecutive requests using Windows PowerShell to verify the rate limiting behaviour.

```powershell
1..20 | ForEach-Object {
    curl.exe -s -i -H "X-API-Key: client-a" http://localhost:8080/api/token-bucket |
    Select-String "HTTP/|X-Instance-Id|X-RateLimit-Remaining|Retry-After"
}
```

### Expected Response

| Response | Description |
|---|---|
| `200 OK` | Request successfully processed |
| `429 Too Many Requests` | Rate limit exceeded |
| `X-Instance-Id` | Application instance handling the request |
| `X-RateLimit-Remaining` | Remaining available tokens |
| `Retry-After` | Waiting time before retrying the request |

## 6. Load Testing

Execute the Python load-testing script to verify the behaviour of the distributed rate limiter and semaphore under load.

```bash
python load-test.py
```

## 7. Monitor Application Logs

```bash
docker compose logs -f
```

## 8. Stop the Application

Stop and remove the Docker containers.

```bash
docker compose down
```
