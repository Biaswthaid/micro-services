# PowerShell script to create basic structure for all microservices

$services = @(
    "product-service",
    "inventory-service",
    "cart-service",
    "order-service",
    "payment-service",
    "promotion-service",
    "logistics-service",
    "review-service"
)

foreach ($service in $services) {
    Write-Host "Creating structure for $service..."
    
    # Create directory structure
    New-Item -ItemType Directory -Force -Path "$service\src\main\java\com\ecommerce\$($service.Replace('-service',''))"
    New-Item -ItemType Directory -Force -Path "$service\src\main\resources"
    New-Item -ItemType Directory -Force -Path "$service\src\test\java"
    
    Write-Host "Created directories for $service"
}

Write-Host "`nAll service structures created successfully!"
