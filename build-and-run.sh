#!/bin/bash

echo "=== Intelligent Agent Platform Build and Run Script ==="
echo

# Function to print colored output
print_status() {
    echo -e "\033[1;32m$1\033[0m"
}

print_error() {
    echo -e "\033[1;31m$1\033[0m"
}

print_warning() {
    echo -e "\033[1;33m$1\033[0m"
}

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    print_error "Docker is not running. Please start Docker and try again."
    exit 1
fi

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    print_error "Maven is not installed. Please install Maven and try again."
    exit 1
fi

# Step 1: Clean and build the project
print_status "Step 1: Building the project with Maven..."
mvn clean install -DskipTests

if [ $? -ne 0 ]; then
    print_error "Maven build failed. Please check the errors above."
    exit 1
fi

print_status "Maven build completed successfully!"
echo

# Step 2: Start infrastructure services
print_status "Step 2: Starting infrastructure services with Docker Compose..."
docker-compose up -d postgres elasticsearch redis kafka zookeeper

print_status "Waiting for infrastructure services to be ready..."
sleep 30

# Step 3: Start application services
print_status "Step 3: Starting application services..."
docker-compose up -d auth-service agent-service logging-service monitor-service cost-service

print_status "All services are starting up..."
echo

# Step 4: Health check
print_status "Step 4: Performing health checks..."
sleep 10

services=("auth-service:8081" "agent-service:8082" "logging-service:8083" "monitor-service:8084" "cost-service:8085")

for service in "${services[@]}"; do
    service_name=$(echo $service | cut -d':' -f1)
    port=$(echo $service | cut -d':' -f2)

    if curl -f -s http://localhost:$port/actuator/health > /dev/null; then
        print_status "✓ $service_name is healthy"
    else
        print_warning "⚠ $service_name health check failed"
    fi
done

echo
print_status "=== Platform is ready! ==="
echo
print_status "Service URLs:"
echo "  Auth Service:      http://localhost:8081"
echo "  Agent Service:     http://localhost:8082"
echo "  Logging Service:   http://localhost:8083"
echo "  Monitor Service:   http://localhost:8084"
echo "  Cost Service:      http://localhost:8085"
echo
echo "Infrastructure:"
echo "  PostgreSQL:        localhost:5432"
echo "  Elasticsearch:     localhost:9200"
echo "  Redis:             localhost:6379"
echo "  Kafka:             localhost:9092"
echo
echo "To stop all services, run: docker-compose down"
echo "To view logs, run: docker-compose logs -f [service-name]"